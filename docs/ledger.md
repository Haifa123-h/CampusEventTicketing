# Project ledger

| Task | Status | Commit | Version / checks | Risks / notes |
| --- | --- | --- | --- | --- |
| M0-2 — repository configuration and project skeleton | Committed | `17580d4` | V1: PASS (`mvn -B clean verify`); V2: NOT RUN | Design note was not supplied; deployment and HTTP checks remain separate. |
| M1-1B — database-backed status page | Committed | `fc9e371` | H2 runtime: PASS (`/status` returned 200 and count 3) | Runtime check repeated on the M1-3 branch. |
| M1-2 — session login and role protection | Committed | `fd24147` | PostgreSQL admin login: PASS (`GET=200`, `POST=302`, `ADMIN=200`); H2 student, organiser, and admin logins: PASS (`GET=200`, `POST=302`, `LANDING=200` each) | All role redirects verified. |
| M1-3 — PostgreSQL configuration and milestone closure | Committed | `3d05296` | PostgreSQL datasource pool: PASS; PostgreSQL package: PASS (19 tests); deployment: PASS (`OK`); PostgreSQL `/status`: PASS (count 1 before and after redeploy); admin login: PASS. H2 package: PASS (19 tests); deployment: PASS (`OK`); `/status`: PASS (count 3). H2 student, organiser, and admin logins: PASS (`GET=200`, `POST=302`, `LANDING=200` each). `mvn -B clean verify`: PASS (19 tests). M1 merge: `0afaf97`; post-merge `/status` and dev-admin login: PASS. | M1 was merged and tagged `m1`; this ledger is updated on the M2 feature branch. |
| M2-1 — event and reservation entities and H2 seed | Committed | `027ab2b` | `mvn -B clean verify`: PASS (20 tests); H2 WildFly deployment: PASS (`OK`); `/campus-event-ticketing/status`: PASS (HTTP 200, user count 3). | PostgreSQL schema/runtime checks: NOT RUN; required before M2 merge. |
| M2-2 — public event list and details | Committed | `746beb6` | `mvn -B clean verify`: PASS (23 tests); H2 WildFly deployment: PASS (`OK`); `/events`: PASS (HTTP 200); single-seat `/events/{id}`: PASS (HTTP 200, seats left 1); invalid id: 400; unknown id: 404. | PostgreSQL schema/runtime checks: NOT RUN; required before M2 merge. |
| M2-3 — transactional seat reservation | Committed | `feat(reservation): add seat reservation with locking` | `mvn -B clean verify`: PASS (28 tests); H2 WildFly deployment: PASS (`OK`); `/status`, `/events`, and event details: PASS (HTTP 200); anonymous reserve button: absent. HTTP two-student race: NOT RUN; required before M2 merge. | PostgreSQL checks: NOT RUN; required before M2 merge. |

No milestone or design review completion is claimed.
