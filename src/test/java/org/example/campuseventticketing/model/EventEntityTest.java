// Verifies the M2 entity graph and seat calculation with H2.
package org.example.campuseventticketing.model;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Checks entity relationships, ticket persistence, and seat values on H2. */
class EventEntityTest {
    private EntityManagerFactory entityManagerFactory;
    private EntityManager entityManager;

    /** Opens the RESOURCE_LOCAL H2 persistence unit for this test. */
    @BeforeEach
    void setUp() {
        entityManagerFactory = Persistence.createEntityManagerFactory("campusEventTestPU");
        entityManager = entityManagerFactory.createEntityManager();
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

    /** Persists the full graph and confirms its foreign-key relationships. */
    @Test
    void eventReservationAndTicketRelationshipsPersistWithSeatsLeft() {
        entityManager.getTransaction().begin();
        User organiser = new User("organiser", "organiser@test.invalid", testHash(), UserRole.ORGANISER);
        User student = new User("student", "student@test.invalid", testHash(), UserRole.STUDENT);
        Venue venue = new Venue("Test Hall", "North Campus");
        Category category = new Category("Technology");
        entityManager.persist(organiser);
        entityManager.persist(student);
        entityManager.persist(venue);
        entityManager.persist(category);
        Event event = new Event("Test event", "An event used to verify persistence.",
                LocalDateTime.now().plusDays(2), 1, organiser, venue, category);
        entityManager.persist(event);
        Reservation reservation = new Reservation(
                student, event, LocalDateTime.now(), ReservationStatus.CONFIRMED);
        entityManager.persist(reservation);
        Ticket ticket = new Ticket(reservation, "test-ticket-code");
        entityManager.persist(ticket);
        entityManager.getTransaction().commit();
        entityManager.clear();

        Event loaded = entityManager.find(Event.class, event.getId());
        Reservation loadedReservation = entityManager.find(Reservation.class, reservation.getId());
        Ticket loadedTicket = entityManager.find(Ticket.class, ticket.getId());
        assertNotNull(loaded);
        assertEquals(1, loaded.getCapacity());
        assertEquals(1, loaded.getSeatsLeft());
        assertEquals("Test Hall", loaded.getVenue().getName());
        assertEquals("Technology", loaded.getCategory().getName());
        assertEquals("student", loadedReservation.getUser().getUsername());
        assertEquals(ReservationStatus.CONFIRMED, loadedReservation.getStatus());
        assertEquals("test-ticket-code", loadedTicket.getUniqueCode());
    }

    /** Creates a low-cost BCrypt hash for test entities.
     * @return a test-only password hash
     */
    private String testHash() {
        return BCrypt.hashpw("test-only-password", BCrypt.gensalt(4));
    }
}
