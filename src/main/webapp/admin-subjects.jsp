<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Subjects - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <div class="header-bar">
            <div>
                <h1>Manage Subjects</h1>
                <p>Subjects, courses, and periods across all school levels</p>
            </div>
            <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary">Back to Dashboard</a>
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

        <!-- Create new subject -->
        <div class="card">
            <h2>Add a Subject</h2>
            <form method="post" action="${pageContext.request.contextPath}/admin/subjects" style="margin-top:14px;">
                <div style="display:grid; grid-template-columns: 2fr 1fr 1.5fr 1.5fr auto; gap:14px; align-items:end;">
                    <div class="form-group" style="margin-bottom:0;">
                        <label for="name">Name</label>
                        <input type="text" id="name" name="name" placeholder="e.g. Chemistry" required>
                    </div>
                    <div class="form-group" style="margin-bottom:0;">
                        <label for="code">Code</label>
                        <input type="text" id="code" name="code" placeholder="e.g. CHM401">
                    </div>
                    <div class="form-group" style="margin-bottom:0;">
                        <label for="classId">Class (optional)</label>
                        <select id="classId" name="classId" style="width:100%; padding:11px 12px; border:1px solid var(--line); border-radius:6px; background:var(--canvas);">
                            <option value="">— None (standalone course) —</option>
                            <c:forEach var="entry" items="${classes}">
                                <option value="${entry.key}">${entry.value}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group" style="margin-bottom:0;">
                        <label for="teacherId">Teacher</label>
                        <select id="teacherId" name="teacherId" required style="width:100%; padding:11px 12px; border:1px solid var(--line); border-radius:6px; background:var(--canvas);">
                            <c:forEach var="t" items="${teachers}">
                                <option value="${t.id}">${t.fullName}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <button type="submit" class="btn">Add</button>
                </div>
            </form>
        </div>

        <!-- Existing subjects -->
        <div class="card">
            <h2>All Subjects</h2>
            <c:choose>
                <c:when test="${empty subjects}">
                    <div class="empty-state"><p>No subjects yet.</p></div>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                            <tr>
                                <th>Name</th>
                                <th>Code</th>
                                <th>Class</th>
                                <th>Teacher</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="sub" items="${subjects}">
                                <tr>
                                    <td style="font-weight:600;">${sub.name}</td>
                                    <td style="font-family:'IBM Plex Mono', monospace; font-size:13px;">${sub.code}</td>
                                    <td style="color:#6B6670;">
                                        <c:choose>
                                            <c:when test="${empty sub.className}">— standalone —</c:when>
                                            <c:otherwise>${sub.className}</c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td style="color:#6B6670;">${sub.teacherName}</td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/admin/enrollments?subjectId=${sub.id}"
                                           class="btn btn-secondary" style="padding:6px 12px; font-size:13px;">Manage Enrollment</a>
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