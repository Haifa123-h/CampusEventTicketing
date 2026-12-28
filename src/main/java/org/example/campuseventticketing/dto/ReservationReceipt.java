// Exposes safe confirmation values after reserving a seat.
package org.example.campuseventticketing.dto;

import java.time.format.DateTimeFormatter;
import org.example.campuseventticketing.model.Event;
import org.example.campuseventticketing.model.Reservation;
import org.example.campuseventticketing.model.Ticket;

/** Contains confirmation fields without exposing reservation entities. */
public class ReservationReceipt {
    private static final DateTimeFormatter DISPLAY_TIME =
            DateTimeFormatter.ofPattern("EEEE, d MMM yyyy 'at' HH:mm");

    private final String eventTitle;
    private final String reservedAt;
    private final String ticketCode;

    /** Copies safe confirmation values from the persisted operation.
     * @param event the reserved event
     * @param reservation the persisted reservation
     * @param ticket the new or reactivated ticket
     */
    public ReservationReceipt(Event event, Reservation reservation, Ticket ticket) {
        this.eventTitle = event.getTitle();
        this.reservedAt = DISPLAY_TIME.format(reservation.getReservedAt());
        this.ticketCode = ticket.getUniqueCode();
    }

    /** Returns the reserved event title.
     * @return the event title
     */
    public String getEventTitle() {
        return eventTitle;
    }

    /** Returns the formatted reservation time.
     * @return the reservation time
     */
    public String getReservedAt() {
        return reservedAt;
    }

    /** Returns the ticket code.
     * @return the unique code
     */
    public String getTicketCode() {
        return ticketCode;
    }
}
