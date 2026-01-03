<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>View File - Secure File Share</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
        </head>

        <body>
            <div class="glass-container wide">
                <div class="navbar">
                    <div class="brand">File Viewer</div>
                    <div class="user-info">
                        <a href="${pageContext.request.contextPath}/home">← Back to Dashboard</a>
                    </div>
                </div>

                <h3>File: <span style="color: var(--primary-color)">
                        <c:out value="${filename}" />
                    </span></h3>

                <div class="code-block" id="fileContent">
                    <c:out value="${content}" />
                </div>

                <button class="copy-btn" onclick="copyToClipboard()">
                    📋 Copy to Clipboard
                </button>

                <script>
                    function copyToClipboard() {
                        const content = document.getElementById('fileContent').innerText;
                        navigator.clipboard.writeText(content).then(() => {
                            const btn = document.querySelector('.copy-btn');
                            btn.textContent = '✅ Copied!';
                            btn.classList.add('copied');
                            setTimeout(() => {
                                btn.textContent = '📋 Copy to Clipboard';
                                btn.classList.remove('copied');
                            }, 2000);
                        });
                    }
                </script>

            </div>
        </body>

        </html>