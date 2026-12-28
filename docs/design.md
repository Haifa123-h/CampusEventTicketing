# Campus Event Ticketing: Design Note

## 1. Problem statement

Campus events are managed through shared spreadsheets and group chats. Two students can claim the same last seat, and organisers cannot reliably tell who is attending.

**Who needs it:** students who want a seat, organisers who run events, and an administrator who manages accounts.

**Why a dedicated system helps:** it keeps one up-to-date record, enforces capacity automatically, gives each reservation a unique ticket code and restricts who can see or change data.

## 2. Users and roles

| Role | Can | Cannot |
| --- | --- | --- |
| Student | Browse events; reserve one seat per event; view and cancel own reservations and tickets | Create or edit events; see other students' reservations; manage users |
| Organiser | Create and edit own events; view their reservations and attendance | Change or inspect another organiser's events; reserve seats with this account; manage users |
| Administrator | Manage users; view attendance; cancel any reservation | Exceed event capacity; reserve seats or create events with this account |

Visitors who are not logged in can only browse events. The administrator creates accounts; there is no self-registration.

## 3. User stories

1. As a student, I want to browse upcoming events, so that I can find ones to attend.
2. As a student, I want to see an event's date, venue, capacity and seats left, so that I can decide whether to reserve.
3. As a student, I want to reserve a seat, so that my place is guaranteed.
4. As a student, I want to receive a unique ticket code, so that I can prove my reservation.
5. As a student, I want to view and cancel my reservations, so that I can release a seat I will not use.
6. As an organiser, I want to create and edit my events, so that students see accurate information.
7. As an organiser, I want to view reservations and attendance for my events, so that I can prepare for them.
8. As an administrator, I want to manage user accounts and roles, so that only the right people have access.

## 4. Entity relationship diagram

```mermaid
erDiagram
  USER ||--o{ EVENT : organises
  USER ||--o{ RESERVATION : makes
  EVENT ||--o{ RESERVATION : receives
  VENUE ||--o{ EVENT : hosts
  CATEGORY ||--o{ EVENT : classifies
  RESERVATION ||--|| TICKET : has
  USER {
    long id PK
    string username UK
    string email UK
    string passwordHash
    string role
    boolean active
  }
  EVENT {
    long id PK
    string title
    string description
    datetime startsAt
    int capacity
    int reservedCount
    long organiser_id FK
    long venue_id FK
    long category_id FK
  }
  VENUE {
    long id PK
    string name
    string location
  }
  CATEGORY {
    long id PK
    string name UK
  }
  RESERVATION {
    long id PK
    long user_id FK
    long event_id FK
    datetime reservedAt
    string status
  }
  TICKET {
    long id PK
    long reservation_id FK, UK
    string uniqueCode UK
    boolean checkedIn
  }
```

| Relationship | Cardinality | Foreign key |
| --- | --- | --- |
| User (organiser) to Event | 1 to 0..many | event.organiser_id |
| User (student) to Reservation | 1 to 0..many | reservation.user_id |
| Event to Reservation | 1 to 0..many | reservation.event_id |
| Venue to Event | 1 to 0..many | event.venue_id |
| Category to Event | 1 to 0..many | event.category_id |
| Reservation to Ticket | 1 to 1 | ticket.reservation_id (unique) |

**One-to-many and its inverse:** one Event has many Reservations, and each Reservation belongs to one Event. `Reservation.event` is `@ManyToOne` with `@JoinColumn(name = "event_id")`; this is the owning side, which holds the foreign key. `Event.reservations` is `@OneToMany(mappedBy = "event")`, the inverse side.

Status is CONFIRMED or CANCELLED. A student has at most one reservation per event, enforced by a unique constraint on (user_id, event_id). Seats left = capacity - reservedCount.

**Ticket validity:** a ticket is valid only while its reservation is CONFIRMED. Cancellation makes it invalid. Reactivation keeps the same reservation id, reservedAt and ticket row, but replaces the ticket code with a new random UUID and resets checkedIn to false. The old code is never restored or deliberately reused.

## 5. Hardest part: the last seat

One seat remains. Students A and B click Reserve at the same moment. Both read "1 seat left", both pass the check, and both save a reservation. The event is now overbooked. Checking capacity is not enough because another transaction can act between the check and the save.

**Solution: a pessimistic row lock.** In one transaction, the reservation service:

1. Loads the Event with `LockModeType.PESSIMISTIC_WRITE`.
2. Looks for this student's reservation for the event; if it is CONFIRMED, returns 409.
3. Checks that a seat is free.
4. Creates a reservation and ticket, or reactivates the CANCELLED reservation with a new ticket code.
5. Increases reservedCount.
6. Commits, which releases the lock.

B waits for A to commit, then sees no seats and gets 409 Conflict. Any failure rolls everything back. Editing capacity uses the same lock, and capacity cannot drop below reservedCount.

**Cancellation:** the service locks the Event, then re-reads the reservation and ticket. Only a change from CONFIRMED to CANCELLED decreases reservedCount. A repeated cancellation changes nothing and does not decrease it again.

**Proof:** tests show that:

- two students competing for the last seat give exactly one success, one reservation and one ticket;
- cancelling twice, including at the same moment, frees only one seat;
- reactivation keeps the reservation id and issues a new code, while the old code stays unusable;
- reactivation fails with 409 when the event is full.

## 6. Two project risks

| Risk | Impact | Mitigation |
| --- | --- | --- |
| Deployment or database configuration fails (datasource, driver, javax/jakarta mix, H2 and PostgreSQL differences) | The WAR does not deploy, which fails the build gate | Deploy a walking skeleton early, pin versions, test PostgreSQL early, rehearse on a clean server |
| Simultaneous reservations overbook an event | Wrong data, and the functionality grade is capped | Row lock in one transaction, built early and tested with concurrent requests on H2 and PostgreSQL |

## 7. REST API contract

JSON is used throughout. Protected operations use HTTP Basic over HTTPS. `POST` and `DELETE` also require the `X-Requested-With` header (403 without it), and no cross-origin access is allowed; this is implemented in M4. Errors return `{"error": "CODE", "message": "text"}`.

| Operation and purpose | Access | Request | Success | Errors |
| --- | --- | --- | --- | --- |
| GET /api/events: list upcoming events | Public | None | 200: array of id, title, startsAt, venue, category, seatsLeft | None expected |
| GET /api/events/{id}: event details | Public | Path id | 200: list fields plus description, capacity | 400 invalid id; 404 unknown |
| POST /api/events/{id}/reservations: reserve a seat | Student | Path id, no body; user comes from login | 201: code, eventId, status, reservedAt (also on reactivation, with a new code and the original reservedAt) | 400, 401, 403, 404; 409 full, duplicate or event started |
| DELETE /api/reservations/{code}: cancel | Owning student or admin | Path ticket code | 204: no body; repeating it with the same code frees no extra seat | 401, 403; 404 unknown or replaced code; 409 event started |
| GET /api/events/{id}/attendance: attendee list | Owning organiser or admin | Path id | 200: eventId, capacity, reservedCount, confirmed attendees only (username, code, checkedIn) | 400, 401, 403, 404 |

The user's id is never accepted from the request, so one student cannot reserve or cancel as another. Responses use DTOs and never include password hashes.

**Database failure (any operation):** the transaction is rolled back and the API returns HTTP 500 with this fixed body:

```json
{"error": "INTERNAL_ERROR", "message": "An unexpected error occurred. Please try again later."}
```

The response never includes SQL, table names, connection details, exception names or stack traces. Details are logged on the server only. Web pages show an equally generic error page. Business refusals such as a full event keep their own status codes.
