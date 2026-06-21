<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Mark Attendance - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <div class="header-bar">
            <div>
                <h1>${session.subjectName}</h1>
                <p>${session.venue} &middot; ${session.timeRangeLabel} &middot; ${todayLabel}</p>
            </div>
            <a href="${pageContext.request.contextPath}/teacher/dashboard" class="btn btn-secondary">Back to Dashboard</a>
        </div>

        <div class="card">
            <c:if test="${not empty error}">
                <div class="error-msg">${error}</div>
            </c:if>

            <c:choose>
                <c:when test="${empty students}">
                    <div class="empty-state">
                        <p>No students are enrolled in this subject yet.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <form method="post" action="${pageContext.request.contextPath}/teacher/mark">
                        <input type="hidden" name="sessionId" value="${session.id}">

                        <table>
                            <thead>
                                <tr>
                                    <th>Student</th>
                                    <th>Matricule</th>
                                    <th>Present</th>
                                    <th>Late</th>
                                    <th>Absent</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="student" items="${students}">
                                    <c:set var="current" value="${existingStatus[student.id]}" />
                                    <tr>
                                        <td style="font-weight:600; color:var(--ink);">${student.fullName}</td>
                                        <td style="color:#6B6670; font-family:'IBM Plex Mono', monospace; font-size:13px;">${student.matricule}</td>
                                        <td style="text-align:center;">
                                            <input type="radio" name="status_${student.id}" value="PRESENT"
                                                   ${empty current || current == 'PRESENT' ? 'checked' : ''}>
                                        </td>
                                        <td style="text-align:center;">
                                            <input type="radio" name="status_${student.id}" value="LATE"
                                                   ${current == 'LATE' ? 'checked' : ''}>
                                        </td>
                                        <td style="text-align:center;">
                                            <input type="radio" name="status_${student.id}" value="ABSENT"
                                                   ${current == 'ABSENT' ? 'checked' : ''}>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>

                        <div style="margin-top:24px;">
                            <button type="submit" class="btn">Save Attendance</button>
                        </div>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</body>
</html>