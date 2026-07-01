<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>System Setup - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .setup-shell {
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            background: var(--canvas);
        }
        .setup-card {
            background: var(--paper);
            border: 1px solid var(--line);
            border-radius: 10px;
            box-shadow: var(--shadow);
            padding: 40px;
            width: 100%;
            max-width: 560px;
        }
        .school-type-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 14px;
            margin: 20px 0;
        }
        .school-type-option {
            position: relative;
        }
        .school-type-option input[type="radio"] {
            position: absolute;
            opacity: 0;
            width: 0;
        }
        .school-type-option label {
            display: flex;
            flex-direction: column;
            align-items: center;
            padding: 20px 12px;
            border: 2px solid var(--line);
            border-radius: 8px;
            cursor: pointer;
            text-align: center;
            transition: all 0.15s ease;
            background: var(--paper);
        }
        .school-type-option input[type="radio"]:checked + label {
            border-color: var(--ink);
            background: var(--canvas);
        }
        .school-type-option label .icon {
            font-size: 28px;
            margin-bottom: 8px;
        }
        .school-type-option label .type-name {
            font-weight: 700;
            font-size: 14px;
            color: var(--ink);
        }
        .school-type-option label .type-desc {
            font-size: 12px;
            color: var(--text-muted);
            margin-top: 4px;
        }
    </style>
</head>
<body>
<div class="setup-shell">
    <div class="setup-card">
        <h1 style="margin-bottom: 4px;">System Setup</h1>
        <p style="color: var(--text-muted); margin-bottom: 28px; font-size:14px;">
            Configure your institution type. This decision controls enrollment rules,
            attendance logic, and notification behavior. It can only be set once.
        </p>

        <% if (request.getAttribute("error") != null) { %>
            <div class="error-msg"><%= request.getAttribute("error") %></div>
        <% } %>

        <form method="post" action="${pageContext.request.contextPath}/setup">

            <div class="form-group">
                <label for="schoolName">Institution Name</label>
                <input type="text" id="schoolName" name="schoolName" required
                       placeholder="e.g. Government High School Buea">
            </div>

            <label style="font-weight:600; font-size:14px; display:block; margin-bottom:6px;">
                Institution Type
            </label>
            <p style="font-size:13px; color:var(--text-muted); margin-bottom:4px;">
                Select the type that matches your institution's academic structure.
            </p>

            <div class="school-type-grid">
                <div class="school-type-option">
                    <input type="radio" id="typePrimary" name="schoolType"
                           value="PRIMARY" required>
                    <label for="typePrimary">
                        <span class="icon">🏫</span>
                        <span class="type-name">Primary</span>
                        <span class="type-desc">One class, fixed subjects for all students</span>
                    </label>
                </div>
                <div class="school-type-option">
                    <input type="radio" id="typeSecondary" name="schoolType"
                           value="SECONDARY">
                    <label for="typeSecondary">
                        <span class="icon">🎒</span>
                        <span class="type-name">Secondary</span>
                        <span class="type-desc">Core subjects + student electives</span>
                    </label>
                </div>
                <div class="school-type-option">
                    <input type="radio" id="typeUniversity" name="schoolType"
                           value="UNIVERSITY">
                    <label for="typeUniversity">
                        <span class="icon">🎓</span>
                        <span class="type-name">University</span>
                        <span class="type-desc">Students self-enroll in individual courses</span>
                    </label>
                </div>
            </div>

            <button type="submit" class="btn" style="width:100%; margin-top:8px;">
                Complete Setup
            </button>
        </form>
    </div>
</div>
</body>
</html>