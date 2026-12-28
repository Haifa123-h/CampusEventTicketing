// Verifies user creation rules and password hashing without a database.
package org.example.campuseventticketing.service;

import java.lang.reflect.Field;
import org.example.campuseventticketing.model.User;
import org.example.campuseventticketing.model.UserRole;
import org.example.campuseventticketing.dto.UserIdentity;
import org.example.campuseventticketing.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests business rules implemented by {@link UserService}. */
class UserServiceTest {
    private UserRepository userRepository;
    private UserService userService;

    /** Creates a service backed by a Mockito repository. */
    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userService = new UserService(userRepository);
    }

    /** Saves a BCrypt hash instead of the supplied plaintext password.
     * @throws ReflectiveOperationException if the test cannot inspect the hash
     */
    @Test
    void createUserHashesPasswordBeforeSaving() throws ReflectiveOperationException {
        when(userRepository.findByUsername("sample-student")).thenReturn(null);

        userService.createUser(
                "sample-student", "student@example.invalid", "temporary-passphrase", UserRole.STUDENT);

        org.mockito.ArgumentCaptor<User> userCaptor = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        String passwordHash = readPasswordHash(userCaptor.getValue());
        assertTrue(passwordHash.startsWith("$2a$12$"));
        assertTrue(BCrypt.checkpw("temporary-passphrase", passwordHash));
    }

    /** Refuses to persist a second user with the same username. */
    @Test
    void createUserRejectsDuplicateUsername() {
        when(userRepository.findByUsername("sample-student"))
                .thenReturn(new User("sample-student", "existing@example.invalid", "hash", UserRole.STUDENT));

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(
                        "sample-student", "other@example.invalid", "temporary-passphrase", UserRole.STUDENT));
        verify(userRepository, never()).save(any(User.class));
    }

    /** Returns the count supplied by the repository. */
    @Test
    void countUsersDelegatesToRepository() {
        when(userRepository.count()).thenReturn(3L);

        assertEquals(3L, userService.countUsers());
    }

    /** Returns a safe identity when an active user's BCrypt password matches. */
    @Test
    void authenticateReturnsIdentityForValidCredentials() {
        String passwordHash = BCrypt.hashpw("correct-password", BCrypt.gensalt(4));
        User user = new User("sample-student", "student@example.invalid", passwordHash, UserRole.STUDENT);
        when(userRepository.findByUsername("sample-student")).thenReturn(user);

        var result = userService.authenticate("sample-student", "correct-password");

        assertTrue(result.isPresent());
        UserIdentity identity = result.orElseThrow();
        assertEquals("sample-student", identity.getUsername());
        assertEquals(UserRole.STUDENT, identity.getRole());
    }

    /** Rejects a wrong password without revealing whether the username exists. */
    @Test
    void authenticateRejectsWrongPassword() {
        String passwordHash = BCrypt.hashpw("correct-password", BCrypt.gensalt(4));
        when(userRepository.findByUsername("sample-student"))
                .thenReturn(new User("sample-student", "student@example.invalid", passwordHash, UserRole.STUDENT));

        assertTrue(userService.authenticate("sample-student", "wrong-password").isEmpty());
    }

    /** Rejects inactive accounts even when the submitted password matches. */
    @Test
    void authenticateRejectsInactiveAccount() {
        String passwordHash = BCrypt.hashpw("correct-password", BCrypt.gensalt(4));
        when(userRepository.findByUsername("sample-student"))
                .thenReturn(new User(
                        "sample-student", "student@example.invalid", passwordHash, UserRole.STUDENT, false));

        assertFalse(userService.authenticate("sample-student", "correct-password").isPresent());
    }

    /** Rejects missing credentials without querying the repository. */
    @Test
    void authenticateRejectsMissingCredentials() {
        assertTrue(userService.authenticate(" ", "password").isEmpty());
        assertTrue(userService.authenticate("sample-student", null).isEmpty());
        verify(userRepository, never()).findByUsername(any());
    }

    /** Reads the stored hash to verify the creation operation persisted BCrypt output.
     * @param user the user whose hash is inspected
     * @return the stored BCrypt hash
     * @throws ReflectiveOperationException if the test cannot inspect the field
     */
    private String readPasswordHash(User user) throws ReflectiveOperationException {
        Field field = User.class.getDeclaredField("passwordHash");
        field.setAccessible(true);
        return (String) field.get(user);
    }
}
