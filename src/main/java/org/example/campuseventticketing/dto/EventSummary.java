// Exposes safe event-list fields to public browser views.
package org.example.campuseventticketing.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.example.campuseventticketing.model.Event;

/** Contains the public fields displayed for an upcoming event. */
public class EventSummary {
    private static final DateTimeFormatter DISPLAY_TIME =
            DateTimeFormatter.ofPattern("EEEE, d MMM yyyy 'at' HH:mm");

    private final Long id;
    private final String title;
    private final String startsAt;
    private final String venueName;
    private final String categoryName;
    private final int seatsLeft;

    /** Copies public event-list values from the entity.
     * @param event the event to summarize
     */
    public EventSummary(Event event) {
        this.id = event.getId();
        this.title = event.getTitle();
        this.startsAt = DISPLAY_TIME.format(event.getStartsAt());
        this.venueName = event.getVenue().getName();
        this.categoryName = event.getCategory().getName();
        this.seatsLeft = event.getSeatsLeft();
    }

    /** Returns the event identifier.
     * @return the event id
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

    /** Returns the formatted event start time.
     * @return the display start time
     */
    public String getStartsAt() {
        return startsAt;
    }

    /** Returns the venue display name.
     * @return the venue name
     */
    public String getVenueName() {
        return venueName;
    }

    /** Returns the category display name.
     * @return the category name
     */
    public String getCategoryName() {
        return categoryName;
    }

    /** Returns the number of seats remaining.
     * @return capacity minus the reserved count
     */
    public int getSeatsLeft() {
        return seatsLeft;
    }
}
