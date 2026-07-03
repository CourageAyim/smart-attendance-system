<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%
    String currentURI = request.getRequestURI();
    String ctx = request.getContextPath();
%>
<div class="sidebar">
    <div class="sidebar-header">
        <div class="app-name">Smart School<br>Attendance</div>
        <div class="school-name">
            <%= com.smartattendance.service.ConfigService.getSchoolName() != null
                ? com.smartattendance.service.ConfigService.getSchoolName()
                : "System" %>
        </div>
        <span class="role-badge">Admin</span>
    </div>

    <nav class="sidebar-nav">
        <div class="sidebar-section-label">Overview</div>
        <a href="<%= ctx %>/admin/dashboard"
           class="sidebar-link <%= currentURI.contains("/admin/dashboard") ? "active" : "" %>">
            <span class="icon">📊</span> Dashboard
        </a>

        <div class="sidebar-section-label">Management</div>
        <a href="<%= ctx %>/admin/students"
           class="sidebar-link <%= currentURI.contains("/admin/students") ? "active" : "" %>">
            <span class="icon">👩‍🎓</span> Students
        </a>
        <a href="<%= ctx %>/admin/users"
           class="sidebar-link <%= currentURI.contains("/admin/users") ? "active" : "" %>">
            <span class="icon">👤</span> Users
        </a>
        <a href="<%= ctx %>/admin/subjects"
           class="sidebar-link <%= currentURI.contains("/admin/subjects") ? "active" : "" %>">
            <span class="icon">📚</span> Subjects
        </a>

        <div class="sidebar-section-label">University</div>
        <a href="<%= ctx %>/admin/registration-periods"
           class="sidebar-link <%= currentURI.contains("/registration-periods") ? "active" : "" %>">
            <span class="icon">📅</span> Registration Periods
        </a>

        <div class="sidebar-section-label">Notifications</div>
        <a href="<%= ctx %>/admin/dashboard#digest"
           class="sidebar-link">
            <span class="icon">✉️</span> SMS Digest
        </a>
        <a href="<%= ctx %>/ussd.jsp"
           class="sidebar-link <%= currentURI.contains("ussd") ? "active" : "" %>">
            <span class="icon">📱</span> USSD Simulator
        </a>
    </nav>

    <div class="sidebar-footer">
        <a href="<%= ctx %>/logout">🚪 Logout</a>
    </div>
</div>