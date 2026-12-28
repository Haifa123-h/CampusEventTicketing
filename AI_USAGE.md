# AI usage log

Record AI assistance for future Amber tasks using one entry per task.

## Entry template

- Task ID:
- Date:
- Tool/model:
- Purpose:
- Files or sections assisted:
- Human review performed:
- Validation performed:
- Notes:

## M1-1B — Database-backed status page

- Date: 2026-12-27
- Task: M1-1B
- Prompt summary: Add a JPA-backed user count page, H2 development seeding, PostgreSQL-safe seeding controls, and tests.
- What AI generated: User entity and role enum; repository, stateless service, guarded startup seeder, status servlet and JSP; test-only persistence unit and tests; profile properties and Hibernate test dependency.
- What I changed:
- What I learned:

## M1-3 — PostgreSQL configuration and milestone closure

- Date: 2026-12-28
- Task: M1-3
- Prompt summary: Verify the existing session identity, add a non-destructive PostgreSQL schema and validation configuration, document one-time test-admin creation, and validate PostgreSQL and H2 deployments.
- What AI generated: PostgreSQL schema script; profile-specific Hibernate schema validation configuration; CurrentUser serialization test; PostgreSQL deployment and safe test-admin instructions; production checklist and security documentation updates.
- What I changed: User configured `CampusEventDS`, performed the documented one-time admin insert, and supplied passwords only at local hidden prompts. The app code was not changed to accommodate the login-check script.
- What I learned: Runtime validation must cover actual database persistence and role redirects in addition to profile builds and unit tests.
- Validation performed: `CampusEventDS` pool test passed; PostgreSQL profile package passed (19 tests); WildFly deployment reported `OK`; `/status` returned `1` before and after PostgreSQL redeploy; admin login succeeded (`GET=200`, `POST=302`, `ADMIN=200`). Default H2 package passed (19 tests), deployment reported `OK`, and `/status` returned `3`. The H2 student, organiser, and admin logins each passed (`GET=200`, `POST=302`, `LANDING=200`). `mvn -B clean verify` passed (19 tests) after rebuilding the default WAR; the managed H2 deployment remained `OK` and `/status` stayed at count 3.
- Notes: No password or hash was recorded.
## M1-2 — Session login and role protection

- Date: 2026-12-27
- Task: M1-2
- Prompt summary: Add session login/logout, role-protected placeholder pages, CSRF protection, and H2 development password configuration.
- What AI generated: Credential verification in UserService; safe session identity and CSRF token management; authentication filter, login/logout and protected page servlets; escaped JSP views and generic error pages; unit tests for credentials, route roles, CSRF, and seeding password selection.
- What I changed:
- What I learned:
## M2 — approved design note

- Date: 2026-12-28
- Task: M2 design note
- AI category: Amber
- Tool/model: Claude
- Purpose: Draft the approved M2 design note.
- Files or sections assisted: `docs/design.md`
- Human review performed: The user supplied the approved design note.
- Validation performed: Copied byte-for-byte from `Downloads\design.md`; no application tests run.
- Notes: This design-note task changed documentation only; implementation followed in M2-1.

## M2-1 — event and reservation persistence

- Date: 2026-12-28
- Task: M2-1
- AI category: Amber
- Tool/model: OpenAI Codex
- Purpose: Implement the approved event, venue, category, reservation, and ticket entity model, H2 sample data, and a non-destructive PostgreSQL schema script.
- Files or sections assisted: JPA model classes, `EventSeeder`, test persistence unit and entity test, `db/postgresql/m2-reservation.sql`, `docs/erd.md`, `docs/ledger.md`.
- Human review performed: Reviewed the implementation against `docs/design.md`; PostgreSQL SQL was not applied.
- Validation performed: `mvn -B clean verify` passed (20 tests); default H2 WAR deployed to WildFly 42.0.1; `/campus-event-ticketing/status` returned HTTP 200 with user count 3.
- Notes: PostgreSQL schema and runtime checks are NOT RUN and are required before M2 merge. The first build exposed an incorrect test expectation for M2-3 seat updates; the assertion was corrected and the full build then passed.

## M2-2 — public event list and details

- Date: 2026-12-28
- Task: M2-2
- AI category: Amber
- Tool/model: OpenAI Codex
- Purpose: Implement public upcoming-event list and event detail pages with seats-left values, repository/service DTOs, and unit/H2 tests.
- Files or sections assisted: `EventSummary`, `EventDetails`, `EventRepository`, `EventService`, `EventServlet`, event JSP views, authentication route policy, tests, `docs/api.md`, and `docs/ledger.md`.
- Human review performed: Reviewed browser routes and page fields against the approved `docs/design.md`.
- Validation performed: `mvn -B clean verify` passed (23 tests); H2 WAR deployed to WildFly 42.0.1; `/campus-event-ticketing/events` returned HTTP 200; the seeded single-seat event detail returned HTTP 200 and showed one seat left.
- Notes: PostgreSQL schema/runtime checks are NOT RUN and are required before M2 merge.

