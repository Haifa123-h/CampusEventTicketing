// Routes public event-list and event-details browser requests.
package org.example.campuseventticketing.web;

import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.example.campuseventticketing.model.UserRole;
import org.example.campuseventticketing.security.CurrentUser;
import org.example.campuseventticketing.service.EventService;
import org.example.campuseventticketing.service.ReservationException;
import org.example.campuseventticketing.service.ReservationFailure;
import org.example.campuseventticketing.service.ReservationService;

/** Serves upcoming events at {@code /events} and details at {@code /events/{id}}. */
@WebServlet(name = "EventServlet", urlPatterns = "/events/*")
public class EventServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @EJB
    private EventService eventService;

    @EJB
    private ReservationService reservationService;

    @Inject
    private CurrentUser currentUser;

    /** Creates a servlet for container-managed use. */
    public EventServlet() {
        // The container injects the event service after construction.
    }

    /** Loads the event list or details page for the requested path.
     * @param request the incoming HTTP request
     * @param response the outgoing HTTP response
     * @throws ServletException when JSP forwarding fails
     * @throws IOException when request or response processing fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo) || pathInfo.isEmpty()) {
            request.setAttribute("events", eventService.listUpcomingEvents());
            forward(request, response, "/WEB-INF/views/events.jsp");
            return;
        }
        Long eventId = parseEventId(pathInfo);
        if (eventId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        var eventDetails = eventService.findEventDetails(eventId);
        if (eventDetails.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute("canReserve", isStudent());
        request.setAttribute("event", eventDetails.orElseThrow());
        forward(request, response, "/WEB-INF/views/event-details.jsp");
    }

    /** Processes a student reservation request with the authenticated session identity.
     * @param request the incoming HTTP request
     * @param response the outgoing HTTP response
     * @throws ServletException when JSP forwarding fails
     * @throws IOException when request or response processing fails
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (currentUser == null || !currentUser.isAuthenticated()) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (currentUser.getRole() != UserRole.STUDENT) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Long eventId = parseReservationEventId(request.getPathInfo());
        if (eventId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            request.setAttribute("receipt", reservationService.reserve(currentUser.getId(), eventId));
            forward(request, response, "/WEB-INF/views/reservation-confirmation.jsp");
        } catch (ReservationException exception) {
            if (exception.getFailure() == ReservationFailure.EVENT_NOT_FOUND) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (exception.getFailure() == ReservationFailure.NOT_STUDENT) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            request.setAttribute("reservationError", exception.getMessage());
            request.setAttribute("canReserve", true);
            var event = eventService.findEventDetails(eventId);
            if (event.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("event", event.orElseThrow());
            forward(request, response, "/WEB-INF/views/event-details.jsp");
        }
    }

    /** Parses one positive numeric identifier from the wildcard path.
     * @param pathInfo the servlet path info
     * @return the parsed identifier, or {@code null} for an invalid path
     */
    private Long parseEventId(String pathInfo) {
        if (!pathInfo.matches("/[1-9][0-9]*")) {
            return null;
        }
        try {
            return Long.valueOf(pathInfo.substring(1));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /** Parses the event id from a reservation action path.
     * @param pathInfo the servlet path info
     * @return the event identifier, or {@code null} for an invalid path
     */
    private Long parseReservationEventId(String pathInfo) {
        if (pathInfo == null || !pathInfo.matches("/[1-9][0-9]*/reserve")) {
            return null;
        }
        int separator = pathInfo.indexOf('/', 1);
        try {
            return Long.valueOf(pathInfo.substring(1, separator));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /** Returns whether the current session belongs to a student.
     * @return {@code true} when an authenticated student is signed in
     */
    private boolean isStudent() {
        return currentUser != null
                && currentUser.isAuthenticated()
                && currentUser.getRole() == UserRole.STUDENT;
    }

    /** Forwards a request to a protected JSP view.
     * @param request the request to forward
     * @param response the response to forward
     * @param viewPath the internal JSP path
     * @throws ServletException when forwarding fails
     * @throws IOException when forwarding fails
     */
    private void forward(HttpServletRequest request, HttpServletResponse response, String viewPath)
            throws ServletException, IOException {
        request.setAttribute("currentUser", currentUser);
        if (currentUser != null && currentUser.isAuthenticated()) {
            request.setAttribute("navRole", currentUser.getRole().name());
        }
        RequestDispatcher dispatcher = request.getRequestDispatcher(viewPath);
        dispatcher.forward(request, response);
    }
}
