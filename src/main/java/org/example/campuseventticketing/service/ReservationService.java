// Locks event rows and persists reservations and tickets atomically.
package org.example.campuseventticketing.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import org.example.campuseventticketing.dto.ReservationReceipt;
import org.example.campuseventticketing.model.Event;
import org.example.campuseventticketing.model.Reservation;
import org.example.campuseventticketing.model.ReservationStatus;
import org.example.campuseventticketing.model.Ticket;
import org.example.campuseventticketing.model.User;
import org.example.campuseventticketing.model.UserRole;

/** Performs one-seat reservation operations under a pessimistic event lock. */
@Stateless
public class ReservationService {
    @PersistenceContext(unitName = "campusEventPU")
    private EntityManager entityManager;

    @EJB
    private TicketCodeGenerator ticketCodeGenerator;

    /** Creates the service for container-managed use. */
    public ReservationService() {
        // The container injects the persistence context and code generator.
    }

    /** Creates a service backed by real test collaborators.
     * @param entityManager the transaction-scoped persistence context
     * @param ticketCodeGenerator the generator used to issue ticket codes
     */
    ReservationService(EntityManager entityManager, TicketCodeGenerator ticketCodeGenerator) {
        this.entityManager = entityManager;
        this.ticketCodeGenerator = ticketCodeGenerator;
    }

    /** Reserves one seat while holding a write lock on the event row.
     * @param userId the authenticated student id
     * @param eventId the event to reserve
     * @return the confirmation receipt
     * @throws ReservationException when the event, account, or capacity check refuses the request
     */
    public ReservationReceipt reserve(Long userId, Long eventId) {
        Event event = entityManager.find(Event.class, eventId, LockModeType.PESSIMISTIC_WRITE);
        if (event == null) {
            throw refusal(ReservationFailure.EVENT_NOT_FOUND, "That event could not be found.");
        }
        User user = entityManager.find(User.class, userId);
        if (user == null || user.getRole() != UserRole.STUDENT || !user.isActive()) {
            throw refusal(ReservationFailure.NOT_STUDENT, "Only an active student can reserve a seat.");
        }

        Reservation existingReservation = findReservation(userId, eventId);
        if (existingReservation != null && existingReservation.getStatus() == ReservationStatus.CONFIRMED) {
            throw refusal(ReservationFailure.DUPLICATE, "You already have a confirmed reservation for this event.");
        }
        if (!event.getStartsAt().isAfter(LocalDateTime.now())) {
            throw refusal(ReservationFailure.STARTED, "Reservations are closed because this event has started.");
        }
        if (event.getSeatsLeft() < 1) {
            throw refusal(ReservationFailure.FULL, "This event is full.");
        }

        Reservation reservation;
        Ticket ticket;
        if (existingReservation == null) {
            reservation = new Reservation(user, event, LocalDateTime.now(), ReservationStatus.CONFIRMED);
            entityManager.persist(reservation);
            ticket = new Ticket(reservation, ticketCodeGenerator.generate());
            entityManager.persist(ticket);
        } else {
            reservation = existingReservation;
            reservation.reactivate();
            ticket = reservation.getTicket();
            if (ticket == null) {
                throw new IllegalStateException("cancelled reservation is missing its ticket");
            }
            ticket.replaceCode(ticketCodeGenerator.generate());
        }
        event.reserveSeat();
        entityManager.flush();
        return new ReservationReceipt(event, reservation, ticket);
    }

    /** Finds the one existing reservation for a user and event, if present.
     * @param userId the student identifier
     * @param eventId the event identifier
     * @return the unique reservation or {@code null}
     */
    private Reservation findReservation(Long userId, Long eventId) {
        TypedQuery<Reservation> query = entityManager.createQuery(
                "SELECT reservation FROM Reservation reservation "
                        + "WHERE reservation.user.id = :userId AND reservation.event.id = :eventId",
                Reservation.class);
        query.setParameter("userId", userId);
        query.setParameter("eventId", eventId);
        return query.getResultList().stream().findFirst().orElse(null);
    }

    /** Creates a business refusal that triggers EJB rollback.
     * @param failure the stable refusal reason
     * @param message the explanation shown to the student
     * @return the exception to throw
     */
    private ReservationException refusal(ReservationFailure failure, String message) {
        return new ReservationException(failure, message);
    }
}
