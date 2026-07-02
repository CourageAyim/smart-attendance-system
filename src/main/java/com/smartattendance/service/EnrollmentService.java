package com.smartattendance.service;

import com.smartattendance.dao.EnrollmentDAO;
import com.smartattendance.dao.RegistrationPeriodDAO;
import com.smartattendance.dao.RegistrationPeriodDAO.RegistrationPeriod;
import com.smartattendance.dao.StudentDAO;
import com.smartattendance.dao.SubjectOfferingDAO;
import com.smartattendance.model.Enrollment;
import com.smartattendance.model.Student;
import com.smartattendance.model.SubjectOffering;

import java.sql.SQLException;
import java.util.List;

public class EnrollmentService {

    private final EnrollmentDAO       enrollmentDAO  = new EnrollmentDAO();
    private final RegistrationPeriodDAO periodDAO    = new RegistrationPeriodDAO();
    private final SubjectOfferingDAO  offeringDAO    = new SubjectOfferingDAO();
    private final StudentDAO          studentDAO     = new StudentDAO();

    public enum EnrollmentResult {
        SUCCESS,
        WINDOW_CLOSED,
        ALREADY_ENROLLED,
        NOT_ENROLLED,
        ERROR
    }

    public RegistrationPeriod getCurrentOpenPeriod() throws SQLException {
        return periodDAO.getCurrentOpenPeriod();
    }

    public RegistrationPeriod getNextUpcomingPeriod() throws SQLException {
        return periodDAO.getNextUpcomingPeriod();
    }

    
    public EnrollmentResult enroll(int studentId, int offeringId) throws SQLException {
        RegistrationPeriod period = periodDAO.getCurrentOpenPeriod();
        if (period == null) return EnrollmentResult.WINDOW_CLOSED;

        if (enrollmentDAO.isEnrolled(studentId, offeringId)) {
            return EnrollmentResult.ALREADY_ENROLLED;
        }

        enrollmentDAO.enroll(studentId, offeringId);
        return EnrollmentResult.SUCCESS;
    }

  
    public EnrollmentResult drop(int studentId, int offeringId) throws SQLException {
        RegistrationPeriod period = periodDAO.getCurrentOpenPeriod();
        if (period == null) return EnrollmentResult.WINDOW_CLOSED;

        if (!enrollmentDAO.isEnrolled(studentId, offeringId)) {
            return EnrollmentResult.NOT_ENROLLED;
        }

        enrollmentDAO.unenroll(studentId, offeringId);
        return EnrollmentResult.SUCCESS;
    }

    
    public List<SubjectOffering> getAvailableOfferings(int studentId) throws SQLException {
        List<SubjectOffering> all     = offeringDAO.getAllOfferings();
        List<Enrollment>      current = enrollmentDAO.getEnrollmentsByStudent(studentId);

        // Remove offerings already enrolled in
        current.forEach(e -> all.removeIf(o -> o.getId() == e.getOfferingId()));
        return all;
    }

   
    public List<Enrollment> getEnrolledCourses(int studentId) throws SQLException {
        return enrollmentDAO.getEnrollmentsByStudent(studentId);
    }

    public Student getLinkedStudent(String fullName) throws SQLException {
        List<Student> all = studentDAO.getAllStudents();
        return all.stream()
                  .filter(s -> s.getFullName().equalsIgnoreCase(fullName))
                  .findFirst()
                  .orElse(null);
    }
}