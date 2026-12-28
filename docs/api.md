# API contract from the approved design

The approved [design note](design.md) defines these REST operations for later API work. M2-2 currently implements the public browser pages at `/events` and `/events/{id}`; it does not expose these REST endpoints yet.

| Method | Path | Access | Result |
| --- | --- | --- | --- |
| `GET` | `/api/events` | Public | Upcoming event summaries with id, title, start time, venue, category, and seats left. |
| `GET` | `/api/events/{id}` | Public | Event summary plus description and capacity; invalid ids return 400 and unknown ids return 404. |
| `POST` | `/api/events/{id}/reservations` | Student | Creates or reactivates a reservation and issues a ticket; capacity, duplicate, and started-event conflicts return 409. |
| `DELETE` | `/api/reservations/{code}` | Owning student or administrator | Cancels the reservation and invalidates its ticket. |
| `GET` | `/api/events/{id}/attendance` | Organising user or administrator | Lists confirmed attendees and ticket check-in state. |

Protected API operations use HTTP Basic over HTTPS. Mutating requests require the `X-Requested-With` header. API resources and these security requirements are outside M2-1 and M2-2.
