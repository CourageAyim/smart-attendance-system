<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Enrollments - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <div class="header-bar">
            <div>
                <h1>${offering.subjectName}</h1>
                <p>
                    ${offering.subjectCode}
                    <c:if test="${not empty offering.className}"> &middot; ${offering.className}</c:if>
                    &middot; ${offering.teacherName}
                </p>
            </div>
            <a href="${pageContext.request.contextPath}/admin/subjects" class="btn btn-secondary">Back to Subjects</a>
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

        <!-- Enroll a new student -->
        <div class="card">
            <h2>Enroll a Student</h2>
            <c:choose>
                <c:when test="${empty unenrolledStudents}">
                    <p style="color:#6B6670; margin-top:10px; font-size:14px;">
                        All registered students are already enrolled in this offering.
                    </p>
                </c:when>
                <c:otherwise>
                    <form method="post" action="${pageContext.request.contextPath}/admin/enrollments"
                          style="display:flex; gap:12px; align-items:flex-end; margin-top:14px;">
                        <input type="hidden" name="offeringId" value="${offering.id}">
                        <input type="hidden" name="action" value="enroll">
                        <div class="form-group" style="margin-bottom:0; flex:1;">
                            <label for="studentId">Select student</label>
                            <select id="studentId" name="studentId" required
                                    style="width:100%; padding:11px 12px; border:1px solid var(--line); border-radius:6px; background:var(--canvas); font-family:inherit;">
                                <c:forEach var="s" items="${unenrolledStudents}">
                                    <option value="${s.id}">${s.fullName} (${s.matricule})</option>
                                </c:forEach>
                            </select>
                        </div>
                        <button type="submit" class="btn">Enroll</button>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- Currently enrolled students -->
        <div class="card">
            <h2>Enrolled Students</h2>
            <c:choose>
                <c:when test="${empty enrolled}">
                    <div class="empty-state"><p>No students enrolled yet.</p></div>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                            <tr>
                                <th>Student</th>
                                <th>Matricule</th>
                                <th>Class</th>
                                <th>Enrolled At</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="e" items="${enrolled}">
                                <tr>
                                    <td style="font-weight:600;">${e.studentName}</td>
                                    <td style="font-family:'IBM Plex Mono',monospace; font-size:13px; color:#6B6670;">
                                        <!-- matricule not on Enrollment model, join would be needed — show dash for now -->
                                        —
                                    </td>
                                    <td style="color:#6B6670;">${e.className}</td>
                                    <td style="font-size:13px; color:#6B6670;">${e.enrolledAt}</td>
                                    <td>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/enrollments"
                                              style="display:inline;">
                                            <input type="hidden" name="offeringId" value="${offering.id}">
                                            <input type="hidden" name="action" value="unenroll">
                                            <input type="hidden" name="studentId" value="${e.studentId}">
                                            <button type="submit" class="btn btn-danger"
                                                    style="padding:6px 12px; font-size:13px;"
                                                    onclick="return confirm('Remove this student from the offering?')">
                                                Remove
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