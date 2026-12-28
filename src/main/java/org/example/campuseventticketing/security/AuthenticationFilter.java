// Enforces CSRF, authentication, and role access for browser requests.
package org.example.campuseventticketing.security;

import java.io.IOException;
import org.example.campuseventticketing.model.UserRole;
import jakarta.inject.Inject;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Protects browser POST requests and role-specific page routes. */
@WebFilter(urlPatterns = "/*")
public class AuthenticationFilter implements Filter {
    @Inject
    private CurrentUser currentUser;

    @Inject
    private CsrfTokenManager csrfTokenManager;

    /** Creates a filter for container-managed use. */
    public AuthenticationFilter() {
        // CDI injects the session principal and token manager.
    }

    /** Enforces CSRF on every POST and checks roles on protected page routes.
     * @param request the incoming servlet request
     * @param response the outgoing servlet response
     * @param chain the remaining servlet filter chain
     * @throws IOException if redirect or response processing fails
     * @throws ServletException if the downstream servlet fails
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!(request instanceof HttpServletRequest httpRequest)
                || !(response instanceof HttpServletResponse httpResponse)) {
            chain.doFilter(request, response);
            return;
        }

        String path = httpRequest.getServletPath();
        HttpSession session = httpRequest.getSession(false);
        if ("POST".equalsIgnoreCase(httpRequest.getMethod())
                && !csrfTokenManager.isValid(session, httpRequest.getParameter("csrfToken"))) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        if (!"/status".equals(path)
                && ("GET".equalsIgnoreCase(httpRequest.getMethod()) || session != null)) {
            session = session == null ? httpRequest.getSession(true) : session;
            httpRequest.setAttribute("csrfToken", csrfTokenManager.ensureToken(session));
        }

        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        UserRole requiredRole = requiredRoleForPath(path);
        if (requiredRole == null) {
            chain.doFilter(request, response);
            return;
        }
        if (!currentUser.isAuthenticated()) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }
        if (!hasRequiredRole(currentUser.getRole(), requiredRole)) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(request, response);
    }

    /** Returns whether a route is public without authentication.
     * @param path the servlet path
     * @return {@code true} for login, status, and event browsing
     */
    static boolean isPublicPath(String path) {
        return "/login".equals(path) || "/status".equals(path)
                || "/events".equals(path) || (path != null && path.startsWith("/events/"));
    }

    /** Returns the role required for a protected role page.
     * @param path the servlet path
     * @return the required role, or {@code null} for a non-role route
     */
    static UserRole requiredRoleForPath(String path) {
        if (isSectionPath(path, "/student")) {
            return UserRole.STUDENT;
        }
        if (isSectionPath(path, "/organiser")) {
            return UserRole.ORGANISER;
        }
        if (isSectionPath(path, "/admin")) {
            return UserRole.ADMIN;
        }
        return null;
    }

    /** Tests whether the current role matches a route's required role.
     * @param currentRole the authenticated role
     * @param requiredRole the role required by the route
     * @return {@code true} when the current role matches the required role
     */
    static boolean hasRequiredRole(UserRole currentRole, UserRole requiredRole) {
        return currentRole != null && requiredRole != null && currentRole == requiredRole;
    }

    /** Tests whether a path is a section root or a child of that section.
     * @param path the servlet path
     * @param section the role section path
     * @return {@code true} when the path belongs to the section
     */
    private static boolean isSectionPath(String path, String section) {
        return path != null && (path.equals(section) || path.startsWith(section + "/"));
    }
}
