<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Teacher Dashboard - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <div class="header-bar">
            <div>
                <h1>Welcome, ${teacherName}</h1>
                <p>${todayLabel}</p>
            </div>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary">Logout</a>
        </div>

        <c:if test="${not empty sessionScope.flashMessage}">
            <div class="card" style="background:#DCE3DE; border-color:#3A5240; color:#3A5240; padding:14px 20px;">
                ${sessionScope.flashMessage}
            </div>
            <c:remove var="flashMessage" scope="session" />
        </c:if>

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
                                    <div style="margin-top:8px; display:flex; gap:8px; justify-content:flex-end;">
                                        <a href="${pageContext.request.contextPath}/teacher/history?sessionId=${s.id}"
                                           class="btn btn-secondary">History</a>
                                        <a href="${pageContext.request.contextPath}/teacher/mark?sessionId=${s.id}"
                                           class="btn">Mark Attendance</a>
                                    </div>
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