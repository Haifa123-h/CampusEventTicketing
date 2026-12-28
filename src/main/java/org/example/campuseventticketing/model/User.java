// Defines the persisted user account and its database constraints.
package org.example.campuseventticketing.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;

/** Represents a campus user stored in the {@code users} table. */
@Entity
@Table(
        name = "users",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_users_username", columnNames = "username"),
            @UniqueConstraint(name = "uk_users_email", columnNames = "email")
        })
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, length = 64)
    private String username;

    @Column(name = "email", nullable = false, length = 254)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 60)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 16)
    private UserRole role;

    @Column(name = "active", nullable = false)
    private boolean active;

    @OneToMany(mappedBy = "organiser")
    private List<Event> organisedEvents = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    private List<Reservation> reservations = new ArrayList<>();

    /** Creates an entity instance for JPA hydration. */
    protected User() {
        // JPA requires a no-argument constructor.
    }

    /** Creates an active user with an already-hashed password.
     * @param username the unique account name
     * @param email the unique email address
     * @param passwordHash the BCrypt hash to persist
     * @param role the account role
     */
    public User(String username, String email, String passwordHash, UserRole role) {
        this(username, email, passwordHash, role, true);
    }

    /** Creates a user with an explicit active status.
     * @param username the unique account name
     * @param email the unique email address
     * @param passwordHash the BCrypt hash to persist
     * @param role the account role
     * @param active whether the account may authenticate
     */
    public User(String username, String email, String passwordHash, UserRole role, boolean active) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
    }

    /** Returns the generated database identifier.
     * @return the database identifier
     */
    public Long getId() {
        return id;
    }

    /** Returns the unique username.
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /** Returns the unique email address.
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /** Returns the BCrypt hash for internal credential verification.
     * @return the BCrypt password hash
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** Returns the account role.
     * @return the account role
     */
    public UserRole getRole() {
        return role;
    }

    /** Returns whether the account is active.
     * @return {@code true} when the account is active
     */
    public boolean isActive() {
        return active;
    }

    /** Changes this account's role.
     * @param newRole the role to assign
     */
    public void changeRole(UserRole newRole) {
        if (newRole == null) throw new IllegalArgumentException("role is required");
        role = newRole;
    }

    /** Disables this account from future logins.
     */
    public void disable() { active = false; }

    /** Returns the events organised by this user.
     * @return the organised events
     */
    public List<Event> getOrganisedEvents() {
        return List.copyOf(organisedEvents);
    }

    /** Returns the reservations made by this user.
     * @return the user's reservations
     */
    public List<Reservation> getReservations() {
        return List.copyOf(reservations);
    }
}
