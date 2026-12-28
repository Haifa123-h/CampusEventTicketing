// Serves organiser event management and attendance pages.
package org.example.campuseventticketing.web;

import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.example.campuseventticketing.security.CurrentUser;
import org.example.campuseventticketing.service.EventService;

/** Handles organiser-owned event create, edit, and attendance pages. */
@WebServlet(name = "OrganiserServlet", urlPatterns = "/organiser/*")
public class OrganiserServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORM_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @EJB private EventService eventService;
    @Inject private CurrentUser currentUser;

    /** Creates the servlet for container-managed use. */
    public OrganiserServlet() { }

    /** Routes organiser event pages.
     * @param request incoming request
     * @param response outgoing response
     * @throws ServletException when JSP forwarding fails
     * @throws IOException when request processing fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        setShell(request);
        if (path == null || "/events".equals(path)) {
            request.setAttribute("events", eventService.findMyEvents(currentUser.getId()));
            forward(request, response, "/WEB-INF/views/organiser-events.jsp");
            return;
        }
        if ("/events/new".equals(path)) {
            setChoices(request);
            request.setAttribute("eventForm", true);
            forward(request, response, "/WEB-INF/views/organiser-event-form.jsp");
            return;
        }
        if (path.matches("/events/[1-9][0-9]*/edit")) {
            Long id = pathId(path, 2);
            var event = eventService.findMyEvents(currentUser.getId()).stream()
                    .filter(item -> item.getId().equals(id)).findFirst();
            if (event.isEmpty()) { response.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
            request.setAttribute("event", event.orElseThrow());
            setChoices(request);
            request.setAttribute("eventForm", true);
            forward(request, response, "/WEB-INF/views/organiser-event-form.jsp");
            return;
        }
        if (path.matches("/events/[1-9][0-9]*/attendance")) {
            Long id = pathId(path, 2);
            try {
                request.setAttribute("eventId", id);
                request.setAttribute("attendees", eventService.findAttendance(currentUser.getId(), id));
                forward(request, response, "/WEB-INF/views/organiser-attendance.jsp");
            } catch (SecurityException exception) { response.sendError(HttpServletResponse.SC_FORBIDDEN); }
            return;
        }
        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    /** Saves an event submitted with a valid session CSRF token.
     * @param request incoming form request
     * @param response outgoing response
     * @throws ServletException when JSP forwarding fails
     * @throws IOException when request processing fails
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!"/events/save".equals(request.getPathInfo())) { response.sendError(404); return; }
        try {
            String id = request.getParameter("id");
            Long eventId = id == null || id.isBlank() ? null : Long.valueOf(id);
            LocalDateTime startsAt = LocalDateTime.parse(request.getParameter("startsAt"), FORM_TIME);
            int capacity = Integer.parseInt(request.getParameter("capacity"));
            Long venueId = Long.valueOf(request.getParameter("venueId"));
            Long categoryId = Long.valueOf(request.getParameter("categoryId"));
            if (eventId == null) {
                eventService.createEvent(currentUser.getId(), request.getParameter("title"),
                        request.getParameter("description"), startsAt, capacity, venueId, categoryId);
            } else {
                eventService.updateEvent(currentUser.getId(), eventId, request.getParameter("title"),
                        request.getParameter("description"), startsAt, capacity, venueId, categoryId);
            }
            response.sendRedirect(request.getContextPath() + "/organiser/events");
        } catch (SecurityException exception) { response.sendError(HttpServletResponse.SC_FORBIDDEN); }
        catch (RuntimeException exception) {
            setShell(request);
            setChoices(request);
            request.setAttribute("eventError", "Please check the event details and capacity.");
            request.setAttribute("eventForm", true);
            forward(request, response, "/WEB-INF/views/organiser-event-form.jsp");
        }
    }

    /** Loads the form venue and category choices.
     * @param request request to populate
     */
    private void setChoices(HttpServletRequest request) {
        var choices = eventService.formChoices();
        request.setAttribute("venues", choices.get(0));
        request.setAttribute("categories", choices.get(1));
    }

    /** Populates shared layout values.
     * @param request request to populate
     */
    private void setShell(HttpServletRequest request) {
        request.setAttribute("currentUser", currentUser);
        request.setAttribute("navRole", "ORGANISER");
        request.setAttribute("pageTitle", "Organiser events");
    }

    /** Parses the id segment in an event action path.
     * @param path the event path
     * @param segment the one-based split segment index
     * @return the event id
     */
    private Long pathId(String path, int segment) {
        try { return Long.valueOf(path.split("/")[segment]); }
        catch (RuntimeException exception) { return -1L; }
    }

    /** Forwards to a protected JSP.
     * @param request incoming request
     * @param response outgoing response
     * @param path internal JSP path
     * @throws ServletException when JSP forwarding fails
     * @throws IOException when forwarding fails
     */
    private void forward(HttpServletRequest request, HttpServletResponse response, String path)
            throws ServletException, IOException { request.getRequestDispatcher(path).forward(request, response); }
}
