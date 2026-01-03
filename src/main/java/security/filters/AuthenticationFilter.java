package security.filters;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    // Public paths that do not require authentication
    private final List<String> publicPaths = Arrays.asList(
            "/login", "/register", "/static", "/css", "/js", "/images");

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // 1. Add Security Headers
        res.setHeader("X-Frame-Options", "DENY");
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        res.setHeader("Pragma", "no-cache"); // For HTTP/1.0 backward compatibility
        // CSP: Allow self, somewhat strict
        res.setHeader("Content-Security-Policy",
                "default-src 'self'; script-src 'self'; style-src 'self'; object-src 'none'; frame-ancestors 'none';");

        // Strict-Transport-Security (HSTS) - Only effective if served over HTTPS
        // res.setHeader("Strict-Transport-Security", "max-age=31536000;
        // includeSubDomains");

        // Set Cookie Security Flags manually if container doesn't support it fully
        // Note: Servlet 3.0+ supports SessionCookieConfig which is preferred in web.xml
        // or ServletContextListener,
        // but adding 'Secure; HttpOnly; SameSite=Strict' to Set-Cookie header manually
        // can be done via wrappers if needed.
        // For now, we rely on container config or explicit header manipulation if
        // necessary (though complex for JSESSIONID).
        // Let's ensure invalidation checks.

        // 2. Authentication Logic
        String path = req.getRequestURI().substring(req.getContextPath().length());

        boolean isPublic = publicPaths.stream().anyMatch(path::startsWith);
        HttpSession session = req.getSession(false);
        boolean isLoggedIn = (session != null && session.getAttribute("user") != null);

        if (isLoggedIn || isPublic) {
            chain.doFilter(request, response);
        } else {
            // Redirect to login if accessing protected resource
            res.sendRedirect(req.getContextPath() + "/login");
        }
    }

    @Override
    public void destroy() {
    }
}

