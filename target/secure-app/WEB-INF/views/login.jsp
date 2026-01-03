<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Login - Secure File Share</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
        </head>

        <body>
            <div class="glass-container">
                <h1>Welcome Back</h1>

                <c:if test="${not empty error}">
                    <div class="alert alert-error">
                        <c:out value="${error}" />
                    </div>
                </c:if>
                <c:if test="${param.registered}">
                    <div class="alert alert-success">Registration successful. Please login.</div>
                </c:if>
                <c:if test="${param.logout}">
                    <div class="alert alert-success">You have been logged out.</div>
                </c:if>

                <form action="login" method="post">
                    <div class="form-group">
                        <label for="email">Email Address</label>
                        <input type="email" id="email" name="email" placeholder="example@domain.com" required>
                    </div>
                    <div class="form-group">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" placeholder="Enter your password" required>
                    </div>
                    <button type="submit" class="btn">Sign In</button>
                </form>

                <div class="footer-link">
                    No account? <a href="register">Create an account</a>
                </div>
            </div>
        </body>

        </html>