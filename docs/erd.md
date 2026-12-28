# Entity relationship model

The implemented M2 entity model follows the approved [design note](design.md).

```mermaid
erDiagram
  USER ||--o{ EVENT : organises
  USER ||--o{ RESERVATION : makes
  EVENT ||--o{ RESERVATION : receives
  VENUE ||--o{ EVENT : hosts
  CATEGORY ||--o{ EVENT : classifies
  RESERVATION ||--o| TICKET : has
```

`Event` owns its organiser, venue, and category foreign keys. `Reservation` owns its user and event foreign keys, with a unique `(user_id, event_id)` constraint. `Ticket` owns its reservation foreign key, which is unique. Reservation statuses are `CONFIRMED` and `CANCELLED`.

The H2 development build seeds upcoming events and related venues and categories. The PostgreSQL additions are in `src/main/resources/db/postgresql/m2-reservation.sql`; that script creates and grants access to the new tables without applying or dropping data.
