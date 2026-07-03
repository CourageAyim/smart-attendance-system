<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String currentURI = request.getRequestURI();
    String ctx = request.getContextPath();
    com.smartattendance.model.User studentUser =
        (com.smartattendance.model.User) session.getAttribute("user");
%>
<div class="sidebar">
    <div class="sidebar-header">
        <div class="app-name">Smart School<br>Attendance</div>
        <div class="school-name">
            <%= com.smartattendance.service.ConfigService.getSchoolName() != null
                ? com.smartattendance.service.ConfigService.getSchoolName()
                : "System" %>
        </div>
        <span class="role-badge">Student</span>
    </div>

    <nav class="sidebar-nav">
        <div class="sidebar-section-label">My Portal</div>
        <a href="<%= ctx %>/student/dashboard"
           class="sidebar-link <%= currentURI.contains("/student/dashboard") ? "active" : "" %>">
            <span class="icon">🏠</span> Dashboard
        </a>
        <a href="<%= ctx %>/student/enrollment"
           class="sidebar-link <%= currentURI.contains("/student/enrollment") ? "active" : "" %>">
            <span class="icon">📋</span> Course Enrollment
        </a>
    </nav>

    <div class="sidebar-footer">
        <% if (studentUser != null) { %>
            <div style="color:rgba(255,255,255,0.55); font-size:12px; margin-bottom:8px;">
                <%= studentUser.getFullName() %>
            </div>
        <% } %>
        <a href="<%= ctx %>/logout">🚪 Logout</a>
    </div>
</div>