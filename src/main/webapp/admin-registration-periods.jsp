<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Registration Periods - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="header-bar">
        <div>
            <h1>Registration Periods</h1>
            <p>Control when university students can enroll in or drop courses</p>
        </div>
        <a href="${pageContext.request.contextPath}/admin/dashboard"
           class="btn btn-secondary">Back to Dashboard</a>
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

    <!-- Current status banner -->
    <div class="card" style="background:${not empty currentPeriod ? '#DCE3DE' : '#E8D3D0'};
         border-color:${not empty currentPeriod ? '#3A5240' : '#9C4339'};
         color:${not empty currentPeriod ? '#3A5240' : '#9C4339'};">
        <c:choose>
            <c:when test="${not empty currentPeriod}">
                <strong>Registration is currently OPEN</strong> —
                ${currentPeriod.label} &middot;
                Closes: ${currentPeriod.endDate}
            </c:when>
            <c:otherwise>
                <strong>Registration is currently CLOSED</strong> —
                Students cannot enroll or drop courses right now.
            </c:otherwise>
        </c:choose>
    </div>

    <!-- Create new period -->
    <div class="card">
        <h2>Create a Registration Period</h2>
        <form method="post"
              action="${pageContext.request.contextPath}/admin/registration-periods"
              style="margin-top:14px;">
            <input type="hidden" name="action" value="create">
            <div style="display:grid; grid-template-columns:1fr 1fr 1fr 1fr auto; gap:14px; align-items:flex-end;">
                <div class="form-group" style="margin-bottom:0;">
                    <label>Academic Year</label>
                    <input type="text" name="academicYear" required
                           placeholder="e.g. 2025/2026">
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label>Semester</label>
                    <select name="semester" required
                            style="width:100%; padding:11px 12px;
                                   border:1px solid var(--line);
                                   border-radius:6px;
                                   background:var(--canvas);
                                   font-family:inherit;">
                        <option value="1">Semester 1</option>
                        <option value="2">Semester 2</option>
                        <option value="3">Semester 3</option>
                    </select>
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label>Start Date</label>
                    <input type="date" name="startDate" required>
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label>End Date</label>
                    <input type="date" name="endDate" required>
                </div>
                <button type="submit" class="btn">Create</button>
            </div>
        </form>
    </div>

    <!-- All periods -->
    <div class="card">
        <h2>All Registration Periods</h2>
        <c:choose>
            <c:when test="${empty periods}">
                <div class="empty-state">
                    <p>No registration periods created yet.</p>
                </div>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th>Period</th>
                            <th>Start Date</th>
                            <th>End Date</th>
                            <th>Status</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="p" items="${periods}">
                            <tr>
                                <td style="font-weight:600;">${p.label}</td>
                                <td style="font-family:'IBM Plex Mono',monospace;
                                           font-size:13px;">${p.startDate}</td>
                                <td style="font-family:'IBM Plex Mono',monospace;
                                           font-size:13px;">${p.endDate}</td>
                                <td>
                                    <span class="badge
                                        ${p.statusLabel == 'OPEN' ? 'badge-present' :
                                          p.statusLabel == 'UPCOMING' ? 'badge-late' :
                                          'badge-absent'}">
                                        ${p.statusLabel}
                                    </span>
                                </td>
                                <td>
                                    <div style="display:flex; gap:6px;">
                                        <c:if test="${p.active && p.statusLabel == 'OPEN'}">
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/registration-periods"
                                                  style="display:inline;">
                                                <input type="hidden" name="action" value="close">
                                                <input type="hidden" name="periodId" value="${p.id}">
                                                <button type="submit"
                                                        class="btn btn-secondary"
                                                        style="padding:6px 12px; font-size:13px;"
                                                        onclick="return confirm('Close this period early? Students will no longer be able to enroll.')">
                                                    Close Early
                                                </button>
                                            </form>
                                        </c:if>
                                        <form method="post"
                                              action="${pageContext.request.contextPath}/admin/registration-periods"
                                              style="display:inline;">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="periodId" value="${p.id}">
                                            <button type="submit"
                                                    class="btn btn-danger"
                                                    style="padding:6px 12px; font-size:13px;"
                                                    onclick="return confirm('Delete this period?')">
                                                Delete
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