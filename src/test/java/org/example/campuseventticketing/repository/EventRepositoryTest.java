// Exercises EventRepository against the isolated H2 test persistence unit.
package org.example.campuseventticketing.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.time.LocalDateTime;
import java.util.List;
import org.example.campuseventticketing.model.Category;
import org.example.campuseventticketing.model.Event;
import org.example.campuseventticketing.model.User;
import org.example.campuseventticketing.model.UserRole;
import org.example.campuseventticketing.model.Venue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Verifies event queries and seats-left data against H2. */
class EventRepositoryTest {
    private EntityManagerFactory entityManagerFactory;
    private EntityManager entityManager;
    private EventRepository eventRepository;

    /** Opens the RESOURCE_LOCAL H2 persistence unit for this test. */
    @BeforeEach
    void setUp() {
        entityManagerFactory = Persistence.createEntityManagerFactory("campusEventTestPU");
        entityManager = entityManagerFactory.createEntityManager();
        eventRepository = new EventRepository(entityManager);
    }

    /** Closes the test entity manager and its factory. */
    @AfterEach
    void tearDown() {
        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }

    /** Returns only future events in order and loads event details by id. */
    @Test
    void findsUpcomingEventsInOrderAndFindsById() {
        LocalDateTime now = LocalDateTime.now();
        entityManager.getTransaction().begin();
        User organiser = new User("organiser", "organiser@test.invalid", testHash(), UserRole.ORGANISER);
        Venue venue = new Venue("Test hall", "North campus");
        Category category = new Category("Community");
        entityManager.persist(organiser);
        entityManager.persist(venue);
        entityManager.persist(category);
        Event later = new Event("Later event", "Later description", now.plusDays(3), 10,
                organiser, venue, category);
        Event earlier = new Event("Earlier event", "Earlier description", now.plusDays(1), 1,
                organiser, venue, category);
        Event past = new Event("Past event", "Past description", now.minusDays(1), 2,
                organiser, venue, category);
        entityManager.persist(later);
        entityManager.persist(earlier);
        entityManager.persist(past);
        entityManager.getTransaction().commit();

        List<Event> upcoming = eventRepository.findUpcoming(now);

        assertEquals(List.of("Earlier event", "Later event"),
                upcoming.stream().map(Event::getTitle).toList());
        assertEquals(1, upcoming.getFirst().getSeatsLeft());
        assertNotNull(eventRepository.findById(earlier.getId()));
        assertNull(eventRepository.findById(9999L));
    }

    /** Creates a low-cost BCrypt hash for test entities.
     * @return a test-only password hash
     */
    private String testHash() {
        return BCrypt.hashpw("test-only-password", BCrypt.gensalt(4));
    }
}
