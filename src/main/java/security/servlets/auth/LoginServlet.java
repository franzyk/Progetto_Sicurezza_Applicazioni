package security.servlets.auth;

import security.db.User;
import security.db.UserDAO;
import security.utils.PasswordUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        // Generic error message for security
        String errorMessage = "Invalid email or password.";

        User user = userDAO.findByEmail(email);

        if (user != null && PasswordUtils.checkPassword(password, user.getPasswordHash())) {
            // Authentication Successful

            // Session Fixation Protection: Invalidate old session and create a new one
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = req.getSession(true);
            newSession.setAttribute("user", user);

            // Set session timeout (e.g., 30 minutes)
            newSession.setMaxInactiveInterval(30 * 60);

            resp.sendRedirect(req.getContextPath() + "/home");
        } else {
            req.setAttribute("error", errorMessage);
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }
}

