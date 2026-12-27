# Planned entity relationship model

The six planned entities are `User`, `Event`, `Venue`, `Ticket`, `Booking`, and `Payment`.

- A `User` creates many `Event` records; each event has one organizer.
- A `Venue` can host many events; each event uses one venue.
- A `User` can make many `Booking` records; each booking belongs to one user and one event.
- A `Booking` contains one or more `Ticket` records; each ticket belongs to one booking.
- A `Booking` can have a `Payment` record; each payment belongs to one booking.

These are planned relationships, not an implemented or reviewed schema.
