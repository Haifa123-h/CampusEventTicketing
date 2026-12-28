// Exposes safe event details for the public event details view.
package org.example.campuseventticketing.dto;

import org.example.campuseventticketing.model.Event;

/** Contains event-list fields and additional public detail fields. */
public class EventDetails extends EventSummary {
    private final String description;
    private final int capacity;
    private final Long venueId;
    private final Long categoryId;

    /** Copies public detail values from the event entity.
     * @param event the event to describe
     */
    public EventDetails(Event event) {
        super(event);
        this.description = event.getDescription();
        this.capacity = event.getCapacity();
        this.venueId = event.getVenue().getId();
        this.categoryId = event.getCategory().getId();
    }

    /** Returns the event description.
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /** Returns the event seat capacity.
     * @return the maximum number of seats
     */
    public int getCapacity() {
        return capacity;
    }

    /** Returns the venue identifier used by edit forms.
     * @return the venue id
     */
    public Long getVenueId() { return venueId; }

    /** Returns the category identifier used by edit forms.
     * @return the category id
     */
    public Long getCategoryId() { return categoryId; }
}
