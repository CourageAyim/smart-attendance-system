<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Student Dashboard - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="header-bar">
        <div>
            <h1>Welcome, ${studentName}</h1>
            <p>${institutionName} • Student Portal</p>
        </div>
        <div style="display:flex; gap:10px;">
            <a href="${pageContext.request.contextPath}/student/enrollment"
               class="btn">Course Enrollment</a>
            <a href="${pageContext.request.contextPath}/logout"
               class="btn btn-secondary">Logout</a>
        </div>
    </div>

    <div class="card" style="display:grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap:16px; margin-bottom:20px;">
        <div style="text-align:center;">
            <div style="font-size:28px; font-weight:700;">${enrollmentCount}</div>
            <div style="color:#6B6670; font-size:13px; margin-top:6px;">Enrolled Courses</div>
        </div>
        <div style="text-align:center;">
            <div style="font-size:28px; font-weight:700;">${attendancePresentCount}</div>
            <div style="color:#6B6670; font-size:13px; margin-top:6px;">Present Records</div>
        </div>
        <div style="text-align:center;">
            <div style="font-size:28px; font-weight:700;">${attendanceLateCount + attendanceAbsentCount}</div>
            <div style="color:#6B6670; font-size:13px; margin-top:6px;">Late / Absent Today</div>
        </div>
    </div>

    <c:if test="${not empty sessionScope.flashMessage}">
        <div class="card" style="background:#DCE3DE; border-color:#3A5240;
             color:#3A5240; padding:14px 20px; margin-bottom:16px;">
            ${sessionScope.flashMessage}
        </div>
        <c:remove var="flashMessage" scope="session"/>
    </c:if>

    <c:if test="${not empty error}">
        <div class="error-msg">${error}</div>
    </c:if>

    <div class="card" style="background:${not empty openPeriod ? '#DCE3DE' : '#E8D3D0'};
         border-color:${not empty openPeriod ? '#3A5240' : '#9C4339'};
         color:${not empty openPeriod ? '#3A5240' : '#9C4339'};
         padding:14px 20px;">
        <c:choose>
            <c:when test="${not empty openPeriod}">
                <strong>Course Registration is OPEN</strong> —
                ${openPeriod.label} &middot; Closes: ${openPeriod.endDate}
            </c:when>
            <c:otherwise>
                <strong>Course Registration is CLOSED</strong>
                <c:if test="${not empty nextPeriod}">
                    — Next window opens: ${nextPeriod.startDate}
                    (${nextPeriod.label})
                </c:if>
            </c:otherwise>
        </c:choose>
    </div>

    <!-- Enrolled courses -->
    <div class="card">
        <h2>My Enrolled Courses</h2>
        <c:choose>
            <c:when test="${empty enrolled}">
                <div class="empty-state">
                    <p>You are not enrolled in any courses yet.</p>
                    <c:if test="${not empty openPeriod}">
                        <a href="${pageContext.request.contextPath}/student/enrollment"
                           class="btn" style="margin-top:12px;">Browse Available Courses</a>
                    </c:if>
                </div>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th>Course</th>
                            <th>Class / Cohort</th>
                            <th>Enrolled</th>
                            <c:if test="${not empty openPeriod}">
                                <th></th>
                            </c:if>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="e" items="${enrolled}">
                            <tr>
                                <td style="font-weight:600;">${e.subjectName}</td>
                                <td style="color:#6B6670;">
                                    <c:choose>
                                        <c:when test="${empty e.className}">— Standalone —</c:when>
                                        <c:otherwise>${e.className}</c:otherwise>
                                    </c:choose>
                                </td>
                                <td style="font-size:13px; color:#6B6670;">${e.enrolledAt}</td>
                                <c:if test="${not empty openPeriod}">
                                    <td>
                                        <form method="post"
                                              action="${pageContext.request.contextPath}/student/enrollment"
                                              style="display:inline;">
                                            <input type="hidden" name="action" value="drop">
                                            <input type="hidden" name="offeringId" value="${e.offeringId}">
                                            <button type="submit"
                                                    class="btn btn-danger"
                                                    style="padding:6px 12px; font-size:13px;"
                                                    onclick="return confirm('Drop this course?')">
                                                Drop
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

    <!-- Recent attendance -->
    <div class="card">
        <h2>Recent Attendance</h2>
        <c:choose>
            <c:when test="${empty recentAttendance}">
                <div class="empty-state">
                    <p>No attendance records yet.</p>
                </div>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th>Date</th>
                            <th>Course</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="a" items="${recentAttendance}">
                            <tr>
                                <td style="font-family:'IBM Plex Mono',monospace;
                                           font-size:13px;">${a.attendanceDate}</td>
                                <td>${a.subjectName}</td>
                                <td>
                                    <span class="badge ${a.statusBadge}">${a.status}</span>
                                </td>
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