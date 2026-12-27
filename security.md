# Security plan

This document records the planned application security controls; implementation is out of scope for the repository skeleton.

- Store passwords only as BCrypt hashes with an appropriate work factor; never log or return passwords or hashes.
- Authenticate through a service boundary and enforce role, ownership, and event capacity checks in services.
- Use container-managed session cookies with `HttpOnly`, `Secure` in HTTPS deployments, and an appropriate `SameSite` policy. Invalidate sessions on logout and after authentication changes.
- Protect state-changing browser requests with CSRF tokens. Do not rely on CORS or SameSite alone as the CSRF control.
- Keep secrets out of source control and inject production configuration through the deployment environment.
