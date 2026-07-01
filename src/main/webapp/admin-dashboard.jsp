<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <div class="header-bar">
            <div>
                <h1>Admin Dashboard</h1>
                <p>Welcome, ${adminName}</p>
            </div>
           <div style="display:flex; gap:10px;">
                <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-secondary">Manage Users</a>
                <a href="${pageContext.request.contextPath}/admin/registration-periods" class="btn btn-secondary">Registration Periods</a>                
                <a href="${pageContext.request.contextPath}/admin/students" class="btn btn-secondary">Manage Students</a>
                <a href="${pageContext.request.contextPath}/admin/subjects" class="btn btn-secondary">Manage Subjects</a>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary">Logout</a>
             </div>
        </div>

        <c:if test="${not empty sessionScope.flashMessage}">
            <div class="card" style="background:#DCE3DE; border-color:#3A5240; color:#3A5240; padding:14px 20px;">
                ${sessionScope.flashMessage}
            </div>
            <c:remove var="flashMessage" scope="session" />
        </c:if>

        <c:if test="${not empty error}">
            <div class="error-msg">${error}</div>
        </c:if>

        <!-- Stats grid -->
        <div style="display:grid; grid-template-columns: repeat(4, 1fr); gap:16px; margin-bottom:20px;">
            <div class="card" style="margin-bottom:0; text-align:center;">
                <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${studentCount}</div>
                <div style="color:#6B6670; font-size:13px; margin-top:4px;">Students</div>
            </div>
            <div class="card" style="margin-bottom:0; text-align:center;">
                <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${classCount}</div>
                <div style="color:#6B6670; font-size:13px; margin-top:4px;">Classes</div>
            </div>
            <div class="card" style="margin-bottom:0; text-align:center;">
                <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${subjectCount}</div>
                <div style="color:#6B6670; font-size:13px; margin-top:4px;">Subjects</div>
            </div>
            <div class="card" style="margin-bottom:0; text-align:center;">
                <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${smsSentToday}</div>
                <div style="color:#6B6670; font-size:13px; margin-top:4px;">SMS Sent Today</div>
            </div>
        </div>

        <!-- Today's attendance breakdown -->
        <div class="card">
            <h2>Today's Attendance</h2>
            <div style="display:flex; gap:12px; margin-top:12px;">
                <span class="badge badge-present">Present: ${presentToday}</span>
                <span class="badge badge-late">Late: ${lateToday}</span>
                <span class="badge badge-absent">Absent: ${absentToday}</span>
            </div>
        </div>

        <!-- Digest trigger -->
        <div class="card">
            <h2>Parent Notification Digest</h2>
            <p style="color:#6B6670; margin-bottom:16px; font-size:14px;">
                Sends one summary SMS to each parent whose child had an absence or late mark today.
                Students with no issues today receive no message. In production this job runs
                automatically at the end of the school day — this button triggers it manually for
                testing and demonstration.
            </p>
            <form method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                <input type="hidden" name="action" value="sendDigest">
                <button type="submit" class="btn">Send Today's Digest Now</button>
            </form>
        </div>

        <!-- Recent SMS log -->
        <div class="card">
            <h2>Recent SMS Log</h2>
            <c:choose>
                <c:when test="${empty recentLogs}">
                    <div class="empty-state"><p>No SMS sent yet.</p></div>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                            <tr>
                                <th>Student</th>
                                <th>Phone</th>
                                <th>Message</th>
                                <th>Status</th>
                                <th>Sent At</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="log" items="${recentLogs}">
                                <tr>
                                    <td style="font-weight:600;">${log.studentName}</td>
                                    <td style="font-family:'IBM Plex Mono', monospace; font-size:13px;">${log.parentPhone}</td>
                                    <td style="font-size:13px; max-width:300px;">${log.message}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${log.status == 'SENT'}">
                                                <span class="badge badge-present">Sent</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-absent">Failed</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td style="font-size:13px; color:#6B6670;">${log.sentAt}</td>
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