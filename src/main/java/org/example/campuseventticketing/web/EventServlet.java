// Routes public event-list and event-details browser requests.
package org.example.campuseventticketing.web;

import jakarta.ejb.EJB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.example.campuseventticketing.service.EventService;

/** Serves upcoming events at {@code /events} and details at {@code /events/{id}}. */
@WebServlet(name = "EventServlet", urlPatterns = "/events/*")
public class EventServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @EJB
    private EventService eventService;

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
        request.setAttribute("event", eventDetails.orElseThrow());
        forward(request, response, "/WEB-INF/views/event-details.jsp");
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

    /** Forwards a request to a protected JSP view.
     * @param request the request to forward
     * @param response the response to forward
     * @param viewPath the internal JSP path
     * @throws ServletException when forwarding fails
     * @throws IOException when forwarding fails
     */
    private void forward(HttpServletRequest request, HttpServletResponse response, String viewPath)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher(viewPath);
        dispatcher.forward(request, response);
    }
}
