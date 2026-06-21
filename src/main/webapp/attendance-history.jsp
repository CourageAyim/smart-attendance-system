<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Attendance History - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <div class="header-bar">
            <div>
                <h1>${session.subjectName} — History</h1>
                <p>${session.venue} &middot; ${session.timeRangeLabel}</p>
            </div>
            <a href="${pageContext.request.contextPath}/teacher/dashboard" class="btn btn-secondary">Back to Dashboard</a>
        </div>

        <div class="card">
            <c:if test="${not empty error}">
                <div class="error-msg">${error}</div>
            </c:if>

            <form method="get" action="${pageContext.request.contextPath}/teacher/history" style="margin-bottom:20px; display:flex; gap:10px; align-items:flex-end;">
                <input type="hidden" name="sessionId" value="${session.id}">
                <div class="form-group" style="margin-bottom:0;">
                    <label for="date">View date</label>
                    <input type="date" id="date" name="date" value="${selectedDate}" max="${maxDate}">
                </div>
                <button type="submit" class="btn">View</button>
            </form>

            <c:choose>
                <c:when test="${empty records}">
                    <div class="empty-state">
                        <p>No attendance was recorded for ${selectedDate}.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                            <tr>
                                <th>Student</th>
                                <th>Status</th>
                                <th>Marked By</th>
                                <th>Marked At</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="r" items="${records}">
                                <tr>
                                    <td style="font-weight:600;">${r.studentName}</td>
                                    <td>
                                        <span class="badge ${r.statusBadge}">${r.status}</span>
                                    </td>
                                    <td style="color:#6B6670;">${r.markedByName}</td>
                                    <td style="font-size:13px; color:#6B6670;">${r.markedAt}</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</body>
</html>