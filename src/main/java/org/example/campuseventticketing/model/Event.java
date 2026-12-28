// Defines event details, capacity, and relationships to users and reservations.
package org.example.campuseventticketing.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Represents a scheduled event with a finite seat capacity. */
@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 160)
    private String title;

    @Column(name = "description", nullable = false, length = 4000)
    private String description;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @Column(name = "reserved_count", nullable = false)
    private int reservedCount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organiser_id", nullable = false)
    private User organiser;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "venue_id", nullable = false)
    private Venue venue;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @OneToMany(mappedBy = "event")
    private List<Reservation> reservations = new ArrayList<>();

    /** Creates an entity instance for JPA hydration. */
    protected Event() {
        // JPA requires a no-argument constructor.
    }

    /** Creates an event with its organiser, venue, category, and capacity.
     * @param title the event title
     * @param description the event description
     * @param startsAt the scheduled start time
     * @param capacity the maximum number of reservations
     * @param organiser the user who organises this event
     * @param venue the event venue
     * @param category the event category
     */
    public Event(String title, String description, LocalDateTime startsAt, int capacity,
            User organiser, Venue venue, Category category) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.title = title;
        this.description = description;
        this.startsAt = startsAt;
        this.capacity = capacity;
        this.organiser = organiser;
        this.venue = venue;
        this.category = category;
    }

    /** Returns the event identifier.
     * @return the generated identifier
     */
    public Long getId() {
        return id;
    }

    /** Returns the event title.
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /** Returns the event description.
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /** Returns the scheduled start time.
     * @return the start time
     */
    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    /** Returns the event capacity.
     * @return the number of available seats before reservations
     */
    public int getCapacity() {
        return capacity;
    }

    /** Returns the current reserved seat count.
     * @return the reserved seat count
     */
    public int getReservedCount() {
        return reservedCount;
    }

    /** Returns the number of seats not currently reserved.
     * @return capacity minus reserved count
     */
    public int getSeatsLeft() {
        return capacity - reservedCount;
    }

    /** Increases the reserved-seat count by one.
     * @throws IllegalStateException when no seat is available
     */
    public void reserveSeat() {
        if (reservedCount >= capacity) {
            throw new IllegalStateException("event has no seats left");
        }
        reservedCount++;
    }

    /** Decreases the reserved-seat count by one.
     * @throws IllegalStateException when no seat is currently reserved
     */
    public void releaseSeat() {
        if (reservedCount < 1) {
            throw new IllegalStateException("event has no reserved seats");
        }
        reservedCount--;
    }

    /** Updates organiser-managed event details while preserving reservation counts.
     * @param title the new title
     * @param description the new description
     * @param startsAt the new start time
     * @param capacity the new capacity
     * @param venue the selected venue
     * @param category the selected category
     */
    public void updateDetails(String title, String description, LocalDateTime startsAt,
            int capacity, Venue venue, Category category) {
        if (title == null || title.isBlank() || description == null || startsAt == null
                || capacity < reservedCount || capacity < 1 || venue == null || category == null) {
            throw new IllegalArgumentException("event details are invalid");
        }
        this.title = title;
        this.description = description;
        this.startsAt = startsAt;
        this.capacity = capacity;
        this.venue = venue;
        this.category = category;
    }

    /** Returns the event organiser.
     * @return the organiser account
     */
    public User getOrganiser() {
        return organiser;
    }

    /** Returns the event venue.
     * @return the venue
     */
    public Venue getVenue() {
        return venue;
    }

    /** Returns the event category.
     * @return the category
     */
    public Category getCategory() {
        return category;
    }

    /** Returns reservations associated with the event.
     * @return the event reservations
     */
    public List<Reservation> getReservations() {
        return List.copyOf(reservations);
    }
}
