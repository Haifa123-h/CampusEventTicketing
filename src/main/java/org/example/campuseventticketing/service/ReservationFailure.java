// Identifies user-facing reservation refusal reasons.
package org.example.campuseventticketing.service;

/** Lists expected reservation outcomes that do not create a seat. */
public enum ReservationFailure {
    /** No unreserved seat remains. */
    FULL,

    /** This student already has a confirmed reservation. */
    DUPLICATE,

    /** The event start time has passed. */
    STARTED,

    /** The requested event does not exist. */
    EVENT_NOT_FOUND,

    /** The authenticated account is not a student. */
    NOT_STUDENT,

    /** The ticket code does not identify a current ticket. */
    TICKET_NOT_FOUND,

    /** The current account does not own this reservation. */
    NOT_OWNER
}
