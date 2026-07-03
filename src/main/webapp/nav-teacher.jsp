<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String currentURI = request.getRequestURI();
    String ctx = request.getContextPath();
    com.smartattendance.model.User teacherUser =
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
        <span class="role-badge">Teacher</span>
    </div>

    <nav class="sidebar-nav">
        <div class="sidebar-section-label">Attendance</div>
        <a href="<%= ctx %>/teacher/dashboard"
           class="sidebar-link <%= currentURI.contains("/teacher/dashboard") ? "active" : "" %>">
            <span class="icon">🏫</span> Today's Sessions
        </a>
        <a href="<%= ctx %>/ussd.jsp"
           class="sidebar-link <%= currentURI.contains("ussd") ? "active" : "" %>">
            <span class="icon">📱</span> USSD Simulator
        </a>
    </nav>

    <div class="sidebar-footer">
        <% if (teacherUser != null) { %>
            <div style="color:rgba(255,255,255,0.55); font-size:12px; margin-bottom:8px;">
                <%= teacherUser.getFullName() %>
            </div>
        <% } %>
        <a href="<%= ctx %>/logout">🚪 Logout</a>
    </div>
</div>