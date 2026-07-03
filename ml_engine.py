#!/usr/bin/env python3
"""
ml_engine.py — Smart School Attendance ML Engine
CEF 612: Intelligent Networks | Group 4

Three components:
  1. AbsenteeismPredictor  — computes absence rates + predicts risk level
                             using Logistic Regression (scikit-learn)
  2. ToneAdapter           — maps risk level → SMS tone
  3. AnomalyDetector       — flags sessions where >60% of class was absent

Run manually:
    python3 ml_engine.py

Or triggered by AdminMLServlet via:
    python3 /path/to/ml_engine.py
"""

import mysql.connector
import numpy as np
import pandas as pd
from sklearn.linear_model import LogisticRegression
from sklearn.preprocessing import StandardScaler
from datetime import date, datetime
import sys
import os

DB_CONFIG = {
    'host':     os.getenv('DB_HOST',     'localhost'),
    'port':     int(os.getenv('DB_PORT', '3306')),
    'database': os.getenv('DB_NAME',     'smart_attendance'),
    'user':     os.getenv('DB_USER',     'root'),
    'password': os.getenv('DB_PASSWORD', 'SmartAttendance'),
}

ANOMALY_THRESHOLD = 0.60   
MIN_SESSIONS      = 1      


def get_connection():
    return mysql.connector.connect(**DB_CONFIG)


# 1. DATA LOADING

def load_attendance_data(cursor):
    """
    Loads all attendance records joined with enrollment and offering
    info. Returns a pandas DataFrame with one row per attendance event.
    """
    sql = """
        SELECT
            a.student_id,
            a.session_id,
            ts.offering_id,
            a.status,
            a.attendance_date,
            DAYOFWEEK(a.attendance_date)  AS day_of_week,
            e.id IS NOT NULL              AS is_enrolled
        FROM attendance a
        JOIN timetable_sessions ts ON a.session_id = ts.id
        LEFT JOIN enrollments e
            ON e.student_id = a.student_id
           AND e.offering_id = ts.offering_id
        ORDER BY a.student_id, ts.offering_id, a.attendance_date
    """
    cursor.execute(sql)
    rows = cursor.fetchall()
    cols = ['student_id', 'session_id', 'offering_id', 'status',
            'attendance_date', 'day_of_week', 'is_enrolled']
    return pd.DataFrame(rows, columns=cols)


def load_enrolled_counts(cursor):
    """
    For each offering, how many students are enrolled?
    Used by the anomaly detector.
    """
    sql = """
        SELECT offering_id, COUNT(*) AS enrolled_count
        FROM enrollments
        GROUP BY offering_id
    """
    cursor.execute(sql)
    rows = cursor.fetchall()
    return {row[0]: row[1] for row in rows}


# 2. ABSENTEEISM PREDICTOR
def compute_features(df):
    """
    Computes per-(student, offering) features:
      - total_sessions      : how many sessions have been marked
      - absent_count        : how many ABSENT
      - late_count          : how many LATE
      - absence_rate        : absent_count / total_sessions
      - late_rate           : late_count / total_sessions
      - consecutive_absences: current streak of ABSENT or LATE
      - monday_absence_rate : absence rate specifically on Mondays
        (day_of_week=2 in MySQL's DAYOFWEEK, where 1=Sunday)
    """
    results = []

    for (student_id, offering_id), group in df.groupby(['student_id', 'offering_id']):
        group = group.sort_values('attendance_date')
        total    = len(group)
        absent   = (group['status'] == 'ABSENT').sum()
        late     = (group['status'] == 'LATE').sum()

        absence_rate = absent / total if total > 0 else 0.0
        late_rate    = late   / total if total > 0 else 0.0

        statuses = group['status'].tolist()[::-1]  
        streak = 0
        for s in statuses:
            if s in ('ABSENT', 'LATE'):
                streak += 1
            else:
                break

        monday_rows = group[group['day_of_week'] == 2]
        monday_absent_rate = 0.0
        if len(monday_rows) > 0:
            monday_absent_rate = (monday_rows['status'] == 'ABSENT').sum() / len(monday_rows)

        results.append({
            'student_id':            student_id,
            'offering_id':           offering_id,
            'total_sessions':        total,
            'absent_count':          int(absent),
            'late_count':            int(late),
            'absence_rate':          float(absence_rate),
            'late_rate':             float(late_rate),
            'consecutive_absences':  streak,
            'monday_absence_rate':   float(monday_absent_rate),
        })

    return pd.DataFrame(results)


