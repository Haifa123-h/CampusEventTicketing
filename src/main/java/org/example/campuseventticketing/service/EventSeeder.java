// Seeds sample event data only for the H2 development profile.
package org.example.campuseventticketing.service;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.DependsOn;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.List;
import org.example.campuseventticketing.model.Category;
import org.example.campuseventticketing.model.Event;
import org.example.campuseventticketing.model.User;
import org.example.campuseventticketing.model.Venue;

/** Creates repeatable sample venues, categories, and upcoming events for H2. */
@Singleton
@Startup
@DependsOn("UserSeeder")
public class EventSeeder {
    @PersistenceContext(unitName = "campusEventPU")
    private EntityManager entityManager;

    /** Creates the seeder for container-managed startup use. */
    public EventSeeder() {
        // The container injects the persistence context after construction.
    }

    /** Inserts sample data after users and the H2 schema are available. */
    @PostConstruct
    public void seedOnStartup() {
        if (!DevelopmentSeedConfiguration.load().isH2DevelopmentSeedingEnabled()) {
            return;
        }
        User organiser = entityManager.createQuery(
                "SELECT user FROM User user WHERE user.username = :username", User.class)
                .setParameter("username", "dev-organiser")
                .getSingleResult();
        Venue auditorium = new Venue("Campus Auditorium", "North Campus");
        Venue garden = new Venue("Student Garden", "Central Campus");
        Category talks = new Category("Talks");
        Category community = new Category("Community");
        entityManager.persist(auditorium);
        entityManager.persist(garden);
        entityManager.persist(talks);
        entityManager.persist(community);
        LocalDateTime now = LocalDateTime.now();
        List<Event> events = List.of(
                new Event("Future of Learning", "A campus conversation about learning.",
                        now.plusDays(5), 80, organiser, auditorium, talks),
                new Event("Garden Volunteer Day", "Join a community planting session.",
                        now.plusDays(9), 1, organiser, garden, community),
                new Event("Student Ideas Forum", "Share ideas for student life.",
                        now.plusDays(14), 45, organiser, auditorium, community));
        events.forEach(entityManager::persist);
    }
}
