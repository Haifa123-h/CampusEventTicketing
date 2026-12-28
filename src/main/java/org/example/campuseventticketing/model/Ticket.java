// Defines the unique ticket issued for a reservation.
package org.example.campuseventticketing.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** Represents the single ticket associated with a reservation. */
@Entity
@Table(name = "tickets", uniqueConstraints = {
    @UniqueConstraint(name = "uk_tickets_reservation", columnNames = "reservation_id"),
    @UniqueConstraint(name = "uk_tickets_code", columnNames = "unique_code")
})
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    private Reservation reservation;

    @Column(name = "unique_code", nullable = false, length = 36, unique = true)
    private String uniqueCode;

    @Column(name = "checked_in", nullable = false)
    private boolean checkedIn;

    /** Creates an entity instance for JPA hydration. */
    protected Ticket() {
        // JPA requires a no-argument constructor.
    }

    /** Creates a ticket for a reservation.
     * @param reservation the reservation receiving the ticket
     * @param uniqueCode the unique ticket code
     */
    public Ticket(Reservation reservation, String uniqueCode) {
        this.reservation = reservation;
        this.uniqueCode = uniqueCode;
        this.checkedIn = false;
    }

    /** Returns the ticket identifier.
     * @return the generated identifier
     */
    public Long getId() {
        return id;
    }

    /** Returns the associated reservation.
     * @return the reservation
     */
    public Reservation getReservation() {
        return reservation;
    }

    /** Returns the unique ticket code.
     * @return the code
     */
    public String getUniqueCode() {
        return uniqueCode;
    }

    /** Returns whether the ticket has been checked in.
     * @return {@code true} when checked in
     */
    public boolean isCheckedIn() {
        return checkedIn;
    }

    /** Replaces the code and clears check-in state for reactivation.
     * @param newCode the replacement unique ticket code
     */
    public void replaceCode(String newCode) {
        uniqueCode = newCode;
        checkedIn = false;
    }
}
