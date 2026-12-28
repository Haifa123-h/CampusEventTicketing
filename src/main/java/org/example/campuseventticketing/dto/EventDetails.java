// Exposes safe event details for the public event details view.
package org.example.campuseventticketing.dto;

import org.example.campuseventticketing.model.Event;

/** Contains event-list fields and additional public detail fields. */
public class EventDetails extends EventSummary {
    private final String description;
    private final int capacity;

    /** Copies public detail values from the event entity.
     * @param event the event to describe
     */
    public EventDetails(Event event) {
        super(event);
        this.description = event.getDescription();
        this.capacity = event.getCapacity();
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
}
