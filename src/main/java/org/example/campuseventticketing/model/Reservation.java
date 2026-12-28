// Defines a user's reservation for one event.
package org.example.campuseventticketing.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

/** Represents one student's reservation for one event. */
@Entity
@Table(name = "reservations", uniqueConstraints =
        @UniqueConstraint(name = "uk_reservations_user_event", columnNames = {"user_id", "event_id"}))
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(name = "reserved_at", nullable = false)
    private LocalDateTime reservedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private ReservationStatus status;

    @OneToOne(mappedBy = "reservation", fetch = FetchType.LAZY)
    private Ticket ticket;

    /** Creates an entity instance for JPA hydration. */
    protected Reservation() {
        // JPA requires a no-argument constructor.
    }

    /** Creates a reservation with the supplied user, event, time, and status.
     * @param user the reserving student
     * @param event the event being reserved
     * @param reservedAt the time the reservation was made
     * @param status the reservation lifecycle status
     */
    public Reservation(User user, Event event, LocalDateTime reservedAt, ReservationStatus status) {
        this.user = user;
        this.event = event;
        this.reservedAt = reservedAt;
        this.status = status;
    }

    /** Returns the reservation identifier.
     * @return the generated identifier
     */
    public Long getId() {
        return id;
    }

    /** Returns the reserving user.
     * @return the user
     */
    public User getUser() {
        return user;
    }

    /** Returns the reserved event.
     * @return the event
     */
    public Event getEvent() {
        return event;
    }

    /** Returns when the reservation was made.
     * @return the reservation time
     */
    public LocalDateTime getReservedAt() {
        return reservedAt;
    }

    /** Returns the reservation status.
     * @return the status
     */
    public ReservationStatus getStatus() {
        return status;
    }

    /** Returns the reservation's ticket when present.
     * @return the ticket, or {@code null} before one is issued
     */
    public Ticket getTicket() {
        return ticket;
    }

    /** Reactivates a previously cancelled reservation.
     * @throws IllegalStateException when this reservation is not cancelled
     */
    public void reactivate() {
        if (status != ReservationStatus.CANCELLED) {
            throw new IllegalStateException("only cancelled reservations can be reactivated");
        }
        status = ReservationStatus.CONFIRMED;
    }

    /** Marks a confirmed reservation cancelled.
     * @throws IllegalStateException when this reservation is not confirmed
     */
    public void cancel() {
        if (status != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("only confirmed reservations can be cancelled");
        }
        status = ReservationStatus.CANCELLED;
    }
}
