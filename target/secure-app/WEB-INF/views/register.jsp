<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Register - Secure File Share</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
        </head>

        <body>
            <div class="glass-container">
                <h1>Create Account</h1>

                <c:if test="${not empty error}">
                    <div class="alert alert-error">
                        <c:out value="${error}" />
                    </div>
                </c:if>

                <form action="register" method="post">
                    <div class="form-group">
                        <label for="email">Email Address</label>
                        <input type="email" id="email" name="email" placeholder="example@domain.com" required>
                    </div>
                    <div class="form-group">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" placeholder="Create a strong password"
                            required>
                    </div>
                    <div class="form-group">
                        <label for="confirmPassword">Confirm Password</label>
                        <input type="password" id="confirmPassword" name="confirmPassword" placeholder="Repeat password"
                            required>
                    </div>
                    <button type="submit" class="btn">Register</button>
                </form>

                <div class="footer-link">
                    Already have an account? <a href="login">Sign in</a>
                </div>
            </div>
        </body>

        </html>