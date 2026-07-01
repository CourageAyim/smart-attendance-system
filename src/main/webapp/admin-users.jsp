<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Users - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="header-bar">
        <div>
            <h1>Manage Users</h1>
            <p>Create and manage teacher and student login accounts</p>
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

    <!-- Create new user -->
    <div class="card">
        <h2>Create a User Account</h2>
        <p style="color:#6B6670; font-size:13px; margin-bottom:16px;">
            Student accounts allow university students to log in and
            self-enroll in courses. Teacher accounts allow staff to mark attendance.
        </p>
        <form method="post" action="${pageContext.request.contextPath}/admin/users"
              style="margin-top:14px;">
            <input type="hidden" name="action" value="create">
            <div style="display:grid; grid-template-columns:1fr 1fr; gap:14px;">
                <div class="form-group" style="margin-bottom:0;">
                    <label>Full Name</label>
                    <input type="text" name="fullName" required
                           placeholder="e.g. NKENG Paul">
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label>Username</label>
                    <input type="text" name="username" required
                           placeholder="e.g. nkeng.paul">
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label>Password (min 6 characters)</label>
                    <input type="password" name="password" required
                           placeholder="••••••••">
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label>Email (optional)</label>
                    <input type="email" name="email"
                           placeholder="e.g. nkeng@ub.cm">
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label>Role</label>
                    <select name="role" required
                            style="width:100%; padding:11px 12px;
                                   border:1px solid var(--line);
                                   border-radius:6px;
                                   background:var(--canvas);
                                   font-family:inherit;">
                        <option value="STUDENT">Student</option>
                        <option value="TEACHER">Teacher</option>
                        <option value="ADMIN">Admin</option>
                    </select>
                </div>
            </div>
            <button type="submit" class="btn" style="margin-top:18px;">
                Create Account
            </button>
        </form>
    </div>

    <!-- All users -->
    <div class="card">
        <h2>All Users (${users.size()})</h2>
        <c:choose>
            <c:when test="${empty users}">
                <div class="empty-state"><p>No users found.</p></div>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th>Full Name</th>
                            <th>Username</th>
                            <th>Email</th>
                            <th>Role</th>
                            <th>Created</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="u" items="${users}">
                            <tr>
                                <td style="font-weight:600;">${u.fullName}</td>
                                <td style="font-family:'IBM Plex Mono',monospace;
                                           font-size:13px;">${u.username}</td>
                                <td style="color:#6B6670; font-size:13px;">${u.email}</td>
                                <td>
                                    <span class="badge
                                        ${u.role == 'ADMIN' ? 'badge-absent' :
                                          u.role == 'TEACHER' ? 'badge-late' :
                                          'badge-present'}">
                                        ${u.role}
                                    </span>
                                </td>
                                <td style="font-size:13px; color:#6B6670;">
                                    ${u.createdAt}
                                </td>
                                <td>
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/admin/users"
                                          style="display:inline;">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="userId" value="${u.id}">
                                        <button type="submit" class="btn btn-danger"
                                                style="padding:6px 12px; font-size:13px;"
                                                onclick="return confirm('Delete ${u.fullName}? This cannot be undone.')">
                                            Delete
                                        </button>
                                    </form>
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