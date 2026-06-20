<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Teacher Dashboard - Smart School Attendance System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <div class="header-bar">
            <div>
                <h1>Welcome, ${teacherName}</h1>
                <p style="color:#6b7280;">${todayLabel}</p>
            </div>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary">Logout</a>
        </div>

        <div class="card">
            <h2>Today's Sessions</h2>

            <c:if test="${not empty error}">
                <div class="error-msg">${error}</div>
            </c:if>

            <c:choose>
                <c:when test="${empty todaysSessions}">
                    <div class="empty-state">
                        <p>No sessions scheduled for you today.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <ul class="session-list">
                        <c:forEach var="s" items="${todaysSessions}">
                            <li class="session-item">
                                <div>
                                    <strong>${s.subjectName}</strong>
                                    <c:if test="${not empty s.subjectCode}"> (${s.subjectCode})</c:if>
                                    <div class="session-venue">${s.venue}</div>
                                </div>
                                <div style="text-align:right;">
                                    <div class="session-time">${s.timeRangeLabel}</div>
                                    <a href="${pageContext.request.contextPath}/teacher/mark?sessionId=${s.id}"
                                       class="btn" style="margin-top:6px;">Mark Attendance</a>
                                </div>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</body>
</html>