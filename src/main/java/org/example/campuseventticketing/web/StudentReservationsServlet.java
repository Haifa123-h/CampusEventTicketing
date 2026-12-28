// Serves a student's reservation list and owner-checked cancellation requests.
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
import org.example.campuseventticketing.service.ReservationException;
import org.example.campuseventticketing.service.ReservationFailure;
import org.example.campuseventticketing.service.ReservationService;

/** Displays the current student's tickets and processes cancellation forms. */
@WebServlet(name = "StudentReservationsServlet", urlPatterns = "/student/reservations")
public class StudentReservationsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @EJB
    private ReservationService reservationService;

    @Inject
    private CurrentUser currentUser;

    /** Creates the student reservations controller for container-managed use. */
    public StudentReservationsServlet() {
        // The container injects the service and authenticated session identity.
    }

    /** Loads reservations belonging to the authenticated student.
     * @param request the incoming HTTP request
     * @param response the outgoing HTTP response
     * @throws ServletException if forwarding to the JSP fails
     * @throws IOException if request processing fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("currentUser", currentUser);
        request.setAttribute("navRole", UserRole.STUDENT.name());
        request.setAttribute("pageTitle", "My reservations");
        request.setAttribute("reservations", reservationService.findMyReservations(currentUser.getId()));
        var session = request.getSession(false);
        if (session != null) {
            request.setAttribute("reservationMessage", session.getAttribute("reservationMessage"));
            request.setAttribute("reservationError", session.getAttribute("reservationError"));
            session.removeAttribute("reservationMessage");
            session.removeAttribute("reservationError");
        }
        request.getRequestDispatcher("/WEB-INF/views/student-reservations.jsp")
                .forward(request, response);
    }

    /** Cancels only the ticket identified by a CSRF-protected form.
     * @param request the incoming HTTP request
     * @param response the outgoing HTTP response
     * @throws ServletException if servlet processing fails
     * @throws IOException if redirecting fails
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            reservationService.cancelReservation(
                    currentUser.getId(), request.getParameter("ticketCode"));
            request.getSession().setAttribute("reservationMessage", "Your reservation was cancelled.");
        } catch (ReservationException exception) {
            if (exception.getFailure() == ReservationFailure.TICKET_NOT_FOUND) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (exception.getFailure() == ReservationFailure.NOT_OWNER
                    || exception.getFailure() == ReservationFailure.NOT_STUDENT) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            request.getSession().setAttribute("reservationError", exception.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/student/reservations");
    }
}
