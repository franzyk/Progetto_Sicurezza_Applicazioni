<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Secure Files - Dashboard</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
        </head>

        <body>
            <div class="glass-container wide">
                <div class="navbar">
                    <div class="brand">Secure File Share</div>
                    <div class="user-info">
                        Logged in as: <strong>
                            <c:out value="${username}" />
                        </strong> |
                        <a href="${pageContext.request.contextPath}/login?logout=true">Logout</a>
                    </div>
                </div>

                <h2>Your Files <span class="stats-badge">
                        <c:out value="${files.size()}" /> files
                    </span></h2>

                <!-- Upload Form -->
                <div class="upload-section" style="margin-bottom: 2rem;">
                    <form action="${pageContext.request.contextPath}/upload" method="post"
                        enctype="multipart/form-data">
                        <div class="form-group">
                            <label for="file">Upload New File</label>
                            <input type="file" id="file" name="file" accept=".txt" required>
                        </div>
                        <button type="submit" class="btn">Upload File</button>
                    </form>
                </div>

                <c:if test="${not empty message}">
                    <div class="alert alert-success">
                        <c:out value="${message}" />
                    </div>
                </c:if>
                <c:if test="${not empty error}">
                    <div class="alert alert-error">
                        <c:out value="${error}" />
                    </div>
                </c:if>

                <table>
                    <thead>
                        <tr>
                            <th>Filename</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty files}">
                                <c:forEach var="file" items="${files}">
                                    <tr>
                                        <td>
                                            <div class="file-name-cell">
                                                <span class="file-icon">📄</span>
                                                <c:out value="${file.filename}" />
                                            </div>
                                        </td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/view?file=<c:out value='${file.safename}'/>"
                                                class="btn btn-secondary"
                                                style="display:inline; padding: 0.4rem 0.8rem; font-size: 0.9rem;">View</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="2" style="text-align: center; color: var(--text-muted);">No files
                                        uploaded yet.</td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>

                <div class="app-footer">
                    <p>Secure File Share &copy; 2026 | Protected with industry-standard encryption</p>
                </div>
            </div>
        </body>

        </html>