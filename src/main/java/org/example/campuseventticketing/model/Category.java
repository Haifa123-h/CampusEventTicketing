// Defines an event category and its event relationship.
package org.example.campuseventticketing.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;

/** Represents a unique category used to classify campus events. */
@Entity
@Table(name = "categories", uniqueConstraints =
        @UniqueConstraint(name = "uk_categories_name", columnNames = "name"))
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 80)
    private String name;

    @OneToMany(mappedBy = "category")
    private List<Event> events = new ArrayList<>();

    /** Creates an entity instance for JPA hydration. */
    protected Category() {
        // JPA requires a no-argument constructor.
    }

    /** Creates a named event category.
     * @param name the unique category name
     */
    public Category(String name) {
        this.name = name;
    }

    /** Returns the category identifier.
     * @return the generated identifier
     */
    public Long getId() {
        return id;
    }

    /** Returns the category name.
     * @return the category name
     */
    public String getName() {
        return name;
    }

    /** Returns the events classified by this category.
     * @return the category events
     */
    public List<Event> getEvents() {
        return List.copyOf(events);
    }
}
