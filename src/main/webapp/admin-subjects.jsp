<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Subjects - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .toggle-btn {
            background: none;
            border: none;
            color: var(--accent);
            cursor: pointer;
            font-size: 14px;
            font-weight: 600;
            padding: 0;
            text-decoration: underline;
        }
        #newSubjectFields { display: none; margin-top: 12px; }
    </style>
</head>
<body>
<div class="container">
    <div class="header-bar">
        <div>
            <h1>Manage Subjects</h1>
            <p>Subjects, courses, and class-teacher assignments across all school levels</p>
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

    <!-- Add offering form -->
    <div class="card">
        <h2>Add a Subject Offering</h2>
        <p style="color:#6B6670; font-size:13px; margin-bottom:16px;">
            An offering links an existing subject (or a new one) to a class and teacher.
            The same subject (e.g. "Chemistry") can be offered to multiple classes by different teachers.
        </p>

        <form method="post" action="${pageContext.request.contextPath}/admin/subjects">
            <input type="hidden" name="action" value="addOffering">

            <!-- Pick existing subject OR create new -->
            <div class="form-group">
                <label>Subject</label>
                <select name="subjectId" id="subjectSelect"
                        style="width:100%; padding:11px 12px; border:1px solid var(--line); border-radius:6px; background:var(--canvas); font-family:inherit;"
                        onchange="toggleNewSubject(this.value)">
                    <option value="">— Create a new subject —</option>
                    <c:forEach var="sub" items="${subjects}">
                        <option value="${sub.id}">${sub.name} (${sub.code})</option>
                    </c:forEach>
                </select>
            </div>

            <!-- New subject fields (shown only when "Create new" is selected) -->
            <div id="newSubjectFields">
                <div style="display:grid; grid-template-columns:2fr 1fr; gap:14px;">
                    <div class="form-group" style="margin-bottom:0;">
                        <label>Subject Name</label>
                        <input type="text" name="newSubjectName" placeholder="e.g. Chemistry">
                    </div>
                    <div class="form-group" style="margin-bottom:0;">
                        <label>Subject Code (unique)</label>
                        <input type="text" name="newSubjectCode" placeholder="e.g. CHM401">
                    </div>
                </div>
            </div>

            <!-- Class + Teacher -->
            <div style="display:grid; grid-template-columns:1fr 1fr; gap:14px; margin-top:14px;">
                <div class="form-group" style="margin-bottom:0;">
                    <label>Class (leave blank for standalone university course)</label>
                    <select name="classId"
                            style="width:100%; padding:11px 12px; border:1px solid var(--line); border-radius:6px; background:var(--canvas); font-family:inherit;">
                        <option value="">— None (standalone) —</option>
                        <c:forEach var="entry" items="${classes}">
                            <option value="${entry.key}">${entry.value}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label>Teacher / Lecturer</label>
                    <select name="teacherId" required
                            style="width:100%; padding:11px 12px; border:1px solid var(--line); border-radius:6px; background:var(--canvas); font-family:inherit;">
                        <c:forEach var="t" items="${teachers}">
                            <option value="${t.id}">${t.fullName}</option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <button type="submit" class="btn" style="margin-top:18px;">Create Offering</button>
        </form>
    </div>

    <!-- Existing offerings list -->
    <div class="card">
        <h2>All Subject Offerings</h2>
        <c:choose>
            <c:when test="${empty offerings}">
                <div class="empty-state"><p>No subject offerings yet.</p></div>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th>Subject</th>
                            <th>Code</th>
                            <th>Class</th>
                            <th>Teacher</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="o" items="${offerings}">
                            <tr>
                                <td style="font-weight:600;">${o.subjectName}</td>
                                <td style="font-family:'IBM Plex Mono',monospace; font-size:13px;">${o.subjectCode}</td>
                                <td style="color:#6B6670;">
                                    <c:choose>
                                        <c:when test="${empty o.className}">— Standalone —</c:when>
                                        <c:otherwise>${o.className}</c:otherwise>
                                    </c:choose>
                                </td>
                                <td style="color:#6B6670;">${o.teacherName}</td>
                                <td>
                                    <div style="display:flex; gap:6px;">
                                        <a href="${pageContext.request.contextPath}/admin/enrollments?offeringId=${o.id}"
                                           class="btn btn-secondary" style="padding:6px 12px; font-size:13px;">
                                           Manage Enrollment
                                        </a>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/subjects"
                                              style="display:inline;">
                                            <input type="hidden" name="action" value="deleteOffering">
                                            <input type="hidden" name="offeringId" value="${o.id}">
                                            <button type="submit" class="btn btn-danger"
                                                    style="padding:6px 12px; font-size:13px;"
                                                    onclick="return confirm('Remove this offering? Enrolled students and attendance records will also be deleted.')">
                                                Remove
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

<script>
    // Show/hide new subject name+code fields depending on dropdown selection
    function toggleNewSubject(val) {
        document.getElementById('newSubjectFields').style.display =
            (val === '') ? 'block' : 'none';
    }

    // Show on load if no existing subjects
    window.onload = function() {
        toggleNewSubject(document.getElementById('subjectSelect').value);
    };
</script>
</body>
</html>