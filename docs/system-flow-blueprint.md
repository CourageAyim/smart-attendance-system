# Smart Attendance System Flow Blueprint

## 0. GLOBAL SYSTEM IDEA
Your system is a:

> 🏫 Multi-institution SaaS School ERP with Attendance + Timetable + SMS/USSD + AI Analytics

Every flow is based on:

- Institution (School)
- Role (Admin / Teacher / Student / Parent)
- Session-based attendance system

---

## 1. ENTRY FLOW (FIRST USER EXPERIENCE)

### 1.1 Landing Page

Options:

- Login
- Create Institution (Register School)

---

## 1.2 CREATE INSTITUTION FLOW (MOST IMPORTANT)

### Step 1: Institution Setup Page
User enters:

- School name
- Institution type:
  - Primary
  - Secondary
  - University

➡ System creates empty school container

---

### Step 2: Admin Setup Page

- Admin name
- Email / phone
- Password
➡ Admin becomes OWNER of institution

---

### Step 3: Auto System Initialization

System auto-generates:

- Primary: Classes 1–6
- Secondary: Forms 1–6 + Streams (Science, Arts, Commercial)
- University: Levels 100–400 + Course structure

---

### Step 4:

Redirect → Login Page

---

## 2. LOGIN FLOW

### Login Page Inputs

- Username / Email / Matricule
- Password

### Actions

- Login → Dashboard
- Forgot Password → OTP Flow
- Create Institution → Setup Wizard

---

## 2.1 FORGOT PASSWORD FLOW

### Step 1:
Identify user (email/phone/username)

### Step 2:
Send OTP via SMS (using Africa's Talking)

### Step 3:
User enters OTP

### Step 4:
Reset password

### Step 5:
Return to Login

---

## 3. POST LOGIN FLOW (CRITICAL LOGIC)

```
Login → Detect Institution → Detect Role → Load Dashboard
```

System checks:

- Admin / Teacher / Student / Parent
- Institution type

---

## 4. ADMIN DASHBOARD FLOW (CORE SYSTEM)

### 4.1 Dashboard Home
Shows:

- Students
- Teachers
- Parents
- Attendance rate
- Absentees
- SMS sent
- Risk students

➡ Click any widget → goes to module page

---

### 4.2 ADMIN MANAGEMENT FLOW

Page:
- Admin List

Actions:
- Create admin
- Edit admin
- Disable admin
- Reset password

Flow:
Dashboard → Admin Management → Create/Edit Admin → Save → Back

---

### 4.3 STUDENT MANAGEMENT FLOW

Page:
- Student List

Actions:
- Add student
- Assign class/form/level
- View attendance
- Transfer student

Flow:
Dashboard → Students → Create Student → Assign structure → Save

---

### 4.4 TEACHER MANAGEMENT FLOW

Page:
- Teacher List

Actions:
- Add teacher
- Assign subjects/courses
- Assign timetable sessions
- View schedule

Flow:
Dashboard → Teachers → Create Teacher → Assign sessions → Save

---

### 4.5 PARENT MANAGEMENT FLOW

Page:
- Parent List

Actions:
- Add parent
- Link student(s)
- Update contact

Flow:
Dashboard → Parents → Create Parent → Link student → Save

---

### 4.6 TIMETABLE MANAGEMENT FLOW

#### Step 1: Timetable Grid Page
Shows weekly schedule:

- Days (Mon–Fri)
- Time slots
- Sessions

#### Step 2: Create Session Page
Admin selects:

- Class / Form / Course
- Subject
- Teacher
- Day
- Time slot

#### SYSTEM RULE:

> Teacher is assigned to SESSION, NOT class

#### Step 3: Save Session
System checks:

- Teacher availability
- Class availability
- No conflicts

➡ Session stored

#### Step 4: Timetable View Updated
Session appears in grid

---

### 4.7 ATTENDANCE FLOW

#### Step 1: Select Session
Admin/Teacher selects:

- Class session / Lecture

#### Step 2: Student List Appears
Shows:

- All students in class/course

#### Step 3: Mark Attendance

- Present
- Absent
- Late

#### Step 4: Save Attendance
System stores record

#### Step 5: Trigger ML Engine

- Attendance sent to AI module
- Risk calculated

#### Step 6: SMS Trigger
If absence detected:

- SMS sent via Africa’s Talking
- Parent notified

---

### 4.8 ANALYTICS FLOW

Dashboard shows:

- At-risk students
- Attendance trends
- Predictions

Flow:
Attendance → ML Engine → Risk Score → Dashboard Update

---

### 4.9 NOTIFICATION FLOW

Notification Page shows:

- SMS logs
- USSD responses
- Delivery status

Flow:
Attendance → Alert → SMS → Parent Response → Log

---

## 5. USSD FLOW (PARENT INTERACTION)

Menu:

- Check Attendance
- Recent Absences
- Risk Level
- Acknowledge Alert

Flow:
Parent dials → USSD menu → System fetches data → Response shown

---

## 6. PRIMARY SCHOOL FLOW

- Classes → Students → Teachers
- Simple timetable
- Class-based attendance

---

## 7. SECONDARY SCHOOL FLOW

- Forms + Streams
- Subject-based timetable
- Session attendance

---

## 8. UNIVERSITY FLOW

- Levels + Courses
- Lecturer-based sessions
- Registration system
- Course attendance

---

## 9. FULL END-TO-END SYSTEM FLOW

```
Create Institution
 → Admin Setup
 → Login
 → Dashboard
 → Create Structure (Classes/Forms/Courses)
 → Add Users
 → Create Timetable Sessions
 → Assign Teachers to Sessions
 → Teachers take attendance
 → ML analyzes attendance
 → SMS sent to parents
 → Parent responds via USSD
 → Analytics updated
```

---

## FINAL SYSTEM LOGIC

### CORE RULES:

- Teachers are assigned to SESSIONS
- Attendance is SESSION-BASED
- Everything is tied to INSTITUTION
- Everything is ROLE-BASED
- Everything is TIME-BASED (timetable-driven)
