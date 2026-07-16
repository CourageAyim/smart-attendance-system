<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Register Institution - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="login-shell">
        <div class="login-panel" style="max-width: 560px;">
            <div class="login-box">
                <h2 style="margin-bottom: 4px;">Register Your Institution</h2>
                <p style="color:#6B6670; margin-bottom: 28px; font-size: 14px;">
                    Create an administrator account and set up your institution in one step.
                </p>

                <% if (request.getAttribute("error") != null) { %>
                    <div class="error-msg"><%= request.getAttribute("error") %></div>
                <% } %>

                <form method="post" action="${pageContext.request.contextPath}/register">
                    <div class="form-group">
                        <label for="fullName">Full Name</label>
                        <input type="text" id="fullName" name="fullName" required>
                    </div>
                    <div class="form-group">
                        <label for="username">Username</label>
                        <input type="text" id="username" name="username" required>
                    </div>
                    <div class="form-group">
                        <label for="email">Email</label>
                        <input type="email" id="email" name="email" required>
                    </div>
                    <div class="form-group">
                        <label for="phone">Phone</label>
                        <input type="text" id="phone" name="phone" placeholder="Optional">
                    </div>
                    <div class="form-group">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" required>
                    </div>
                    <div class="form-group">
                        <label for="institutionName">Institution Name</label>
                        <input type="text" id="institutionName" name="institutionName" required>
                    </div>
                    <div class="form-group">
                        <label for="institutionCategory">Institution Category</label>
                        <select id="institutionCategory" name="institutionCategory" required>
                            <option value="">Select category</option>
                            <option value="PRIMARY">Primary School</option>
                            <option value="SECONDARY">Secondary School</option>
                            <option value="UNIVERSITY">University</option>
                        </select>
                    </div>
                    <button type="submit" class="btn" style="width:100%; margin-top: 8px;">Register Institution</button>
                </form>

                <p style="margin-top: 18px; font-size: 13px; color: #6B6670;">
                    Already have an account? <a href="${pageContext.request.contextPath}/login">Sign in</a>
                </p>
            </div>
        </div>
    </div>
</body>
</html>
