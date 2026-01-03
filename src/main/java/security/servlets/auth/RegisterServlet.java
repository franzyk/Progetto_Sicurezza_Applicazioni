package security.servlets.auth;

import security.db.User;
import security.db.UserDAO;
import security.utils.PasswordUtils;
import security.utils.SecurityUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        // Input Validation
        if (!SecurityUtils.isValidEmail(email)) {
            req.setAttribute("error", "Invalid email format.");
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
            return;
        }

        if (!SecurityUtils.isValidPassword(password)) {
            req.setAttribute("error",
                    "Password must be at least 8 characters, include number, uppercase, lowercase and special character.");
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
            return;
        }

        if (!password.equals(confirmPassword)) {
            req.setAttribute("error", "Passwords do not match.");
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
            return;
        }

        // Generic error message policy: Don't reveal if email already exists
        if (userDAO.findByEmail(email) != null) {
            // Fake success or generic error. Let's use generic error for simplicity but
            // vague.
            req.setAttribute("error", "Registration failed. Please check your data.");
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
            return;
        }

        String passwordHash = PasswordUtils.hashPassword(password);
        User newUser = new User(email, passwordHash);

        if (userDAO.registerUser(newUser)) {
            resp.sendRedirect(req.getContextPath() + "/login?registered=true");
        } else {
            req.setAttribute("error", "Registration failed due to server error.");
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
        }
    }
}

