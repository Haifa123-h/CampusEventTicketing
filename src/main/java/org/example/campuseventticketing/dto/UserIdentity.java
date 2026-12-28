// Carries only non-secret identity fields between authentication and the session.
package org.example.campuseventticketing.dto;

import org.example.campuseventticketing.model.UserRole;

/** Represents an authenticated user without exposing credential fields. */
public final class UserIdentity {
    private final Long id;
    private final String username;
    private final UserRole role;

    /** Creates an identity from a verified account.
     * @param id the database user identifier
     * @param username the account username
     * @param role the account role
     */
    public UserIdentity(Long id, String username, UserRole role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    /** Returns the database user identifier.
     * @return the user identifier
     */
    public Long getId() {
        return id;
    }

    /** Returns the account username.
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /** Returns the account role.
     * @return the role
     */
    public UserRole getRole() {
        return role;
    }
}