def rule_based_risk(row):
    """
    Rule-based fallback risk classification.
    Used when there's not enough data to train the ML model,
    AND as a label generator for the ML training data.

    Rules (in priority order):
      CRITICAL : absence_rate > 0.50  OR streak >= 5
      HIGH     : absence_rate > 0.30  OR streak >= 3
      MEDIUM   : absence_rate > 0.15  OR streak >= 2
      LOW      : otherwise
    """
    rate   = row['absence_rate']
    streak = row['consecutive_absences']

    if rate > 0.50 or streak >= 5:
        return 'CRITICAL'
    elif rate > 0.30 or streak >= 3:
        return 'HIGH'
    elif rate > 0.15 or streak >= 2:
        return 'MEDIUM'
    else:
        return 'LOW'


def risk_to_int(r):
    return {'LOW': 0, 'MEDIUM': 1, 'HIGH': 2, 'CRITICAL': 3}[r]


def int_to_risk(i):
    return {0: 'LOW', 1: 'MEDIUM', 2: 'HIGH', 3: 'CRITICAL'}[i]


def predict_risk(features_df):
    """
    Predicts risk level for each (student, offering) pair.

    Strategy:
      - Always compute rule-based labels first.
      - If we have >= 10 labelled records, train a Logistic Regression
        model and use its predictions instead (blended with rules for
        edge cases). This means the system gets smarter as data grows.
      - With small datasets (early in semester), rule-based is reliable
        enough and avoids overfitting.

    Returns the features_df with a 'risk_level' column added.
    """
    if features_df.empty:
        print("[ML] No attendance data found. Skipping risk prediction.")
        return features_df

    features_df['risk_level'] = features_df.apply(rule_based_risk, axis=1)

    feature_cols = ['absence_rate', 'late_rate', 'consecutive_absences',
                    'monday_absence_rate', 'total_sessions']

    if len(features_df) >= 10:
        try:
            X = features_df[feature_cols].values
            y = features_df['risk_level'].map(risk_to_int).values

            scaler = StandardScaler()
            X_scaled = scaler.fit_transform(X)

            model = LogisticRegression(
                multi_class='multinomial',
                max_iter=1000,
                random_state=42
            )
            model.fit(X_scaled, y)

            ml_predictions = model.predict(X_scaled)
            features_df['risk_level'] = [int_to_risk(p) for p in ml_predictions]

            print(f"[ML] Logistic Regression trained on {len(features_df)} records.")
            print(f"[ML] Risk distribution: {features_df['risk_level'].value_counts().to_dict()}")

        except Exception as e:
            print(f"[ML] ML training failed, using rule-based fallback: {e}")
    else:
        print(f"[ML] Only {len(features_df)} records — using rule-based classification "
              f"(ML kicks in at 10+ records).")

    return features_df


# 3. TONE ADAPTER

def risk_to_tone(risk_level):
    """
    Maps risk level to SMS tone.
    SmsService in Java reads this from risk_predictions and selects
    the appropriate message style accordingly.
    """
    return {
        'LOW':      'NORMAL',
        'MEDIUM':   'CONCERNED',
        'HIGH':     'URGENT',
        'CRITICAL': 'CRITICAL',
    }.get(risk_level, 'NORMAL')


# 4. ANOMALY DETECTOR

