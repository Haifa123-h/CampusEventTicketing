// Defines the lifecycle states documented for reservations.
package org.example.campuseventticketing.model;

/** Identifies whether a reservation currently occupies an event seat. */
public enum ReservationStatus {
    /** The reservation currently holds a seat. */
    CONFIRMED,

    /** The reservation has been cancelled and does not hold a seat. */
    CANCELLED
}
