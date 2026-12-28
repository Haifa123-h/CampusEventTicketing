// Routes role-protected section requests to their JSP placeholders.
package org.example.campuseventticketing.web;

import java.io.IOException;
import jakarta.inject.Inject;
import org.example.campuseventticketing.security.CurrentUser;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Forwards authorized role section routes to their corresponding views. */
@WebServlet(name = "ProtectedPageServlet", urlPatterns = {"/student/*", "/organiser/*", "/admin/*"})
public class ProtectedPageServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Inject
    private CurrentUser currentUser;

    /** Creates the role page router for container-managed use. */
    public ProtectedPageServlet() {
        // Servlet routing is configured by the annotation above.
    }

    /** Forwards a role section request to its protected JSP.
     * @param request the HTTP request
     * @param response the HTTP response
     * @throws ServletException if JSP forwarding fails
     * @throws IOException if request processing fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        String view = switch (path) {
            case "/student" -> "/WEB-INF/views/student.jsp";
            case "/organiser" -> "/WEB-INF/views/organiser.jsp";
            case "/admin" -> "/WEB-INF/views/admin.jsp";
            default -> null;
        };
        if (view == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute("currentUser", currentUser);
        request.setAttribute("navRole", currentUser.getRole().name());
        request.setAttribute("pageTitle", path.substring(1) + " home");
        RequestDispatcher dispatcher = request.getRequestDispatcher(view);
        dispatcher.forward(request, response);
    }
}
