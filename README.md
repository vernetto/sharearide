# ShareARide

A community-based ride-sharing platform. Users sign in with Google, join or create a
"Community" (a club, event, or friend group), post ride offers between cities, and
coordinate seats through a request-to-book flow layered on threaded in-app messaging.
Users get notified (email + in-app) on new messages and booking activity, and can save
search alerts ("email me when a new ride from Aosta to Lausanne on 21.7.2026 is posted").
The UI and transactional emails are available in German, English, Italian, French,
Spanish and Portuguese. Origin/destination pickers are backed by a curated database of
Swiss and Italian cities.

## Features

- **Auth**: Google Sign-In only. The frontend verifies the user via Google Identity
  Services, the backend verifies the ID token against Google's JWKS and issues its own
  session JWT.
- **Communities**: create private (invite-code) or public (browsable, join-in-one-click)
  communities.
- **Ride offers**: post a ride (origin, destination, date, time, seats), filter by
  origin/destination/date within a community.
- **Booking**: riders send a request-to-book with an optional message; drivers
  accept/decline. Accepting decrements available seats; cancelling an accepted request
  restores them.
- **Messaging**: every booking request has a threaded conversation (poll-based, no
  websockets) shared between the rider and driver.
- **Notifications**: in-app bell + email on new messages and booking activity.
- **Saved search alerts**: get notified when a new ride offer matches a saved
  origin/destination/date combination, triggered synchronously off ride-offer creation
  (not a polling cron job).

## Stack

- **Backend**: Java 21, Spring Boot 3.3, PostgreSQL, Flyway, Maven, springdoc-openapi
- **Frontend**: React 19, TypeScript, Vite, Tailwind CSS 4, TanStack Query, react-i18next
- **Infra**: Terraform (independent AWS and Azure modules - see `infra/README.md`),
  GitHub Actions CI/CD

## Local development

Requires Docker and Docker Compose.

```bash
docker compose up --build
```

- Frontend: http://localhost:5173
- Backend API + Swagger UI: http://localhost:8080/swagger-ui.html
- MailHog (dev email inbox): http://localhost:8025

Google Sign-In requires a real OAuth client ID. Create one in the
[Google Cloud Console](https://console.cloud.google.com/apis/credentials), add
`http://localhost:5173` as an authorized JavaScript origin, and export it before
starting the stack:

```bash
export GOOGLE_CLIENT_ID=your-client-id.apps.googleusercontent.com
```

Without a real client ID the Google button won't render, but everything else (browsing,
Swagger UI, running tests) still works.

### Running tests

```bash
cd backend && mvn verify        # unit + Testcontainers integration tests
cd frontend && npm ci && npm run lint && npm run typecheck && npm run build
```

## Deployment

Deployable to AWS or Azure via the Terraform modules in `infra/aws` and `infra/azure`,
plus the GitHub Actions workflows in `.github/workflows/`. See `infra/README.md` for the
architecture, cost estimates, and the handful of manual one-time steps (Google OAuth
origins, email domain verification) that fall outside what Terraform can automate.

## Scope notes

This is a complete, working MVP, not a production-hardened system. Deliberate
simplifications, documented inline where they matter most:

- Sessions use a single long-lived JWT (7 days), no refresh-token rotation or revocation.
- The Swiss/Italian cities dataset is a curated list of the largest ~200 municipalities,
  not a verified exhaustive >10k-population census (see the seed migration's header).
- Notification delivery (in-app + email) has no outbox/durability layer; a crash between
  a triggering action's commit and the async listener completing could silently drop one
  notification. Accepted at this scale - see `NotificationEventListener`'s docstring.
- No custom domain/TLS setup, admin/moderation tooling, or rate limiting.

## Repository layout

```
backend/            Spring Boot API
frontend/            React SPA
infra/aws/           Terraform module for AWS
infra/azure/          Terraform module for Azure
.github/workflows/    CI and deploy pipelines
docker-compose.yml    Local dev stack (postgres, mailhog, backend, frontend)
```
