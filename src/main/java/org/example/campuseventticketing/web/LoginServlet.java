// Handles browser login without retaining submitted credentials.
package org.example.campuseventticketing.web;

import java.io.IOException;
import java.util.Optional;
import org.example.campuseventticketing.dto.UserIdentity;
import org.example.campuseventticketing.model.UserRole;
import org.example.campuseventticketing.security.CurrentUser;
import org.example.campuseventticketing.security.CsrfTokenManager;
import org.example.campuseventticketing.service.UserService;
import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Serves the public login form and starts authenticated sessions. */
@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String GENERIC_ERROR = "Invalid username or password.";

    @EJB
    private UserService userService;

    @Inject
    private CurrentUser currentUser;

    @Inject
    private CsrfTokenManager csrfTokenManager;

    /** Creates a servlet for container-managed use. */
    public LoginServlet() {
        // The application server injects the service and session beans.
    }

    /** Forwards GET requests to the public login form.
     * @param request the HTTP request
     * @param response the HTTP response
     * @throws ServletException if JSP forwarding fails
     * @throws IOException if request processing fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        forwardToLogin(request, response);
    }

    /** Authenticates credentials and redirects to the user's role section.
     * @param request the HTTP request
     * @param response the HTTP response
     * @throws ServletException if JSP forwarding fails
     * @throws IOException if request processing fails
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Optional<UserIdentity> identity = userService.authenticate(
                request.getParameter("username"), request.getParameter("password"));
        if (identity.isEmpty()) {
            request.setAttribute("loginError", GENERIC_ERROR);
            forwardToLogin(request, response);
            return;
        }

        request.changeSessionId();
        currentUser.setIdentity(identity.get());
        csrfTokenManager.rotateToken(request.getSession(false));
        response.sendRedirect(request.getContextPath() + rolePath(identity.get().getRole()));
    }

    /** Forwards a request to the login view with a usable CSRF token.
     * @param request the HTTP request
     * @param response the HTTP response
     * @throws ServletException if JSP forwarding fails
     * @throws IOException if request processing fails
     */
    private void forwardToLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("currentUser", currentUser);
        request.setAttribute(
                "csrfToken", csrfTokenManager.ensureToken(request.getSession(true)));
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/login.jsp");
        dispatcher.forward(request, response);
    }

    /** Selects the landing route for an authenticated role.
     * @param role the verified user role
     * @return the role-specific route
     */
    private String rolePath(UserRole role) {
        return switch (role) {
            case STUDENT -> "/student";
            case ORGANISER -> "/organiser";
            case ADMIN -> "/admin";
        };
    }
}
