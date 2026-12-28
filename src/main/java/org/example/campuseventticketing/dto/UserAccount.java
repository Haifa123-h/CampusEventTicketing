// Exposes non-secret account fields to administration pages.
package org.example.campuseventticketing.dto;

import org.example.campuseventticketing.model.User;

/** Contains safe account information for administrator user management. */
public class UserAccount {
    private final Long id;
    private final String username;
    private final String email;
    private final String role;
    private final boolean active;

    /** Copies public account fields from a user entity.
     * @param user the account to expose
     */
    public UserAccount(User user) {
        id = user.getId(); username = user.getUsername(); email = user.getEmail();
        role = user.getRole().name(); active = user.isActive();
    }

    /** Returns the account id.
     * @return account id
     */
    public Long getId() { return id; }
    /** Returns the username.
     * @return username
     */
    public String getUsername() { return username; }
    /** Returns the email.
     * @return email
     */
    public String getEmail() { return email; }
    /** Returns the role.
     * @return role name
     */
    public String getRole() { return role; }
    /** Returns whether the user is active.
     * @return active state
     */
    public boolean isActive() { return active; }
}
