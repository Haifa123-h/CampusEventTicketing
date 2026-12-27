// Stores the authenticated principal fields in the current HTTP session.
package org.example.campuseventticketing.security;

import java.io.Serializable;
import org.example.campuseventticketing.dto.UserIdentity;
import org.example.campuseventticketing.model.UserRole;
import jakarta.enterprise.context.SessionScoped;

/** Holds only a user's identifier, username, and role for the current session. */
@SessionScoped
public class CurrentUser implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private UserRole role;

    /** Creates an empty session principal. */
    public CurrentUser() {
        // CDI requires a no-argument constructor for this session-scoped bean.
    }

    /** Copies a verified identity into the current session principal.
     * @param identity the identity returned by UserService
     */
    public void setIdentity(UserIdentity identity) {
        this.id = identity.getId();
        this.username = identity.getUsername();
        this.role = identity.getRole();
    }

    /** Clears the identity fields before logout invalidates the session.
     */
    public void clear() {
        id = null;
        username = null;
        role = null;
    }

    /** Returns whether this session contains a complete authenticated identity.
     * @return {@code true} when all principal fields are present
     */
    public boolean isAuthenticated() {
        return id != null && username != null && role != null;
    }

    /** Returns the user identifier.
     * @return the user identifier, or {@code null} when unauthenticated
     */
    public Long getId() {
        return id;
    }

    /** Returns the username.
     * @return the username, or {@code null} when unauthenticated
     */
    public String getUsername() {
        return username;
    }

    /** Returns the user's role.
     * @return the role, or {@code null} when unauthenticated
     */
    public UserRole getRole() {
        return role;
    }
}
