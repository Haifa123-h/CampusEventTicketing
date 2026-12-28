// Verifies event list and detail mapping without a database.
package org.example.campuseventticketing.service;

import java.time.LocalDateTime;
import java.util.List;
import org.example.campuseventticketing.dto.EventDetails;
import org.example.campuseventticketing.dto.EventSummary;
import org.example.campuseventticketing.model.Category;
import org.example.campuseventticketing.model.Event;
import org.example.campuseventticketing.model.User;
import org.example.campuseventticketing.model.UserRole;
import org.example.campuseventticketing.model.Venue;
import org.example.campuseventticketing.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Tests event DTO mapping and missing-event behavior. */
class EventServiceTest {
    private EventRepository eventRepository;
    private EventService eventService;

    /** Creates a service backed by a Mockito repository. */
    @BeforeEach
    void setUp() {
        eventRepository = mock(EventRepository.class);
        eventService = new EventService(eventRepository);
    }

    /** Maps upcoming event fields, including the seats-left value. */
    @Test
    void listUpcomingEventsMapsSummaryFields() {
        Event event = newEvent(3);
        when(eventRepository.findUpcoming(org.mockito.ArgumentMatchers.any(LocalDateTime.class)))
                .thenReturn(List.of(event));

        List<EventSummary> result = eventService.listUpcomingEvents();

        assertEquals(1, result.size());
        assertEquals("Service event", result.getFirst().getTitle());
        assertEquals("Test venue", result.getFirst().getVenueName());
        assertEquals("Learning", result.getFirst().getCategoryName());
        assertEquals(3, result.getFirst().getSeatsLeft());
    }

    /** Returns details for a known event and an empty result for an unknown id. */
    @Test
    void findEventDetailsMapsDetailsAndMissingEvent() {
        Event event = newEvent(7);
        when(eventRepository.findById(12L)).thenReturn(event);
        when(eventRepository.findById(13L)).thenReturn(null);

        var found = eventService.findEventDetails(12L);
        var missing = eventService.findEventDetails(13L);

        assertTrue(found.isPresent());
        EventDetails details = found.orElseThrow();
        assertEquals("Service event description", details.getDescription());
        assertEquals(7, details.getCapacity());
        assertEquals(7, details.getSeatsLeft());
        assertFalse(missing.isPresent());
    }

    /** Creates an event entity with its required associations.
     * @param capacity the event capacity
     * @return the event used by service tests
     */
    private Event newEvent(int capacity) {
        User organiser = new User("organiser", "organiser@test.invalid", "test-hash", UserRole.ORGANISER);
        return new Event("Service event", "Service event description", LocalDateTime.now().plusDays(2),
                capacity, organiser, new Venue("Test venue", "North campus"), new Category("Learning"));
    }
}
