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
                <p>${todayLabel} • ${institutionName}</p>
            </div>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary">Logout</a>
        </div>

        <div class="card" style="display:grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap:16px; margin-bottom:20px;">
            <div style="padding:16px; background:#F5F7F9; border-radius:12px;">
                <div style="font-size:12px; color:#6B6670; text-transform:uppercase; letter-spacing:0.08em;">School</div>
                <div style="font-size:24px; font-weight:700; margin-top:8px;">${institutionName}</div>
            </div>
            <div style="padding:16px; background:#F5F7F9; border-radius:12px; text-align:right;">
                <div style="font-size:12px; color:#6B6670; text-transform:uppercase; letter-spacing:0.08em;">Today&apos;s Sessions</div>
                <div style="font-size:24px; font-weight:700; margin-top:8px;">${sessionCount}</div>
                <div style="color:#6B6670; margin-top:4px;">Scheduled for you</div>
            </div>
        </div>
            <div>
                <div style="font-size:14px; color:#6B6670; text-transform:uppercase; letter-spacing:0.08em;">Today</div>
                <div style="font-size:32px; font-weight:700;">${sessionCount}</div>
                <div style="color:#6B6670;">Scheduled session${sessionCount == 1 ? '' : 's'}</div>
            </div>
            <div style="text-align:right;">
                <p style="margin:0 0 4px 0; color:#6B6670;">Quick actions</p>
                <a href="${pageContext.request.contextPath}/teacher/history" class="btn btn-secondary">View History</a>
            </div>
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