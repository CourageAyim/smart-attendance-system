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
                <h1>${institutionName} Admin Dashboard</h1>
                <p>${dashboardCategory} • Welcome, ${adminName}</p>
            </div>
           <div style="display:flex; gap:10px;">
                <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-secondary">Manage Users</a>
                <a href="${pageContext.request.contextPath}/admin/registration-periods" class="btn btn-secondary">Registration Periods</a>                
                <a href="${pageContext.request.contextPath}/admin/students" class="btn btn-secondary">Manage Students</a>
                <a href="${pageContext.request.contextPath}/admin/subjects" class="btn btn-secondary">Manage Subjects</a>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary">Logout</a>
             </div>
        </div>

        <div class="card" style="display:grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap:16px; margin-bottom:20px;">
            <div style="text-align:center; padding:18px;">
                <div style="font-size:12px; color:#6B6670; text-transform:uppercase; letter-spacing:0.08em;">Institution Type</div>
                <div style="font-size:24px; font-weight:700; margin-top:8px;">${dashboardCategory}</div>
            </div>
            <div style="text-align:center; padding:18px;">
                <div style="font-size:12px; color:#6B6670; text-transform:uppercase; letter-spacing:0.08em;">Registration</div>
                <div style="font-size:24px; font-weight:700; margin-top:8px;">${registrationStatus}</div>
                <div style="color:#6B6670; margin-top:4px;">${registrationLabel}</div>
            </div>
            <div style="text-align:center; padding:18px;">
                <div style="font-size:12px; color:#6B6670; text-transform:uppercase; letter-spacing:0.08em;">SMS Delivered Today</div>
                <div style="font-size:24px; font-weight:700; margin-top:8px;">${smsSentToday}</div>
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

        <c:choose>
            <c:when test="${dashboardCategory == 'PRIMARY'}">
                <div style="display:grid; grid-template-columns: repeat(4, 1fr); gap:16px; margin-bottom:20px;">
                    <div class="card" style="margin-bottom:0; text-align:center;">
                        <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${classCount}</div>
                        <div style="color:#6B6670; font-size:13px; margin-top:4px;">Total Classes</div>
                    </div>
                    <div class="card" style="margin-bottom:0; text-align:center;">
                        <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${studentCount}</div>
                        <div style="color:#6B6670; font-size:13px; margin-top:4px;">Total Students</div>
                    </div>
                    <div class="card" style="margin-bottom:0; text-align:center;">
                        <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${teacherCount}</div>
                        <div style="color:#6B6670; font-size:13px; margin-top:4px;">Total Teachers</div>
                    </div>
                    <div class="card" style="margin-bottom:0; text-align:center;">
                        <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${attendanceRate}</div>
                        <div style="color:#6B6670; font-size:13px; margin-top:4px;">Attendance Rate</div>
                    </div>
                </div>
                <div class="card">
                    <h2>Today's Attendance</h2>
                    <div style="display:flex; gap:12px; margin-top:12px;">
                        <span class="badge badge-present">Present: ${presentToday}</span>
                        <span class="badge badge-late">Late: ${lateToday}</span>
                        <span class="badge badge-absent">Absent: ${absentToday}</span>
                    </div>
                </div>
            </c:when>
            <c:when test="${dashboardCategory == 'SECONDARY'}">
                <div style="display:grid; grid-template-columns: repeat(4, 1fr); gap:16px; margin-bottom:20px;">
                    <div class="card" style="margin-bottom:0; text-align:center;">
                        <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${classCount}</div>
                        <div style="color:#6B6670; font-size:13px; margin-top:4px;">Forms/Streams</div>
                    </div>
                    <div class="card" style="margin-bottom:0; text-align:center;">
                        <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${studentCount}</div>
                        <div style="color:#6B6670; font-size:13px; margin-top:4px;">Total Students</div>
                    </div>
                    <div class="card" style="margin-bottom:0; text-align:center;">
                        <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${subjectCount}</div>
                        <div style="color:#6B6670; font-size:13px; margin-top:4px;">Total Subjects</div>
                    </div>
                    <div class="card" style="margin-bottom:0; text-align:center;">
                        <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${attendanceRate}</div>
                        <div style="color:#6B6670; font-size:13px; margin-top:4px;">Attendance Rate</div>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <div style="display:grid; grid-template-columns: repeat(4, 1fr); gap:16px; margin-bottom:20px;">
                    <div class="card" style="margin-bottom:0; text-align:center;">
                        <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${studentCount}</div>
                        <div style="color:#6B6670; font-size:13px; margin-top:4px;">Total Students</div>
                    </div>
                    <div class="card" style="margin-bottom:0; text-align:center;">
                        <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${subjectCount}</div>
                        <div style="color:#6B6670; font-size:13px; margin-top:4px;">Total Courses</div>
                    </div>
                    <div class="card" style="margin-bottom:0; text-align:center;">
                        <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${classCount}</div>
                        <div style="color:#6B6670; font-size:13px; margin-top:4px;">Total Departments</div>
                    </div>
                    <div class="card" style="margin-bottom:0; text-align:center;">
                        <div style="font-family:'IBM Plex Mono', monospace; font-size:28px; font-weight:600; color:var(--ink);">${registrationStatus}</div>
                        <div style="color:#6B6670; font-size:13px; margin-top:4px;">Registration Status</div>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>

        <c:if test="${dashboardCategory != 'UNIVERSITY'}">
            <div class="card">
                <h2>Today's Attendance</h2>
                <div style="display:flex; gap:12px; margin-top:12px;">
                    <span class="badge badge-present">Present: ${presentToday}</span>
                    <span class="badge badge-late">Late: ${lateToday}</span>
                    <span class="badge badge-absent">Absent: ${absentToday}</span>
                </div>
            </div>
        </c:if>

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

        <!-- ── ML Intelligence Panel ──────────────────────── -->
        <div class="card">
            <div style="display:flex; justify-content:space-between; align-items:flex-start; margin-bottom:16px;">
                <div>
                    <h2>Intelligence Panel</h2>
                    <p style="color:#6B6670; font-size:13px; margin-top:2px;">
                        Powered by ML absenteeism prediction &middot;
                        <c:choose>
                            <c:when test="${not empty lastMLRun}">
                                Last run: ${lastMLRun}
                            </c:when>
                            <c:otherwise>No analysis run yet</c:otherwise>
                        </c:choose>
                    </p>
                </div>
                <form method="post" action="${pageContext.request.contextPath}/admin/ml">
                    <input type="hidden" name="action" value="runML">
                    <button type="submit" class="btn btn-secondary">
                        Run ML Analysis Now
                    </button>
                </form>
            </div>

            <!-- At-risk students -->
            <h3 style="font-size:15px; margin-bottom:10px;">
                At-Risk Students
                <c:if test="${atRiskCount > 0}">
                    <span class="badge badge-absent" style="margin-left:8px;">${atRiskCount}</span>
                </c:if>
            </h3>
            <c:choose>
                <c:when test="${empty atRiskStudents}">
                    <p style="color:#6B6670; font-size:14px; margin-bottom:16px;">
                        No high-risk students detected. Run ML analysis to update.
                    </p>
                </c:when>
                <c:otherwise>
                    <table style="margin-bottom:20px;">
                        <thead>
                            <tr>
                                <th>Student</th>
                                <th>Subject</th>
                                <th>Risk</th>
                                <th>Absence Rate</th>
                                <th>Streak</th>
                                <th>SMS Tone</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="r" items="${atRiskStudents}">
                                <tr>
                                    <td style="font-weight:600;">${r.studentName}</td>
                                    <td style="color:#6B6670;">${r.subjectName}</td>
                                    <td>
                                        <span class="badge ${r.riskBadge}">${r.riskLevel}</span>
                                    </td>
                                    <td style="font-family:'IBM Plex Mono',monospace; font-size:13px;">
                                        ${r.absencePct}
                                    </td>
                                    <td style="font-family:'IBM Plex Mono',monospace; font-size:13px;">
                                        ${r.consecutiveAbsences} session(s)
                                    </td>
                                    <td>
                                        <span class="badge
                                            ${r.smsTone == 'CRITICAL' ? 'badge-absent' :
                                              r.smsTone == 'URGENT'   ? 'badge-absent' :
                                              r.smsTone == 'CONCERNED'? 'badge-late'   :
                                              'badge-present'}">
                                            ${r.smsTone}
                                        </span>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>

            <!-- Anomaly flags -->
            <h3 style="font-size:15px; margin-bottom:10px;">
                Anomaly Flags — Pending Review
                <c:if test="${anomalyCount > 0}">
                    <span class="badge badge-late" style="margin-left:8px;">${anomalyCount}</span>
                </c:if>
            </h3>
            <c:choose>
                <c:when test="${empty pendingAnomalies}">
                    <p style="color:#6B6670; font-size:14px;">
                        No anomalies pending review.
                    </p>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                            <tr>
                                <th>Subject</th>
                                <th>Date</th>
                                <th>Absence Rate</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="f" items="${pendingAnomalies}">
                                <tr>
                                    <td style="font-weight:600;">${f.subjectName}</td>
                                    <td style="font-family:'IBM Plex Mono',monospace; font-size:13px;">
                                        ${f.flagDate}
                                    </td>
                                    <td style="font-family:'IBM Plex Mono',monospace; font-size:13px;">
                                        ${f.absencePct}
                                    </td>
                                    <td>
                                        <div style="display:flex; gap:6px;">
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/ml"
                                                  style="display:inline;">
                                                <input type="hidden" name="action" value="approve">
                                                <input type="hidden" name="flagId" value="${f.id}">
                                                <button type="submit" class="btn"
                                                        style="padding:6px 12px; font-size:13px;">
                                                    Approve SMS
                                                </button>
                                            </form>
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/ml"
                                                  style="display:inline;">
                                                <input type="hidden" name="action" value="suppress">
                                                <input type="hidden" name="flagId" value="${f.id}">
                                                <button type="submit" class="btn btn-danger"
                                                        style="padding:6px 12px; font-size:13px;"
                                                        onclick="return confirm('Suppress SMS for this session? Parents will not be notified.')">
                                                    Suppress SMS
                                                </button>
                                            </form>
                                        </div>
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