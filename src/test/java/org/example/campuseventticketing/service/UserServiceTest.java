// Verifies user creation rules and password hashing without a database.
package org.example.campuseventticketing.service;

import java.lang.reflect.Field;
import org.example.campuseventticketing.model.User;
import org.example.campuseventticketing.model.UserRole;
import org.example.campuseventticketing.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import static org.junit.jupiter.api.Assertions.assertEquals;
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

    /** Reads the private hash field without adding a public hash accessor.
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
