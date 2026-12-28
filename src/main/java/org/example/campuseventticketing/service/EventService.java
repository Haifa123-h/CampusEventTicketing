// Applies read rules and maps event entities to safe view DTOs.
package org.example.campuseventticketing.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.example.campuseventticketing.dto.EventDetails;
import org.example.campuseventticketing.dto.EventSummary;
import org.example.campuseventticketing.model.Event;
import org.example.campuseventticketing.repository.EventRepository;
import org.example.campuseventticketing.model.User;
import org.example.campuseventticketing.model.UserRole;
import org.example.campuseventticketing.model.Reservation;
import org.example.campuseventticketing.model.ReservationStatus;
import org.example.campuseventticketing.model.Event;
import org.example.campuseventticketing.dto.OrganiserReservation;
import org.example.campuseventticketing.dto.AdminReservation;

/** Supplies public event-list and details data. */
@Stateless
public class EventService {
    @Inject
    private EventRepository eventRepository;

    /** Creates a service for container-managed use. */
    public EventService() {
        // The container injects the event repository after construction.
    }

    /** Creates a service backed by the supplied repository for unit tests.
     * @param eventRepository the repository used by the service
     */
    EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    /** Returns upcoming events with safe fields for the public list.
     * @return the upcoming event summaries
     */
    public List<EventSummary> listUpcomingEvents() {
        return eventRepository.findUpcoming(LocalDateTime.now()).stream()
                .map(EventSummary::new)
                .toList();
    }

    /** Finds event details without exposing the persistence entity.
     * @param id the event identifier
     * @return the event details when the identifier exists
     */
    public Optional<EventDetails> findEventDetails(Long id) {
        Event event = eventRepository.findById(id);
        return Optional.ofNullable(event).map(EventDetails::new);
    }

    /** Lists the current organiser's events after verifying the active role.
     * @param actorId the authenticated user id
     * @return safe event details for owned events
     */
    public List<EventDetails> findMyEvents(Long actorId) {
        requireOrganiser(actorId);
        return eventRepository.findByOrganiser(actorId).stream().map(EventDetails::new).toList();
    }

    /** Creates an event owned by the authenticated organiser.
     * @param actorId the authenticated organiser id
     * @param title the event title
     * @param description the event description
     * @param startsAt the event start time
     * @param capacity the event capacity
     * @param venueId the selected venue id
     * @param categoryId the selected category id
     * @return safe details for the created event
     */
    public EventDetails createEvent(Long actorId, String title, String description,
            LocalDateTime startsAt, int capacity, Long venueId, Long categoryId) {
        User organiser = requireOrganiser(actorId);
        requireText(title, "title");
        requireText(description, "description");
        if (startsAt == null || capacity < 1) throw new IllegalArgumentException("start and capacity are required");
        var venue = eventRepository.findVenue(venueId);
        var category = eventRepository.findCategory(categoryId);
        if (venue == null || category == null) throw new IllegalArgumentException("venue and category are required");
        Event event = new Event(title.trim(), description.trim(), startsAt, capacity, organiser, venue, category);
        eventRepository.save(event);
        return new EventDetails(event);
    }

    /** Updates an owned event and prevents capacity below existing reservations.
     * @param actorId the authenticated organiser id
     * @param eventId the event id
     * @param title the event title
     * @param description the description
     * @param startsAt the start time
     * @param capacity the new capacity
     * @param venueId the venue id
     * @param categoryId the category id
     * @return the updated event details
     */
    public EventDetails updateEvent(Long actorId, Long eventId, String title, String description,
            LocalDateTime startsAt, int capacity, Long venueId, Long categoryId) {
        requireOrganiser(actorId);
        Event event = eventRepository.findById(eventId);
        if (event == null) throw new IllegalArgumentException("event not found");
        if (!actorId.equals(event.getOrganiser().getId())) throw new SecurityException("event is not owned by this organiser");
        var venue = eventRepository.findVenue(venueId);
        var category = eventRepository.findCategory(categoryId);
        event.updateDetails(title.trim(), description.trim(), startsAt, capacity, venue, category);
        return new EventDetails(event);
    }

    /** Lists confirmed attendees for an owned event.
     * @param actorId the authenticated organiser id
     * @param eventId the event id
     * @return confirmed reservations with ticket details
     */
    public List<OrganiserReservation> findAttendance(Long actorId, Long eventId) {
        requireOrganiser(actorId);
        Event event = eventRepository.findById(eventId);
        if (event == null) throw new IllegalArgumentException("event not found");
        if (!actorId.equals(event.getOrganiser().getId())) throw new SecurityException("event is not owned by this organiser");
        return event.getReservations().stream()
                .filter(reservation -> reservation.getStatus() == ReservationStatus.CONFIRMED)
                .map(OrganiserReservation::new).toList();
    }

    /** Returns venue and category choices for organiser forms.
     * @return two lists, venues first and categories second
     */
    public List<List<?>> formChoices() {
        return List.of(eventRepository.findVenues(), eventRepository.findCategories());
    }

    /** Lists all events for an active administrator.
     * @param actorId administrator id
     * @return all event details
     */
    public List<EventDetails> findAllEventsForAdmin(Long actorId) {
        requireAdmin(actorId);
        return eventRepository.findAll().stream().map(EventDetails::new).toList();
    }

    /** Lists confirmed reservations for an active administrator.
     * @param actorId administrator id
     * @return confirmed attendance rows across events
     */
    public List<AdminReservation> findAllAttendanceForAdmin(Long actorId) {
        requireAdmin(actorId);
        return eventRepository.findAll().stream().flatMap(event -> event.getReservations().stream())
                .filter(reservation -> reservation.getStatus() == ReservationStatus.CONFIRMED)
                .map(AdminReservation::new).toList();
    }

    /** Verifies an active administrator account.
     * @param actorId authenticated user id
     */
    private void requireAdmin(Long actorId) {
        User user = eventRepository.findUser(actorId);
        if (user == null || !user.isActive() || user.getRole() != UserRole.ADMIN) {
            throw new SecurityException("an active administrator is required");
        }
    }

    /** Checks that an actor is an active organiser.
     * @param actorId the authenticated user id
     * @return the organiser entity
     */
    private User requireOrganiser(Long actorId) {
        User user = eventRepository.findUser(actorId);
        if (user == null || !user.isActive() || user.getRole() != UserRole.ORGANISER) {
            throw new SecurityException("an active organiser is required");
        }
        return user;
    }

    /** Rejects blank required text.
     * @param value text to check
     * @param name the field label
     */
    private void requireText(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " is required");
    }
}
