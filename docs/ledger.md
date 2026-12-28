# Project ledger

| Task | Status | Commit | Version / checks | Risks / notes |
| --- | --- | --- | --- | --- |
| M0-2 — repository configuration and project skeleton | Committed | `17580d4` | V1: PASS (`mvn -B clean verify`); V2: NOT RUN | Design note was not supplied; deployment and HTTP checks remain separate. |
| M1-1B — database-backed status page | Committed | `fc9e371` | H2 runtime: PASS (`/status` returned 200 and count 3) | Runtime check repeated on the M1-3 branch. |
| M1-2 — session login and role protection | Committed | `fd24147` | PostgreSQL admin login: PASS (`GET=200`, `POST=302`, `ADMIN=200`); H2 student, organiser, and admin logins: PASS (`GET=200`, `POST=302`, `LANDING=200` each) | All role redirects verified. |
| M1-3 — PostgreSQL configuration and milestone closure | Committed | `feat(db): verify PostgreSQL configuration` | PostgreSQL datasource pool: PASS; PostgreSQL package: PASS (19 tests); deployment: PASS (`OK`); PostgreSQL `/status`: PASS (count 1 before and after redeploy); admin login: PASS. H2 package: PASS (19 tests); deployment: PASS (`OK`); `/status`: PASS (count 3). H2 student, organiser, and admin logins: PASS (`GET=200`, `POST=302`, `LANDING=200` each). `mvn -B clean verify`: PASS (19 tests). | Feature branch pushed; M1 merge verification follows. |

No milestone or design review completion is claimed.