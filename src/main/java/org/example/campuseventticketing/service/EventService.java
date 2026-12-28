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
}
