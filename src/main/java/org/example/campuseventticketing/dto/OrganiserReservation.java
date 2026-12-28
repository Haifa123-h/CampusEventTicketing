// Exposes an attendee row without persistence entities.
package org.example.campuseventticketing.dto;

import org.example.campuseventticketing.model.Reservation;

/** Contains attendee and ticket fields for an organiser's event. */
public class OrganiserReservation {
    private final String username;
    private final String ticketCode;
    private final boolean checkedIn;

    /** Copies the attendee fields from a confirmed reservation.
     * @param reservation the reservation to expose
     */
    public OrganiserReservation(Reservation reservation) {
        username = reservation.getUser().getUsername();
        ticketCode = reservation.getTicket().getUniqueCode();
        checkedIn = reservation.getTicket().isCheckedIn();
    }

    /** Returns the attendee username.
     * @return the username
     */
    public String getUsername() { return username; }

    /** Returns the current ticket code.
     * @return the ticket code
     */
    public String getTicketCode() { return ticketCode; }

    /** Returns whether the attendee has checked in.
     * @return true when checked in
     */
    public boolean isCheckedIn() { return checkedIn; }
}
