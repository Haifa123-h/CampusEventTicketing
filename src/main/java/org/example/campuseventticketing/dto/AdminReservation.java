// Exposes attendance fields to administrator pages.
package org.example.campuseventticketing.dto;

import org.example.campuseventticketing.model.Reservation;

/** Contains event, student, and ticket values for administrator attendance. */
public class AdminReservation {
    private final Long eventId;
    private final String eventTitle;
    private final String username;
    private final String ticketCode;
    private final boolean checkedIn;

    /** Copies a confirmed reservation into an administrator-safe row.
     * @param reservation the confirmed reservation
     */
    public AdminReservation(Reservation reservation) {
        eventId = reservation.getEvent().getId(); eventTitle = reservation.getEvent().getTitle();
        username = reservation.getUser().getUsername(); ticketCode = reservation.getTicket().getUniqueCode();
        checkedIn = reservation.getTicket().isCheckedIn();
    }

    /** Returns event id.
     * @return event id
     */
    public Long getEventId() { return eventId; }
    /** Returns event title.
     * @return event title
     */
    public String getEventTitle() { return eventTitle; }
    /** Returns student username.
     * @return username
     */
    public String getUsername() { return username; }
    /** Returns ticket code.
     * @return current code
     */
    public String getTicketCode() { return ticketCode; }
    /** Returns check-in state.
     * @return true if checked in
     */
    public boolean isCheckedIn() { return checkedIn; }
}
