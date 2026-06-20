package com.smartattendance.util;

import java.util.Map;

public class SchoolLevelLabels {

    private static final Map<String, String> SUBJECT_LABEL = Map.of(
            "PRIMARY",    "Subject",
            "SECONDARY",  "Period",
            "UNIVERSITY", "Course"
    );

    private static final Map<String, String> CLASS_LABEL = Map.of(
            "PRIMARY",    "Class",
            "SECONDARY",  "Class",
            "UNIVERSITY", "Cohort"
    );

    public static String subjectLabel(String schoolLevel) {
        return SUBJECT_LABEL.getOrDefault(schoolLevel, "Subject");
    }

    public static String classLabel(String schoolLevel) {
        return CLASS_LABEL.getOrDefault(schoolLevel, "Class");
    }
}