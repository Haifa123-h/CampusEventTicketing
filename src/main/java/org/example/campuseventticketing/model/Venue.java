// Defines a venue and its hosted event relationship.
package org.example.campuseventticketing.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/** Represents a physical venue where campus events take place. */
@Entity
@Table(name = "venues")
public class Venue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "location", nullable = false, length = 240)
    private String location;

    @OneToMany(mappedBy = "venue")
    private List<Event> events = new ArrayList<>();

    /** Creates an entity instance for JPA hydration. */
    protected Venue() {
        // JPA requires a no-argument constructor.
    }

    /** Creates a venue with a display name and campus location.
     * @param name the venue name
     * @param location the venue location
     */
    public Venue(String name, String location) {
        this.name = name;
        this.location = location;
    }

    /** Returns the venue identifier.
     * @return the generated identifier
     */
    public Long getId() {
        return id;
    }

    /** Returns the venue name.
     * @return the venue name
     */
    public String getName() {
        return name;
    }

    /** Returns the venue location.
     * @return the venue location
     */
    public String getLocation() {
        return location;
    }

    /** Returns the events hosted at this venue.
     * @return the venue events
     */
    public List<Event> getEvents() {
        return List.copyOf(events);
    }
}
