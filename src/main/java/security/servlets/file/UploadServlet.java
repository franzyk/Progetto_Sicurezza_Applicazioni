package security.servlets.file;

import security.db.DatabaseManager;
import security.db.User;
import security.utils.FileManager;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet("/upload")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 1, // 1 MB
        maxFileSize = 1024 * 1024 * 10, // 10 MB
        maxRequestSize = 1024 * 1024 * 15 // 15 MB
)
public class UploadServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect("login");
            return;
        }

        Part filePart = req.getPart("file");
        String fileName = filePart.getSubmittedFileName();

        // Basic Extension Check (Defense in Depth) though Tika is authority
        if (fileName != null && !fileName.toLowerCase().endsWith(".txt")) {
            req.setAttribute("error", "Only .txt files are allowed (extension check).");
            req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
            return;
        }

        try (InputStream fileContent = filePart.getInputStream()) {

            // Save file securely (Concurrency and Tika check inside)
            String safeFilename = FileManager.saveFile(fileContent, fileName);

            // Store metadata in DB
            saveFileMetadata(user.getId(), fileName, safeFilename);

            resp.sendRedirect(req.getContextPath() + "/home?upload=success");

        } catch (IllegalArgumentException e) {
            req.setAttribute("error", "Security Error: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "System Error during upload.");
            req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
        }
    }

    private void saveFileMetadata(int userId, String originalName, String safeName) throws SQLException {
        String sql = "INSERT INTO files (user_id, filename, safename) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, originalName);
            ps.setString(3, safeName);
            ps.executeUpdate();
        }
    }
}

