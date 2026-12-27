# Planned REST API

The following five operations are planned. Their contracts remain subject to design review.

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/events` | List events |
| `GET` | `/api/events/{id}` | Read an event |
| `POST` | `/api/events` | Create an event |
| `POST` | `/api/bookings` | Book event tickets |
| `GET` | `/api/bookings/{id}` | Read a booking |

JAX-RS resources will return DTOs. Services own business rules, capacity checks, and authorization; repositories handle persistence.
