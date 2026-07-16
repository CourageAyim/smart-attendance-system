<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="login-shell">
        <div class="login-panel">
            <div class="login-box">
                <h2 style="margin-bottom: 4px;">Sign In</h2>
                <p style="color:#6B6670; margin-bottom: 28px; font-size: 14px;">
                    Enter your credentials to continue
                </p>

                <% if (request.getAttribute("error") != null) { %>
                    <div class="error-msg"><%= request.getAttribute("error") %></div>
                <% } %>

                <form method="post" action="${pageContext.request.contextPath}/login">
                    <div class="form-group">
                        <label for="username">Username, Email, or Phone</label>
                        <input type="text" id="username" name="username" required autofocus>
                    </div>
                    <div class="form-group">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" required>
                    </div>
                    <button type="submit" class="btn" style="width:100%; margin-top: 8px;">Sign In</button>
                </form>
            </div>
        </div>
        <div class="login-hero">
            <h1>Smart School<br>Attendance System</h1>
        </div>
    </div>
</body>
</html>