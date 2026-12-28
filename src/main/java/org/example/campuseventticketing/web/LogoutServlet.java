// Ends the current browser session through a CSRF-protected POST.
package org.example.campuseventticketing.web;

import java.io.IOException;
import org.example.campuseventticketing.security.CurrentUser;
import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Invalidates the authenticated session at {@code /logout}. */
@WebServlet(name = "LogoutServlet", urlPatterns = "/logout")
public class LogoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Inject
    private CurrentUser currentUser;

    /** Creates a servlet for container-managed use. */
    public LogoutServlet() {
        // CDI injects the current session principal.
    }

    /** Clears the principal, invalidates the session, and returns to login.
     * @param request the HTTP request
     * @param response the HTTP response
     * @throws IOException if redirect processing fails
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        currentUser.clear();
        if (request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login");
    }
}
