// Exercises UserRepository against the isolated H2 test persistence unit.
package org.example.campuseventticketing.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.campuseventticketing.model.User;
import org.example.campuseventticketing.model.UserRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Verifies repository persistence, username lookup, and counting with H2. */
class UserRepositoryTest {
    private EntityManagerFactory entityManagerFactory;
    private EntityManager entityManager;
    private UserRepository userRepository;

    /** Opens the RESOURCE_LOCAL H2 persistence unit for this test. */
    @BeforeEach
    void setUp() {
        entityManagerFactory = Persistence.createEntityManagerFactory("campusEventTestPU");
        entityManager = entityManagerFactory.createEntityManager();
        userRepository = new UserRepository(entityManager);
        entityManager.getTransaction().begin();
        entityManager.createQuery("DELETE FROM User").executeUpdate();
        entityManager.getTransaction().commit();
    }

    /** Closes the test entity manager and its factory. */
    @AfterEach
    void tearDown() {
        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }

    /** Persists users and confirms lookup and count results. */
    @Test
    void saveFindByUsernameAndCountUseH2() {
        entityManager.getTransaction().begin();
        userRepository.save(newUser("student-one", "one@example.invalid", UserRole.STUDENT));
        userRepository.save(newUser("organiser-one", "organiser@example.invalid", UserRole.ORGANISER));
        entityManager.getTransaction().commit();

        User foundUser = userRepository.findByUsername("student-one");

        assertNotNull(foundUser);
        assertEquals("one@example.invalid", foundUser.getEmail());
        assertEquals(UserRole.STUDENT, foundUser.getRole());
        assertEquals(2L, userRepository.count());
    }

    /** Creates a test user with a BCrypt hash rather than plaintext password data.
     * @param username the account name
     * @param email the email address
     * @param role the account role
     * @return a user containing a test-only BCrypt hash
     */
    private User newUser(String username, String email, UserRole role) {
        String passwordHash = BCrypt.hashpw("test-only-passphrase", BCrypt.gensalt(4));
        return new User(username, email, passwordHash, role);
    }
}
