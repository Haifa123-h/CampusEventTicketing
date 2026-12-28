// Generates unique codes for new and reactivated tickets.
package org.example.campuseventticketing.service;

import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Singleton;
import java.util.UUID;

/** Supplies a fresh UUID ticket code for each reservation operation. */
@Singleton
@Lock(LockType.READ)
public class TicketCodeGenerator {
    /** Creates the singleton generator. */
    public TicketCodeGenerator() {
        // The container manages this stateless UUID generator.
    }

    /** Generates a fresh random UUID string.
     * @return a new ticket code
     */
    public String generate() {
        return UUID.randomUUID().toString();
    }
}
