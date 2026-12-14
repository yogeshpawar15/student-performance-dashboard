<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page isELIgnored="false" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | Student Performance Dashboard</title>

    <style>
        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
            font-family: Arial, sans-serif;
        }

        body {
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            background: linear-gradient(135deg, #101b3f, #263f78);
            padding: 20px;
        }

        .login-card {
            width: 100%;
            max-width: 480px;
            background: white;
            padding: 38px;
            border-radius: 18px;
            box-shadow: 0 15px 45px rgba(0, 0, 0, 0.25);
        }

        .brand {
            text-align: center;
            margin-bottom: 30px;
        }

        .brand h1 {
            color: #172554;
            font-size: 25px;
            margin-bottom: 8px;
        }

        .brand p {
            color: #64748b;
            font-size: 14px;
        }

        .form-group {
            margin-bottom: 20px;
        }

        label {
            display: block;
            margin-bottom: 8px;
            color: #334155;
            font-weight: bold;
            font-size: 14px;
        }

        input {
            width: 100%;
            padding: 13px;
            border: 1px solid #cbd5e1;
            border-radius: 8px;
            font-size: 15px;
        }

        input:focus {
            outline: none;
            border-color: #2563eb;
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.12);
        }

        button {
            width: 100%;
            padding: 14px;
            background: #2563eb;
            color: white;
            border: none;
            border-radius: 8px;
            font-size: 16px;
            font-weight: bold;
            cursor: pointer;
        }

        button:hover {
            background: #1d4ed8;
        }

        .error {
            background: #fee2e2;
            color: #b91c1c;
            padding: 12px;
            border-radius: 8px;
            margin-bottom: 18px;
            font-size: 14px;
        }

        .footer {
            text-align: center;
            color: #94a3b8;
            font-size: 12px;
            margin-top: 25px;
        }
        .roles { border:0; margin-bottom:24px; }
        .roles legend { font-size:14px; font-weight:bold; color:#334155; margin-bottom:10px; }
        .role-grid { display:grid; grid-template-columns:repeat(3,minmax(0,1fr)); gap:8px; }
        .role-grid label { position:relative; margin:0; cursor:pointer; }
        .role-grid input { position:absolute; opacity:0; width:1px; height:1px; }
        .role-grid span { display:block; text-align:center; padding:14px 4px; border:1px solid #cbd5e1; border-radius:10px; }
        .role-grid input:checked + span { border-color:#2563eb; background:#eff6ff; color:#1d4ed8; }
        .role-grid input:focus-visible + span { outline:3px solid #93c5fd; }
        .login-heading { font-size:20px; color:#172554; margin-bottom:18px; }
        @media(max-width:420px) { .login-card { padding:22px; } }
    </style>
</head>

<body>

<div class="login-card">

    <div class="brand">
        <h1>Student Performance</h1>
        <p>Academic Management System</p>
    </div>

    <% if (request.getAttribute("error") != null) { %>
        <div class="error">
            <%= request.getAttribute("error") %>
        </div>
    <% } %>

    <form action="${pageContext.request.contextPath}/login" method="post">
        <input type="hidden" name="csrfToken"
            value="${sessionScope.csrfToken}" />

        <% String selectedRole = request.getParameter("loginRole");
           if (!"ADMIN".equals(selectedRole) && !"TEACHER".equals(selectedRole)) selectedRole = "STUDENT"; %>
        <fieldset class="roles">
            <legend>Select account type</legend>
            <div class="role-grid">
                <label><input type="radio" name="loginRole" value="STUDENT" <%= "STUDENT".equals(selectedRole) ? "checked" : "" %> required><span>Student</span></label>
                <label><input type="radio" name="loginRole" value="TEACHER" <%= "TEACHER".equals(selectedRole) ? "checked" : "" %> required><span>Teacher</span></label>
                <label><input type="radio" name="loginRole" value="ADMIN" <%= "ADMIN".equals(selectedRole) ? "checked" : "" %> required><span>Admin</span></label>
            </div>
        </fieldset>
        <h2 class="login-heading" id="loginHeading"> <%= "ADMIN".equals(selectedRole) ? "Admin" : "TEACHER".equals(selectedRole) ? "Teacher" : "Student" %> Login</h2>
        <div class="form-group">
            <label for="username">Username</label>
            <input type="text" id="username" name="username" autocomplete="username"
                   placeholder="Enter your username" required>
        </div>

        <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password" autocomplete="current-password"
                   placeholder="Enter your password" required>
            <label><input type="checkbox" id="showPassword" style="width:auto"> Show password</label>
        </div>

        <button type="submit" id="signIn">Sign In</button>

    </form>

    <div class="footer">
        Student Performance Dashboard © 2026
    </div>

</div>

<script src="${pageContext.request.contextPath}/assets/js/login-role.js" defer></script>
</body>
</html>
