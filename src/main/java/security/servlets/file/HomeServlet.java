package security.servlets.file;

import security.db.DatabaseManager;
import security.db.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect("login");
            return;
        }

        List<FileEntry> files = new ArrayList<>();
        String sql = "SELECT f.filename, f.safename, u.email as uploader " +
                "FROM files f JOIN users u ON f.user_id = u.id ORDER BY f.uploaded_at DESC";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                files.add(new FileEntry(
                        rs.getString("filename"),
                        rs.getString("safename"),
                        rs.getString("uploader")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        req.setAttribute("files", files);
        req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
    }

    public static class FileEntry {
        private String filename;
        private String safename;
        private String uploader;

        public FileEntry(String filename, String safename, String uploader) {
            this.filename = filename;
            this.safename = safename;
            this.uploader = uploader;
        }

        public String getFilename() {
            return filename;
        }

        public String getSafename() {
            return safename;
        }

        public String getUploader() {
            return uploader;
        }
    }
}

