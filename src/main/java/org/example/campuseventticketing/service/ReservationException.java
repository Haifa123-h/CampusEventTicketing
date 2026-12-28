// Represents a business refusal that must roll back its transaction.
package org.example.campuseventticketing.service;

import jakarta.ejb.ApplicationException;

/** Signals a reservation refusal and instructs EJB transactions to roll back. */
@ApplicationException(rollback = true)
public class ReservationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final ReservationFailure failure;

    /** Creates a refusal with a stable reason code.
     * @param failure the business failure reason
     * @param message the user-facing explanation
     */
    public ReservationException(ReservationFailure failure, String message) {
        super(message);
        this.failure = failure;
    }

    /** Returns the stable business refusal reason.
     * @return the failure reason
     */
    public ReservationFailure getFailure() {
        return failure;
    }
}
