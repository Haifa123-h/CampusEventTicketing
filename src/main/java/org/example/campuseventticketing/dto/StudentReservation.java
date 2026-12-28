// Exposes one reservation and its current ticket to its student owner.
package org.example.campuseventticketing.dto;

import java.time.format.DateTimeFormatter;
import org.example.campuseventticketing.model.Reservation;
import org.example.campuseventticketing.model.ReservationStatus;

/** Contains safe reservation fields for the owning student's page. */
public class StudentReservation {
    private static final DateTimeFormatter DISPLAY_TIME =
            DateTimeFormatter.ofPattern("EEEE, d MMM yyyy 'at' HH:mm");

    private final Long id;
    private final Long eventId;
    private final String eventTitle;
    private final String eventStartsAt;
    private final String status;
    private final String ticketCode;

    /** Copies one reservation's safe fields for the student owner.
     * @param reservation the user's reservation
     */
    public StudentReservation(Reservation reservation) {
        this.id = reservation.getId();
        this.eventId = reservation.getEvent().getId();
        this.eventTitle = reservation.getEvent().getTitle();
        this.eventStartsAt = DISPLAY_TIME.format(reservation.getEvent().getStartsAt());
        this.status = reservation.getStatus().name();
        this.ticketCode = reservation.getStatus() == ReservationStatus.CONFIRMED
                && reservation.getTicket() != null ? reservation.getTicket().getUniqueCode() : null;
    }

    /** Returns the reservation identifier.
     * @return the reservation id
     */
    public Long getId() {
        return id;
    }

    /** Returns the event identifier.
     * @return the event id
     */
    public Long getEventId() {
        return eventId;
    }

    /** Returns the event title.
     * @return the title
     */
    public String getEventTitle() {
        return eventTitle;
    }

    /** Returns the formatted event start time.
     * @return the display start time
     */
    public String getEventStartsAt() {
        return eventStartsAt;
    }

    /** Returns the reservation status.
     * @return the status name
     */
    public String getStatus() {
        return status;
    }

    /** Returns the active ticket code when the reservation is confirmed.
     * @return the current ticket code, or {@code null} for a cancelled reservation
     */
    public String getTicketCode() {
        return ticketCode;
    }
}
