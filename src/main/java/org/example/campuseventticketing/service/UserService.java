// Applies user creation rules and delegates persistence to UserRepository.
package org.example.campuseventticketing.service;

import org.example.campuseventticketing.model.User;
import org.example.campuseventticketing.model.UserRole;
import org.example.campuseventticketing.dto.UserIdentity;
import org.example.campuseventticketing.dto.UserAccount;
import org.example.campuseventticketing.repository.UserRepository;
import java.util.Optional;
import jakarta.inject.Inject;
import jakarta.ejb.Stateless;
import org.mindrot.jbcrypt.BCrypt;

/** Applies user account rules within container-managed transactions. */
@Stateless
public class UserService {
    @Inject
    private UserRepository userRepository;

    /** Creates a service for container-managed use. */
    public UserService() {
        // The container injects the repository after construction.
    }

    /** Creates a service backed by the supplied repository for unit tests.
     * @param userRepository the repository used by the service
     */
    UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Returns whether a user with the username already exists.
     * @param username the account name to check
     * @return {@code true} when that username exists
     */
    public boolean userExists(String username) {
        return userRepository.findByUsername(username) != null;
    }

    /** Hashes a plaintext password and saves a new active user.
     * @param username the unique account name
     * @param email the unique email address
     * @param plaintextPassword the transient password to hash
     * @param role the account role
     */
    public void createUser(
            String username, String email, String plaintextPassword, UserRole role) {
        requireText(username, "username");
        requireText(email, "email");
        requireText(plaintextPassword, "password");
        if (role == null) {
            throw new IllegalArgumentException("role must be provided");
        }
        if (userRepository.findByUsername(username) != null) {
            throw new IllegalArgumentException("username already exists");
        }

        String passwordHash = BCrypt.hashpw(plaintextPassword, BCrypt.gensalt(12));
        userRepository.save(new User(username, email, passwordHash, role));
    }

    /** Verifies credentials and returns only non-secret identity fields.
     * @param username the account name
     * @param plaintextPassword the submitted password
     * @return the safe identity for an active account with a matching password
     */
    public Optional<UserIdentity> authenticate(String username, String plaintextPassword) {
        if (username == null || username.isBlank() || plaintextPassword == null) {
            return Optional.empty();
        }
        User user = userRepository.findByUsername(username);
        if (user == null || !user.isActive() || user.getPasswordHash() == null) {
            return Optional.empty();
        }
        try {
            if (!BCrypt.checkpw(plaintextPassword, user.getPasswordHash())) {
                return Optional.empty();
            }
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
        return Optional.of(new UserIdentity(user.getId(), user.getUsername(), user.getRole()));
    }

    /** Returns the number of users reported by the repository.
     * @return the database user count
     */
    public long countUsers() {
        return userRepository.count();
    }

    /** Lists account rows only for an active administrator.
     * @param actorId authenticated administrator id
     * @return safe user account DTOs
     */
    public java.util.List<UserAccount> listUsers(Long actorId) {
        requireAdmin(actorId);
        return userRepository.findAll().stream().map(UserAccount::new).toList();
    }

    /** Creates a user only after verifying an active administrator.
     * @param actorId authenticated administrator id
     * @param username new username
     * @param email new email
     * @param password new plaintext password, hashed before persistence
     * @param role new role
     */
    public void createUserForAdmin(Long actorId, String username, String email, String password, UserRole role) {
        requireAdmin(actorId);
        createUser(username, email, password, role);
    }

    /** Changes a user's role for an active administrator.
     * @param actorId authenticated administrator id
     * @param targetId account being changed
     * @param role replacement role
     */
    public void changeRole(Long actorId, Long targetId, UserRole role) {
        requireAdmin(actorId);
        User target = userRepository.findById(targetId);
        if (target == null) throw new IllegalArgumentException("user not found");
        if (actorId.equals(targetId) && role != UserRole.ADMIN) throw new IllegalArgumentException("cannot remove your own admin role");
        target.changeRole(role);
    }

    /** Disables a user for an active administrator.
     * @param actorId authenticated administrator id
     * @param targetId account being disabled
     */
    public void disableUser(Long actorId, Long targetId) {
        requireAdmin(actorId);
        if (actorId.equals(targetId)) throw new IllegalArgumentException("cannot disable your own account");
        User target = userRepository.findById(targetId);
        if (target == null) throw new IllegalArgumentException("user not found");
        target.disable();
    }

    /** Verifies the current administrator account.
     * @param actorId authenticated user id
     */
    private void requireAdmin(Long actorId) {
        User actor = userRepository.findById(actorId);
        if (actor == null || !actor.isActive() || actor.getRole() != UserRole.ADMIN) {
            throw new SecurityException("an active administrator is required");
        }
    }

    /** Rejects an absent or blank required value.
     * @param value the value to validate
     * @param fieldName the field name used in the exception message
     */
    private void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }
}
