// Encapsulates reads of events for the public event pages.
package org.example.campuseventticketing.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.List;
import org.example.campuseventticketing.model.Event;
import org.example.campuseventticketing.model.Venue;
import org.example.campuseventticketing.model.Category;
import org.example.campuseventticketing.model.User;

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

    /** Lists events owned by one organiser.
     * @param organiserId the authenticated organiser identifier
     * @return the organiser's events ordered by start time
     */
    public List<Event> findByOrganiser(Long organiserId) {
        return entityManager.createQuery("SELECT event FROM Event event WHERE event.organiser.id = :id ORDER BY event.startsAt", Event.class)
                .setParameter("id", organiserId).getResultList();
    }

    /** Lists all events ordered by start time for administrator views.
     * @return all persisted events
     */
    public List<Event> findAll() { return entityManager.createQuery("SELECT event FROM Event event ORDER BY event.startsAt", Event.class).getResultList(); }

    /** Saves a newly created event.
     * @param event the event to persist
     */
    public void save(Event event) { entityManager.persist(event); }

    /** Finds a venue by id.
     * @param id the venue id
     * @return the venue or null
     */
    public Venue findVenue(Long id) { return entityManager.find(Venue.class, id); }

    /** Finds a category by id.
     * @param id the category id
     * @return the category or null
     */
    public Category findCategory(Long id) { return entityManager.find(Category.class, id); }

    /** Lists all venues for the event form.
     * @return venues ordered by name
     */
    public List<Venue> findVenues() { return entityManager.createQuery("SELECT venue FROM Venue venue ORDER BY venue.name", Venue.class).getResultList(); }

    /** Lists all categories for the event form.
     * @return categories ordered by name
     */
    public List<Category> findCategories() { return entityManager.createQuery("SELECT category FROM Category category ORDER BY category.name", Category.class).getResultList(); }

    /** Finds a user by id for organiser authorization.
     * @param id the user id
     * @return the user or null
     */
    public User findUser(Long id) { return entityManager.find(User.class, id); }
}
