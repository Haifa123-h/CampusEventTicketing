// Serves administrator user, attendance, and reservation management pages.
package org.example.campuseventticketing.web;

import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.example.campuseventticketing.model.UserRole;
import org.example.campuseventticketing.security.CurrentUser;
import org.example.campuseventticketing.service.EventService;
import org.example.campuseventticketing.service.ReservationService;
import org.example.campuseventticketing.service.UserService;

/** Handles administrator account and attendance pages. */
@WebServlet(name = "AdminServlet", urlPatterns = "/admin/*")
public class AdminServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @EJB private UserService userService;
    @EJB private EventService eventService;
    @EJB private ReservationService reservationService;
    @Inject private CurrentUser currentUser;

    /** Creates the servlet for container-managed use. */
    public AdminServlet() { }

    /** Loads administrator pages.
     * @param request incoming request
     * @param response outgoing response
     * @throws ServletException when JSP forwarding fails
     * @throws IOException when request processing fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setShell(request);
        try {
            if ("/users".equals(request.getPathInfo())) {
                request.setAttribute("users", userService.listUsers(currentUser.getId()));
                request.setAttribute("roles", UserRole.values());
                forward(request, response, "/WEB-INF/views/admin-users.jsp");
                return;
            }
            if ("/attendance".equals(request.getPathInfo())) {
                request.setAttribute("attendance", eventService.findAllAttendanceForAdmin(currentUser.getId()));
                forward(request, response, "/WEB-INF/views/admin-attendance.jsp");
                return;
            }
        } catch (SecurityException exception) { response.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    /** Processes CSRF-protected administrator actions.
     * @param request incoming form request
     * @param response outgoing response
     * @throws ServletException when JSP forwarding fails
     * @throws IOException when request processing fails
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!"/action".equals(request.getPathInfo())) { response.sendError(404); return; }
        try {
            String action = request.getParameter("action");
            if ("create".equals(action)) {
                userService.createUserForAdmin(currentUser.getId(), request.getParameter("username"),
                        request.getParameter("email"), request.getParameter("password"),
                        UserRole.valueOf(request.getParameter("role")));
                response.sendRedirect(request.getContextPath() + "/admin/users?created=1");
                return;
            }
            Long targetId = Long.valueOf(request.getParameter("userId"));
            if ("role".equals(action)) {
                userService.changeRole(currentUser.getId(), targetId, UserRole.valueOf(request.getParameter("role")));
                response.sendRedirect(request.getContextPath() + "/admin/users?updated=1");
                return;
            }
            if ("disable".equals(action)) {
                userService.disableUser(currentUser.getId(), targetId);
                response.sendRedirect(request.getContextPath() + "/admin/users?updated=1");
                return;
            }
            if ("cancel".equals(action)) {
                reservationService.cancelReservation(currentUser.getId(), request.getParameter("ticketCode"));
                response.sendRedirect(request.getContextPath() + "/admin/attendance?cancelled=1");
                return;
            }
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SecurityException exception) { response.sendError(HttpServletResponse.SC_FORBIDDEN); }
        catch (RuntimeException exception) {
            response.sendRedirect(request.getContextPath() + "/admin/users?error=1");
        }
    }

    /** Populates shared page-shell attributes.
     * @param request request to populate
     */
    private void setShell(HttpServletRequest request) {
        request.setAttribute("currentUser", currentUser);
        request.setAttribute("navRole", "ADMIN");
        request.setAttribute("pageTitle", "Administrator");
    }

    /** Forwards a protected request to a JSP.
     * @param request incoming request
     * @param response outgoing response
     * @param path internal JSP path
     * @throws ServletException when JSP forwarding fails
     * @throws IOException when forwarding fails
     */
    private void forward(HttpServletRequest request, HttpServletResponse response, String path)
            throws ServletException, IOException { request.getRequestDispatcher(path).forward(request, response); }
}