def detect_anomalies(df, enrolled_counts):
    """
    For each (offering, date) pair: if ABSENT count / enrolled count
    exceeds ANOMALY_THRESHOLD (60%), flag as anomaly.

    This catches situations like:
      - School-wide events (sports day, national holiday)
      - Teacher no-show (whole class absent)
      - Data entry errors

    When flagged, the Java DigestService will hold the SMS pending
    admin review rather than spamming all parents.
    """
    anomalies = []

    if df.empty:
        return anomalies

    for (offering_id, att_date), group in df.groupby(['offering_id', 'attendance_date']):
        enrolled = enrolled_counts.get(offering_id, 0)
        if enrolled == 0:
            continue

        absent_count = (group['status'] == 'ABSENT').sum()
        absence_rate = absent_count / enrolled

        if absence_rate >= ANOMALY_THRESHOLD:
            anomalies.append({
                'offering_id':  offering_id,
                'flag_date':    att_date,
                'absence_rate': float(absence_rate),
            })
            print(f"[ANOMALY] Offering {offering_id} on {att_date}: "
                  f"{absence_rate:.0%} absent ({absent_count}/{enrolled})")

    return anomalies


# 5. DATABASE WRITES

def save_risk_predictions(cursor, features_df):
    """
    Upserts risk predictions into risk_predictions table.
    Uses INSERT ... ON DUPLICATE KEY UPDATE so re-running the engine
    updates existing rows rather than creating duplicates.
    """
    if features_df.empty:
        return

    sql = """
        INSERT INTO risk_predictions
            (student_id, offering_id, risk_level, absence_rate,
             consecutive_absences, sms_tone)
        VALUES (%s, %s, %s, %s, %s, %s)
        ON DUPLICATE KEY UPDATE
            risk_level           = VALUES(risk_level),
            absence_rate         = VALUES(absence_rate),
            consecutive_absences = VALUES(consecutive_absences),
            sms_tone             = VALUES(sms_tone),
            predicted_at         = CURRENT_TIMESTAMP
    """

    rows = []
    for _, row in features_df.iterrows():
        if row['total_sessions'] < MIN_SESSIONS:
            continue
        rows.append((
            int(row['student_id']),
            int(row['offering_id']),
            row['risk_level'],
            float(row['absence_rate']),
            int(row['consecutive_absences']),
            risk_to_tone(row['risk_level']),
        ))

    if rows:
        cursor.executemany(sql, rows)
        print(f"[DB] Upserted {len(rows)} risk prediction(s).")


def save_anomaly_flags(cursor, anomalies):
    """
    Inserts anomaly flags. Skips if already flagged for same
    (offering, date) — admin review state is preserved.
    """
    if not anomalies:
        return

    sql = """
        INSERT IGNORE INTO anomaly_flags
            (offering_id, flag_date, absence_rate)
        VALUES (%s, %s, %s)
    """

    rows = [(a['offering_id'], a['flag_date'], a['absence_rate'])
            for a in anomalies]
    cursor.executemany(sql, rows)
    print(f"[DB] Saved {len(rows)} anomaly flag(s).")


# 6. MAIN — orchestrates all three components

def main():
    print(f"\n{'='*60}")
    print(f"  Smart Attendance ML Engine — {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print(f"{'='*60}\n")

    con = None
    try:
        con = get_connection()
        cursor = con.cursor()
        print("[DB] Connected to smart_attendance database.\n")

        df = load_attendance_data(cursor)
        enrolled_counts = load_enrolled_counts(cursor)
        print(f"[DATA] Loaded {len(df)} attendance record(s) "
              f"across {df['student_id'].nunique()} student(s) "
              f"and {df['offering_id'].nunique()} offering(s).\n")

        print("--- Absenteeism Predictor + Tone Adapter ---")
        features_df = compute_features(df)
        features_df = predict_risk(features_df)
        save_risk_predictions(cursor, features_df)
        print()

        print("--- Anomaly Detector ---")
        anomalies = detect_anomalies(df, enrolled_counts)
        if not anomalies:
            print("[ANOMALY] No anomalies detected today.")
        save_anomaly_flags(cursor, anomalies)
        print()

        con.commit()
        print(f"{'='*60}")
        print(f"  ML engine run complete.")
        print(f"{'='*60}\n")
        sys.exit(0)

    except mysql.connector.Error as e:
        print(f"[ERROR] Database connection failed: {e}")
        sys.exit(1)
    except Exception as e:
        print(f"[ERROR] Unexpected error: {e}")
        import traceback
        traceback.print_exc()
        sys.exit(1)
    finally:
        if con and con.is_connected():
            cursor.close()
            con.close()


if __name__ == '__main__':
    main()