package security.servlets.file;

import security.db.User;
import security.utils.FileManager;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.UUID;

@WebServlet("/view")
public class ViewServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect("login");
            return;
        }

        String safename = req.getParameter("file");
        if (safename == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // Validate UUID format to prevent Path Traversal
        try {
            String uuidPart = safename.replace(".txt", "");
            UUID.fromString(uuidPart);
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid file identifier.");
            return;
        }

        // Fetch original filename from DB
        String originalFilename = safename; // Fallback
        try (java.sql.Connection conn = security.db.DatabaseManager.getConnection();
                java.sql.PreparedStatement ps = conn
                        .prepareStatement("SELECT filename FROM files WHERE safename = ?")) {
            ps.setString(1, safename);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    originalFilename = rs.getString("filename");
                }
            }
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }

        File file = FileManager.getFile(safename);
        if (file.exists() && file.isFile()) {
            String content = new String(Files.readAllBytes(file.toPath()));

            req.setAttribute("content", content);
            req.setAttribute("filename", originalFilename); // Pass original name
            req.getRequestDispatcher("/WEB-INF/views/view.jsp").forward(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found.");
        }
    }
}
