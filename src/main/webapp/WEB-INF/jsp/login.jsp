<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page isELIgnored="false" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | Student Performance Dashboard</title>

    <link rel="icon" href="${pageContext.request.contextPath}/assets/images/mark.svg"><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/campus.css"></head>
<body class="sign-in">
<main class="entry">
  <div class="entry-art" aria-hidden="true"></div>
  <section class="entry-side">
    <button type="button" id="appearance">Dark mode</button>
    <div class="entry-content">
      <div class="portal-name"><img width="46" height="46" src="${pageContext.request.contextPath}/assets/images/mark.svg" alt="">SPD Portal</div>
      <h1>Welcome back</h1>
      <p>Sign in to your Student Performance Dashboard.</p>
<% if (request.getAttribute("error") != null) { %>
        <div class="error" role="alert">
            <%= request.getAttribute("error") %>
        </div>
    <% } %>

    <form action="${pageContext.request.contextPath}/login" method="post">
        <input type="hidden" name="csrfToken"
            value="${sessionScope.csrfToken}" />

        <% String selectedRole = request.getParameter("loginRole");
           if (!"ADMIN".equals(selectedRole) && !"TEACHER".equals(selectedRole)) selectedRole = "STUDENT"; %>
        <fieldset class="roles">
            <legend>Choose your role</legend>
            <div class="role-grid">
                <label><input type="radio" name="loginRole" value="STUDENT" <%= "STUDENT".equals(selectedRole) ? "checked" : "" %> required><span>Student</span></label>
                <label><input type="radio" name="loginRole" value="TEACHER" <%= "TEACHER".equals(selectedRole) ? "checked" : "" %> required><span>Teacher</span></label>
                <label><input type="radio" name="loginRole" value="ADMIN" <%= "ADMIN".equals(selectedRole) ? "checked" : "" %> required><span>Admin</span></label>
            </div>
        </fieldset>
        <h2 hidden class="login-heading" id="loginHeading"> <%= "ADMIN".equals(selectedRole) ? "Admin" : "TEACHER".equals(selectedRole) ? "Teacher" : "Student" %> Login</h2>
        <div class="form-group">
            <label for="username">Username</label>
            <input type="text" id="username" name="username" autocomplete="username"
                   placeholder="Enter your username" required>
        </div>

        <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password" autocomplete="current-password"
                   placeholder="Enter your password" required>
            <label class="show"><input type="checkbox" id="showPassword" style="width:auto"> Show password</label>
        </div>

        <button type="submit" id="signIn">Sign In</button>

    </form>

    </div>
  </section>
</main>
<script src="${pageContext.request.contextPath}/assets/js/login-role.js" defer></script>
</body>
</html>
