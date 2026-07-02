<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Course Enrollment - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="header-bar">
        <div>
            <h1>Course Enrollment</h1>
            <p>Browse and enroll in available courses</p>
        </div>
        <a href="${pageContext.request.contextPath}/student/dashboard"
           class="btn btn-secondary">Back to Dashboard</a>
    </div>

    <c:if test="${not empty sessionScope.flashMessage}">
        <div class="card" style="background:#DCE3DE; border-color:#3A5240;
             color:#3A5240; padding:14px 20px; margin-bottom:16px;">
            ${sessionScope.flashMessage}
        </div>
        <c:remove var="flashMessage" scope="session"/>
    </c:if>

    <div class="card" style="background:${not empty openPeriod ? '#DCE3DE' : '#E8D3D0'};
         border-color:${not empty openPeriod ? '#3A5240' : '#9C4339'};
         color:${not empty openPeriod ? '#3A5240' : '#9C4339'};
         padding:14px 20px;">
        <c:choose>
            <c:when test="${not empty openPeriod}">
                <strong>Registration OPEN</strong> —
                ${openPeriod.label} &middot;
                You can enroll in or drop courses until ${openPeriod.endDate}
            </c:when>
            <c:otherwise>
                <strong>Registration CLOSED</strong> —
                You can browse courses but cannot enroll or drop right now.
                <c:if test="${not empty nextPeriod}">
                    Next window: ${nextPeriod.startDate}
                </c:if>
            </c:otherwise>
        </c:choose>
    </div>

    <!-- Available courses -->
    <div class="card">
        <h2>Available Courses</h2>
        <c:choose>
            <c:when test="${empty available}">
                <div class="empty-state">
                    <p>No additional courses available for enrollment.</p>
                </div>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th>Course</th>
                            <th>Code</th>
                            <th>Class / Cohort</th>
                            <th>Lecturer</th>
                            <c:if test="${not empty openPeriod}">
                                <th></th>
                            </c:if>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="o" items="${available}">
                            <tr>
                                <td style="font-weight:600;">${o.subjectName}</td>
                                <td style="font-family:'IBM Plex Mono',monospace;
                                           font-size:13px;">${o.subjectCode}</td>
                                <td style="color:#6B6670;">
                                    <c:choose>
                                        <c:when test="${empty o.className}">— Standalone —</c:when>
                                        <c:otherwise>${o.className}</c:otherwise>
                                    </c:choose>
                                </td>
                                <td style="color:#6B6670;">${o.teacherName}</td>
                                <c:if test="${not empty openPeriod}">
                                    <td>
                                        <form method="post"
                                              action="${pageContext.request.contextPath}/student/enrollment"
                                              style="display:inline;">
                                            <input type="hidden" name="action" value="enroll">
                                            <input type="hidden" name="offeringId" value="${o.id}">
                                            <button type="submit" class="btn"
                                                    style="padding:6px 12px; font-size:13px;">
                                                Enroll
                                            </button>
                                        </form>
                                    </td>
                                </c:if>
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