// Handles the browser request for the database-backed user count.
package org.example.campuseventticketing.web;

import java.io.IOException;
import org.example.campuseventticketing.service.UserService;
import jakarta.ejb.EJB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Serves the database-backed status page at {@code /status}. */
@WebServlet(name = "StatusServlet", urlPatterns = "/status")
public class StatusServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @EJB
    private UserService userService;

    /** Loads the user count and forwards the request to the protected JSP.
     * @param request the HTTP request
     * @param response the HTTP response
     * @throws ServletException if forwarding to the JSP fails
     * @throws IOException if request or response processing fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("userCount", userService.countUsers());
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/status.jsp");
        dispatcher.forward(request, response);
    }
}
