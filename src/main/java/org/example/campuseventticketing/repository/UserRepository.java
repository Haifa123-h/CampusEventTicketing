// Encapsulates persistence operations for user accounts.
package org.example.campuseventticketing.repository;

import org.example.campuseventticketing.model.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;

/** Provides the persistence operations required for user accounts. */
@ApplicationScoped
public class UserRepository {
    @PersistenceContext(unitName = "campusEventPU")
    private EntityManager entityManager;

    /** Creates a repository for container-managed use. */
    public UserRepository() {
        // The container injects the persistence context after construction.
    }

    /** Creates a repository backed by the supplied entity manager for tests.
     * @param entityManager the test persistence context
     */
    UserRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /** Persists a new user in the current container-managed transaction.
     * @param user the account to persist
     */
    public void save(User user) {
        entityManager.persist(user);
    }

    /** Finds a user by username, or returns {@code null} when none exists.
     * @param username the account name to search for
     * @return the matching user, or {@code null} when none exists
     */
    public User findByUsername(String username) {
        TypedQuery<User> query = entityManager.createQuery(
                "SELECT user FROM User user WHERE user.username = :username", User.class);
        query.setParameter("username", username);
        return query.getResultList().stream().findFirst().orElse(null);
    }

    /** Returns the number of user rows in the database.
     * @return the number of users
     */
    public long count() {
        return entityManager.createQuery("SELECT COUNT(user) FROM User user", Long.class)
                .getSingleResult();
    }

    /** Lists accounts without relying on request-supplied user identities.
     * @return users ordered by username
     */
    public List<User> findAll() {
        return entityManager.createQuery("SELECT user FROM User user ORDER BY user.username", User.class).getResultList();
    }

    /** Finds a user by database id.
     * @param id account id
     * @return the account or null
     */
    public User findById(Long id) { return entityManager.find(User.class, id); }
}