## M2-3 — transactional seat reservation

- Date: 2026-12-28
- Task: M2-3
- AI category: Amber
- Tool/model: OpenAI Codex
- Purpose: Implement a student-only CSRF-protected reservation action, transactional event-row locking, ticket issuance, cancellation reactivation, and race/rollback tests.
- Files or sections assisted: event and reservation model behavior, reservation service and exception types, singleton ticket-code generator, event servlet and confirmation view, H2 student seeding, and reservation transaction tests.
- Human review performed: Confirmed the lock-before-check ordering against the approved design note; PostgreSQL was not accessed.
- Validation performed: `mvn -B clean verify` passed (28 tests), including five repeated real-EntityManager H2 last-seat races and duplicate/full/started/non-student/ticket-generation-failure checks. WildFly H2 deployment was `OK`; status, event list, and detail requests returned HTTP 200; anonymous event detail did not show the reserve button. The deployed two-student HTTP race is NOT RUN.
- Notes: No password or hash was printed or recorded. The HTTP race and PostgreSQL checks are NOT RUN and required before M2 merge.

## M2-4 — student interface

- Date: 2026-12-28
- Task: M2-4 student pages
- AI category: Amber
- Tool/model: OpenAI Codex
- Purpose: Add a shared page shell and student dashboard, event browsing links, own reservation and ticket-code list, and CSRF-protected cancellation backed by service ownership and event-lock rules.
- Files or sections assisted: reservation model/service, student reservation DTO and servlet, shared JSP fragments, student/event/login/status JSP views, site CSS, reservation service tests, and `docs/ledger.md`.
- Human review performed: Checked role routes, CSRF form fields, escaped dynamic output, and cancellation ownership/locking against `docs/design.md`.
- Validation performed: `mvn -B clean verify` passed (32 tests); H2 WAR deployed to WildFly 42.0.1 (`OK`); public event, detail, login, status, and CSS requests returned HTTP 200; unauthenticated student routes redirected to login; a POST without CSRF returned HTTP 403.
- Notes: Authenticated student HTTP flow, two-student HTTP race, and PostgreSQL checks are NOT RUN. Race and PostgreSQL checks are required before M2 merge. No password or hash was printed or recorded.

## M2-4 — organiser interface

- Date: 2026-12-28
- Task: M2-4 organiser pages
- AI category: Amber
- Tool/model: OpenAI Codex
- Purpose: Add an organiser home, owned event list, create/edit forms, and confirmed attendee ticket and check-in view using the shared layout.
- Files or sections assisted: event model, event repository/service, event details DTO, organiser servlet and JSP views, shared role router, and `docs/ledger.md`.
- Human review performed: Checked service-level active-organiser and event-ownership rules, capacity validation, output escaping, and CSRF form fields against `docs/design.md`.
- Validation performed: `mvn -B clean verify` passed (32 tests); H2 WAR deployed to WildFly 42.0.1 (`OK`); `/status` returned HTTP 200; organiser event, edit, and attendance routes redirected unauthenticated requests to login; POST without CSRF returned HTTP 403.
- Notes: Authenticated organiser HTTP flow, two-student HTTP race, and PostgreSQL checks are NOT RUN. Race and PostgreSQL checks are required before M2 merge.

## M2-4 — admin interface

- Date: 2026-12-28
- Task: M2-4 admin pages
- AI category: Amber
- Tool/model: OpenAI Codex
- Purpose: Add an administrator home, user listing/create/role/disable actions, and attendance with reservation cancellation using the shared layout.
- Files or sections assisted: user model/repository/service, safe user and attendance DTOs, admin servlet and JSP views, shared role router and event attendance service, and `docs/ledger.md`.
- Human review performed: Checked administrator role guards in services, self-role and self-disable restrictions, CSRF form fields, event locking for reservation cancellation, and escaped dynamic output against `docs/design.md`.
- Validation performed: `mvn -B clean verify` passed (32 tests); H2 WAR deployed to WildFly 42.0.1 (`OK`); `/status` returned HTTP 200; admin user and attendance routes redirected unauthenticated requests to login; POST without CSRF returned HTTP 403.
- Notes: Authenticated admin HTTP flow, two-student HTTP race, and PostgreSQL checks are NOT RUN. Race and PostgreSQL checks are required before M2 merge. Passwords and hashes were not printed or recorded.
