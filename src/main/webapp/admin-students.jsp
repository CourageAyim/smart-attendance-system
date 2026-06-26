<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Students - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="header-bar">
        <div>
            <h1>Manage Students</h1>
            <p>Register students and assign them to classes</p>
        </div>
        <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary">Back to Dashboard</a>
    </div>

    <c:if test="${not empty sessionScope.flashMessage}">
        <div class="card" style="background:#DCE3DE; border-color:#3A5240; color:#3A5240; padding:14px 20px; margin-bottom:16px;">
            ${sessionScope.flashMessage}
        </div>
        <c:remove var="flashMessage" scope="session"/>
    </c:if>

    <c:if test="${not empty error}">
        <div class="error-msg">${error}</div>
    </c:if>

    <!-- Add / Edit form -->
    <div class="card">
        <h2>
            <c:choose>
                <c:when test="${not empty editStudent}">Edit Student</c:when>
                <c:otherwise>Add a Student</c:otherwise>
            </c:choose>
        </h2>

        <form method="post" action="${pageContext.request.contextPath}/admin/students" style="margin-top:16px;">
            <input type="hidden" name="action" value="${not empty editStudent ? 'update' : 'add'}">
            <c:if test="${not empty editStudent}">
                <input type="hidden" name="id" value="${editStudent.id}">
            </c:if>

            <div style="display:grid; grid-template-columns:1fr 1fr; gap:14px;">
                <div class="form-group" style="margin-bottom:0;">
                    <label>Full Name</label>
                    <input type="text" name="fullName" required
                           value="${not empty editStudent ? editStudent.fullName : ''}"
                           placeholder="e.g. MBAH John">
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label>Matricule</label>
                    <input type="text" name="matricule" required
                           value="${not empty editStudent ? editStudent.matricule : ''}"
                           placeholder="e.g. UNI25001">
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label>Parent Phone</label>
                    <input type="text" name="parentPhone" required
                           value="${not empty editStudent ? editStudent.parentPhone : ''}"
                           placeholder="+237670000000">
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label>Parent Name</label>
                    <input type="text" name="parentName"
                           value="${not empty editStudent ? editStudent.parentName : ''}"
                           placeholder="e.g. MBAH Peter">
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label>Class</label>
                    <select name="classId" style="width:100%; padding:11px 12px; border:1px solid var(--line); border-radius:6px; background:var(--canvas); font-family:inherit;">
                        <option value="">— None (University standalone) —</option>
                        <c:forEach var="entry" items="${classes}">
                            <option value="${entry.key}"
                                ${not empty editStudent && editStudent.classId == entry.key ? 'selected' : ''}>
                                ${entry.value}
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label>Gender</label>
                    <select name="gender" style="width:100%; padding:11px 12px; border:1px solid var(--line); border-radius:6px; background:var(--canvas); font-family:inherit;">
                        <option value="M" ${not empty editStudent && editStudent.gender == 'M' ? 'selected' : ''}>Male</option>
                        <option value="F" ${not empty editStudent && editStudent.gender == 'F' ? 'selected' : ''}>Female</option>
                    </select>
                </div>
            </div>

            <div style="margin-top:18px; display:flex; gap:10px;">
                <button type="submit" class="btn">
                    <c:choose>
                        <c:when test="${not empty editStudent}">Save Changes</c:when>
                        <c:otherwise>Add Student</c:otherwise>
                    </c:choose>
                </button>
                <c:if test="${not empty editStudent}">
                    <a href="${pageContext.request.contextPath}/admin/students" class="btn btn-secondary">Cancel</a>
                </c:if>
            </div>
        </form>
    </div>

    <!-- Students list -->
    <div class="card">
        <h2>All Students (${students.size()})</h2>
        <c:choose>
            <c:when test="${empty students}">
                <div class="empty-state"><p>No students registered yet.</p></div>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th>Name</th>
                            <th>Matricule</th>
                            <th>Class</th>
                            <th>Parent Phone</th>
                            <th>Gender</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="s" items="${students}">
                            <tr>
                                <td style="font-weight:600;">${s.fullName}</td>
                                <td style="font-family:'IBM Plex Mono',monospace; font-size:13px;">${s.matricule}</td>
                                <td style="color:#6B6670;">
                                    <c:choose>
                                        <c:when test="${empty s.className}">— Standalone —</c:when>
                                        <c:otherwise>${s.className}</c:otherwise>
                                    </c:choose>
                                </td>
                                <td style="font-family:'IBM Plex Mono',monospace; font-size:13px;">${s.parentPhone}</td>
                                <td>${s.gender == 'M' ? 'Male' : 'Female'}</td>
                                <td>
                                    <div style="display:flex; gap:6px;">
                                        <a href="${pageContext.request.contextPath}/admin/students?edit=${s.id}"
                                           class="btn btn-secondary" style="padding:6px 12px; font-size:13px;">Edit</a>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/students"
                                              style="display:inline;">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${s.id}">
                                            <button type="submit" class="btn btn-danger"
                                                    style="padding:6px 12px; font-size:13px;"
                                                    onclick="return confirm('Delete ${s.fullName}? This cannot be undone.')">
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