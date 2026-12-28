// Encapsulates reads of events for the public event pages.
package org.example.campuseventticketing.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.List;
import org.example.campuseventticketing.model.Event;

/** Provides ordered upcoming-event and event-identifier lookups. */
@ApplicationScoped
public class EventRepository {
    @PersistenceContext(unitName = "campusEventPU")
    private EntityManager entityManager;

    /** Creates a repository for container-managed use. */
    public EventRepository() {
        // The container injects the persistence context after construction.
    }

    /** Creates a repository backed by a supplied entity manager for tests.
     * @param entityManager the test persistence context
     */
    EventRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /** Finds future events ordered by their scheduled start time.
     * @param now the current local time used to filter future events
     * @return the upcoming events in chronological order
     */
    public List<Event> findUpcoming(LocalDateTime now) {
        return entityManager.createQuery(
                        "SELECT event FROM Event event WHERE event.startsAt > :now "
                                + "ORDER BY event.startsAt ASC", Event.class)
                .setParameter("now", now)
                .getResultList();
    }

    /** Finds an event by its database identifier.
     * @param id the event identifier
     * @return the event, or {@code null} when it does not exist
     */
    public Event findById(Long id) {
        return entityManager.find(Event.class, id);
    }
}
