// Proves reservation locking and rollback behavior against real H2 transactions.
package org.example.campuseventticketing.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.example.campuseventticketing.model.Category;
import org.example.campuseventticketing.model.Event;
import org.example.campuseventticketing.model.Reservation;
import org.example.campuseventticketing.model.ReservationStatus;
import org.example.campuseventticketing.model.Ticket;
import org.example.campuseventticketing.model.User;
import org.example.campuseventticketing.model.UserRole;
import org.example.campuseventticketing.model.Venue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Exercises the production reservation service using transaction-scoped H2 entity managers. */
class ReservationServiceTest {
    private EntityManagerFactory entityManagerFactory;
    private TicketCodeGenerator ticketCodeGenerator;
    private Long firstStudentId;
    private Long secondStudentId;
    private Long administratorId;

    /** Creates an H2 persistence factory and the shared test code generator. */
    @BeforeEach
    void setUp() {
        entityManagerFactory = Persistence.createEntityManagerFactory("campusEventTestPU");
        ticketCodeGenerator = new TicketCodeGenerator();
        Long[] studentIds = createTestUsers();
        firstStudentId = studentIds[0];
        secondStudentId = studentIds[1];
        administratorId = studentIds[2];
    }

    /** Closes the H2 persistence factory after each test. */
    @AfterEach
    void tearDown() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }

    /** Races two real transactions for one seat several times and counts persisted rows. */
    @Test
    void onlyOneConcurrentStudentReservesTheSingleSeatAcrossRepeatedRaces() throws Exception {
        List<Long> eventIds = createEvents(5);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            for (Long eventId : eventIds) {
                CountDownLatch ready = new CountDownLatch(2);
                CountDownLatch start = new CountDownLatch(1);
                Future<ReservationFailure> first = executor.submit(
                        () -> raceForSeat(firstStudentId, eventId, ready, start));
                Future<ReservationFailure> second = executor.submit(
                        () -> raceForSeat(secondStudentId, eventId, ready, start));
                ready.await();
                start.countDown();
                List<ReservationFailure> outcomes = java.util.Arrays.asList(first.get(), second.get());

                assertEquals(1, outcomes.stream().filter(failure -> failure == null).count());
                assertEquals(1, outcomes.stream().filter(failure -> failure == ReservationFailure.FULL).count());
                assertEventHasOneReservationAndTicket(eventId);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    /** Refuses duplicate, full, and started events without changing persisted state. */
    @Test
    void duplicateFullAndStartedRefusalsLeaveNoPartialData() {
        Long duplicateEvent = createEvent(1, LocalDateTime.now().plusDays(1));
        Long fullEvent = createEvent(1, LocalDateTime.now().plusDays(1));
        Long startedEvent = createEvent(2, LocalDateTime.now().minusMinutes(1));
        createConfirmedReservation(firstStudentId, duplicateEvent, "existing-ticket");
        markEventFull(fullEvent);

        assertFailure(ReservationFailure.DUPLICATE, firstStudentId, duplicateEvent, ticketCodeGenerator);
        assertFailure(ReservationFailure.FULL, firstStudentId, fullEvent, ticketCodeGenerator);
        assertFailure(ReservationFailure.STARTED, firstStudentId, startedEvent, ticketCodeGenerator);

        assertEventHasOneReservationAndTicket(duplicateEvent);
        assertEventHasNoReservationsOrTickets(fullEvent, 1);
        assertEventHasNoReservationsOrTickets(startedEvent, 0);
    }

    /** Rolls back an inserted reservation if ticket generation fails. */
    @Test
    void codeGenerationFailureRollsBackReservationAndSeatCount() {
        Long eventId = createEvent(1, LocalDateTime.now().plusDays(1));
        TicketCodeGenerator failingGenerator = mock(TicketCodeGenerator.class);
        when(failingGenerator.generate()).thenThrow(new IllegalStateException("test failure"));

        assertThrows(IllegalStateException.class,
                () -> reserveInTransaction(firstStudentId, eventId, failingGenerator));

        assertEventHasNoReservationsOrTickets(eventId, 0);
    }

    /** Refuses an administrator account without creating reservation data. */
    @Test
    void nonStudentAccountCannotReserve() {
        Long eventId = createEvent(1, LocalDateTime.now().plusDays(1));

        assertFailure(ReservationFailure.NOT_STUDENT, administratorId, eventId, ticketCodeGenerator);

        assertEventHasNoReservationsOrTickets(eventId, 0);
    }

    /** Lists reservation and ticket fields only for the requested student. */
    @Test
    void studentReservationListContainsOnlyThatStudentsTicket() {
        Long firstEventId = createEvent(1, LocalDateTime.now().plusDays(1));
        Long secondEventId = createEvent(1, LocalDateTime.now().plusDays(1));
        var firstReceipt = reserveInTransaction(firstStudentId, firstEventId, ticketCodeGenerator);
        reserveInTransaction(secondStudentId, secondEventId, ticketCodeGenerator);

        var firstStudentRows = findMyReservations(firstStudentId);

        assertEquals(1, firstStudentRows.size());
        assertEquals("Single event", firstStudentRows.getFirst().getEventTitle());
        assertEquals(firstReceipt.getTicketCode(), firstStudentRows.getFirst().getTicketCode());
    }

    /** Cancels an owned reservation once and keeps repeated cancellation idempotent. */
    @Test
    void ownerCancellationReleasesOneSeatAndRepeatedCancellationDoesNotReleaseAgain() {
        Long eventId = createEvent(1, LocalDateTime.now().plusDays(1));
        var receipt = reserveInTransaction(firstStudentId, eventId, ticketCodeGenerator);

        cancelInTransaction(firstStudentId, receipt.getTicketCode());
        cancelInTransaction(firstStudentId, receipt.getTicketCode());

        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            var rows = findMyReservations(firstStudentId);
            assertEquals(ReservationStatus.CANCELLED.name(), rows.getFirst().getStatus());
            assertNull(rows.getFirst().getTicketCode());
            assertEquals(0, entityManager.find(Event.class, eventId).getReservedCount());
            assertEquals(1, countReservations(entityManager, eventId));
            assertEquals(1, countTickets(entityManager, eventId));
        } finally {
            entityManager.close();
        }
    }

    /** Refuses another student's cancellation without releasing the owner's seat. */
    @Test
    void studentCannotCancelAnotherStudentsReservation() {
        Long eventId = createEvent(1, LocalDateTime.now().plusDays(1));
        var receipt = reserveInTransaction(firstStudentId, eventId, ticketCodeGenerator);

        ReservationException exception = assertThrows(ReservationException.class,
                () -> cancelInTransaction(secondStudentId, receipt.getTicketCode()));

        assertEquals(ReservationFailure.NOT_OWNER, exception.getFailure());
        assertEventHasOneReservationAndTicket(eventId);
    }

    /** Refuses a cancellation after an event starts without changing its state. */
    @Test
    void startedEventCancellationLeavesReservationConfirmed() {
        Long eventId = createEvent(1, LocalDateTime.now().minusMinutes(1));
        createConfirmedReservation(firstStudentId, eventId, "started-event-ticket");

        ReservationException exception = assertThrows(ReservationException.class,
                () -> cancelInTransaction(firstStudentId, "started-event-ticket"));

        assertEquals(ReservationFailure.STARTED, exception.getFailure());
        assertEventHasOneReservationAndTicket(eventId);
    }

    /** Reactivates a cancelled reservation and replaces its ticket code.
     * @throws IllegalAccessException if the test cannot mutate checked-in state
     */
    @Test
    void cancelledReservationReusesItsRowAndReplacesTicketCode() {
        Long eventId = createEvent(1, LocalDateTime.now().plusDays(1));
        Long reservationId = createCancelledReservation(firstStudentId, eventId, "old-ticket-code");

        var receipt = reserveInTransaction(firstStudentId, eventId, ticketCodeGenerator);

        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            Reservation reservation = entityManager.find(Reservation.class, reservationId);
            assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
            assertNotEquals("old-ticket-code", receipt.getTicketCode());
            assertEquals(1, countReservations(entityManager, eventId));
            assertEquals(1, countTickets(entityManager, eventId));
            assertEquals(1, entityManager.find(Event.class, eventId).getReservedCount());
        } finally {
            entityManager.close();
        }
    }

    /** Competes for one seat inside an explicit real H2 transaction.
     * @param studentId the account id attempting to reserve
     * @param eventId the event id being reserved
     * @param ready signals when the transaction is ready to race
     * @param start holds both racers until the test releases them
     * @return {@code null} on success or the expected refusal reason
     */
    private ReservationFailure raceForSeat(
            Long studentId, Long eventId, CountDownLatch ready, CountDownLatch start) {
        ready.countDown();
        try {
            start.await();
            reserveInTransaction(studentId, eventId, ticketCodeGenerator);
            return null;
        } catch (ReservationException exception) {
            return exception.getFailure();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("reservation race was interrupted", exception);
        }
    }

    /** Runs one service call in a manually controlled test transaction.
     * @param studentId the account id attempting to reserve
     * @param eventId the event id being reserved
     * @param generator the code generator for the service
     * @return the reservation confirmation
     */
    private org.example.campuseventticketing.dto.ReservationReceipt reserveInTransaction(
            Long studentId, Long eventId, TicketCodeGenerator generator) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            var receipt = new ReservationService(entityManager, generator).reserve(studentId, eventId);
            entityManager.getTransaction().commit();
            return receipt;
        } catch (RuntimeException exception) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw exception;
        } finally {
            entityManager.close();
        }
    }

    /** Cancels one reservation in a manually controlled test transaction.
     * @param actorId the authenticated user id
     * @param ticketCode the current ticket code
     */
    private void cancelInTransaction(Long actorId, String ticketCode) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            new ReservationService(entityManager, ticketCodeGenerator).cancelReservation(actorId, ticketCode);
            entityManager.getTransaction().commit();
        } catch (RuntimeException exception) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw exception;
        } finally {
            entityManager.close();
        }
    }

    /** Reads the authenticated student's reservation rows in a test transaction.
     * @param studentId the student identifier
     * @return the student's reservation rows
     */
    private List<org.example.campuseventticketing.dto.StudentReservation> findMyReservations(Long studentId) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            var reservations = new ReservationService(entityManager, ticketCodeGenerator)
                    .findMyReservations(studentId);
            entityManager.getTransaction().commit();
            return reservations;
        } finally {
            entityManager.close();
        }
    }

    /** Asserts one confirmed reservation, one ticket, and one reserved seat.
     * @param eventId the event whose persisted state is checked
     */
    private void assertEventHasOneReservationAndTicket(Long eventId) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            assertEquals(1, countReservations(entityManager, eventId));
            assertEquals(1, countTickets(entityManager, eventId));
            assertEquals(1, entityManager.find(Event.class, eventId).getReservedCount());
        } finally {
            entityManager.close();
        }
    }

    /** Asserts that a refused event has no reservation or ticket rows.
     * @param eventId the event whose persisted state is checked
     * @param expectedReservedCount the unchanged seat count expected for the event
     */
    private void assertEventHasNoReservationsOrTickets(Long eventId, int expectedReservedCount) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            assertEquals(0, countReservations(entityManager, eventId));
            assertEquals(0, countTickets(entityManager, eventId));
            assertEquals(expectedReservedCount, entityManager.find(Event.class, eventId).getReservedCount());
        } finally {
            entityManager.close();
        }
    }

    /** Counts reservations for an event.
     * @param entityManager the entity manager to query
     * @param eventId the event identifier
     * @return the number of reservation rows
     */
    private long countReservations(EntityManager entityManager, Long eventId) {
        return entityManager.createQuery(
                        "SELECT COUNT(reservation) FROM Reservation reservation "
                                + "WHERE reservation.event.id = :eventId", Long.class)
                .setParameter("eventId", eventId)
                .getSingleResult();
    }

    /** Counts tickets for an event.
     * @param entityManager the entity manager to query
     * @param eventId the event identifier
     * @return the number of ticket rows
     */
    private long countTickets(EntityManager entityManager, Long eventId) {
        return entityManager.createQuery(
                        "SELECT COUNT(ticket) FROM Ticket ticket "
                                + "WHERE ticket.reservation.event.id = :eventId", Long.class)
                .setParameter("eventId", eventId)
                .getSingleResult();
    }

    /** Creates two active students and returns their generated identifiers.
     * @return the two student ids
     */
    private Long[] createTestUsers() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            User first = newStudent("race-student-one", "race-one@test.invalid");
            User second = newStudent("race-student-two", "race-two@test.invalid");
            User administrator = new User(
                    "race-admin", "race-admin@test.invalid", testHash(), UserRole.ADMIN);
            entityManager.persist(first);
            entityManager.persist(second);
            entityManager.persist(administrator);
            entityManager.getTransaction().commit();
            return new Long[] {first.getId(), second.getId(), administrator.getId()};
        } finally {
            entityManager.close();
        }
    }

    /** Creates upcoming events with a shared venue and category.
     * @param count the number of events to create
     * @return the generated event ids
     */
    private List<Long> createEvents(int count) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        List<Long> eventIds = new ArrayList<>();
        try {
            entityManager.getTransaction().begin();
            User organiser = new User("race-organiser", "race-organiser@test.invalid",
                    testHash(), UserRole.ORGANISER);
            Venue venue = new Venue("Race hall", "North campus");
            Category category = new Category("Race tests");
            entityManager.persist(organiser);
            entityManager.persist(venue);
            entityManager.persist(category);
            for (int index = 0; index < count; index++) {
                Event event = new Event("Race event " + index, "One-seat race test.",
                        LocalDateTime.now().plusDays(1), 1, organiser, venue, category);
                entityManager.persist(event);
                eventIds.add(event.getId());
            }
            entityManager.getTransaction().commit();
            return eventIds;
        } finally {
            entityManager.close();
        }
    }

    /** Creates one event for a single reservation test.
     * @param capacity the number of seats
     * @param startsAt the event start time
     * @return the generated event identifier
     */
    private Long createEvent(int capacity, LocalDateTime startsAt) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            String suffix = java.util.UUID.randomUUID().toString().substring(0, 8);
            User organiser = new User("single-org-" + suffix, "single-org-" + suffix + "@test.invalid",
                    testHash(), UserRole.ORGANISER);
            Venue venue = new Venue("Single hall", "North campus");
            Category category = new Category("Single tests " + suffix);
            entityManager.persist(organiser);
            entityManager.persist(venue);
            entityManager.persist(category);
            Event event = new Event("Single event", "Single event description", startsAt,
                    capacity, organiser, venue, category);
            entityManager.persist(event);
            entityManager.getTransaction().commit();
            return event.getId();
        } finally {
            entityManager.close();
        }
    }

    /** Inserts a confirmed reservation and its ticket for a duplicate test.
     * @param studentId the student identifier
     * @param eventId the event identifier
     * @param ticketCode the unique ticket code
     */
    private void createConfirmedReservation(Long studentId, Long eventId, String ticketCode) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            User student = entityManager.find(User.class, studentId);
            Event event = entityManager.find(Event.class, eventId);
            event.reserveSeat();
            Reservation reservation = new Reservation(
                    student, event, LocalDateTime.now(), ReservationStatus.CONFIRMED);
            entityManager.persist(reservation);
            entityManager.persist(new Ticket(reservation, ticketCode));
            entityManager.getTransaction().commit();
        } finally {
            entityManager.close();
        }
    }

    /** Inserts a cancelled reservation and ticket for reactivation.
     * @param studentId the student identifier
     * @param eventId the event identifier
     * @param ticketCode the old ticket code
     * @return the reservation identifier
     */
    private Long createCancelledReservation(Long studentId, Long eventId, String ticketCode) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            User student = entityManager.find(User.class, studentId);
            Event event = entityManager.find(Event.class, eventId);
            Reservation reservation = new Reservation(
                    student, event, LocalDateTime.now().minusHours(1), ReservationStatus.CANCELLED);
            entityManager.persist(reservation);
            entityManager.persist(new Ticket(reservation, ticketCode));
            entityManager.getTransaction().commit();
            return reservation.getId();
        } finally {
            entityManager.close();
        }
    }

    /** Fills an event to test the full-event refusal.
     * @param eventId the event identifier
     */
    private void markEventFull(Long eventId) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            entityManager.find(Event.class, eventId).reserveSeat();
            entityManager.getTransaction().commit();
        } finally {
            entityManager.close();
        }
    }

    /** Asserts a refusal while explicitly rolling back the real transaction.
     * @param failure the expected refusal reason
     * @param studentId the student identifier
     * @param eventId the event identifier
     * @param generator the code generator used by the service
     */
    private void assertFailure(
            ReservationFailure failure, Long studentId, Long eventId, TicketCodeGenerator generator) {
        ReservationException exception = assertThrows(ReservationException.class,
                () -> reserveInTransaction(studentId, eventId, generator));
        assertEquals(failure, exception.getFailure());
    }

    /** Creates a student account for H2 service tests.
     * @param username the account name
     * @param email the unique email
     * @return the student account
     */
    private User newStudent(String username, String email) {
        return new User(username, email, testHash(), UserRole.STUDENT);
    }

    /** Creates a low-cost BCrypt hash for test-only users.
     * @return a test-only password hash
     */
    private String testHash() {
        return BCrypt.hashpw("reservation-test-password", BCrypt.gensalt(4));
    }
}
