# EventHub - Event Management & Registration Platform

Organizations sign up, create events, build a public landing page (no code), design a dynamic
registration form, set free ticket categories with capacity, publish a link, and manage participants.

## Tech stack (and why)
| Layer | Choice | Reason |
|---|---|---|
| Backend | Spring Boot 3.2, Java 17 | Mature, structured (controller -> service -> repository) |
| Frontend | JSP + JSTL + Bootstrap 5 | Server-rendered, responsive, no separate build step |
| Security | Spring Security 6: form login + Google OAuth2, roles `ORG` / `ADMIN` | Standard, BCrypt hashing, CSRF on |
| Database | JPA/Hibernate. H2 (default, zero setup) / MySQL (`mysql` profile) | Data is relational (org -> events -> fields/tickets -> registrations) |
| Mail | Spring Mail (any SMTP, e.g. Mailtrap) | Async, never blocks registration |
| QR | ZXing | Ticket QR code |
| Logging | SLF4J + Logback (console + rolling file `logs/app.log`) | |

**Frontend / backend split:** `src/main/webapp/WEB-INF/jsp` = frontend views;
`src/main/java/.../{controller,service,repository,entity,security,config,exception,dto}` = backend.

## Run locally
```bash
# Java 17 + Maven required
cp .env.example .env        # optional; export the variables you need
mvn spring-boot:run
# open http://localhost:8080
```
* MySQL: `SPRING_PROFILES_ACTIVE=mysql DB_URL=... DB_USER=... DB_PASSWORD=... mvn spring-boot:run`
* Google login: create OAuth client in Google Cloud Console, redirect URI
  `http://localhost:8080/login/oauth2/code/google`, then
  `SPRING_PROFILES_ACTIVE=oauth2 GOOGLE_CLIENT_ID=... GOOGLE_CLIENT_SECRET=... mvn spring-boot:run`
  (profiles can be combined: `mysql,oauth2`).
* Email: set `MAIL_ENABLED=true` + `MAIL_HOST/MAIL_PORT/MAIL_USER/MAIL_PASSWORD`.

## Test credentials (seeded on first start)
| Role | Email | Password |
|---|---|---|
| Organization | demo@org.com | Demo@12345 |
| Admin | admin@eventhub.local | Admin@12345 |

Set `SEED_DEMO=false` and change `ADMIN_PASSWORD` in production.

## Database schema
```mermaid
erDiagram
  USERS ||--o{ EVENTS : owns
  EVENTS ||--o{ EVENT_SECTIONS : has
  EVENTS ||--o{ FORM_FIELDS : has
  EVENTS ||--o{ TICKET_CATEGORIES : has
  EVENTS ||--o{ REGISTRATIONS : receives
  TICKET_CATEGORIES ||--o{ REGISTRATIONS : chosen_in
  REGISTRATIONS ||--o{ REGISTRATION_ANSWERS : contains
```
* `registration_answers` stores a snapshot of the field label + answer, so editing the form never corrupts old data.
* `registrations` keeps name/email/phone in dedicated columns (copied from the system fields) for fast search.

## Security & access control
* Passwords hashed with BCrypt; CSRF tokens on every POST; session cookie HttpOnly/SameSite.
* URL rules (`/org/**` = ORG, `/admin/**` = ADMIN) **plus** `@PreAuthorize` on controllers.
* Tenant isolation is enforced in the service layer: every organizer action loads the event via
  `EventService.getOwnedEvent(eventId, orgId)`, which throws `AccessDeniedException` (HTTP 403) for another org's data.
* Server-side validation (Bean Validation + service rules), file uploads restricted to images with generated names,
  user content always HTML-escaped (`c:out`), CSV export neutralises formula injection, colors/fonts/layouts are whitelisted.
* Capacity is checked under a pessimistic row lock, so the last seat cannot be double-booked.
* `GlobalExceptionHandler` maps all errors to friendly pages/flash messages and logs them.

## Features
Done: org sign-up/login/logout (+Google OAuth2), dashboard, event creation/edit, landing page builder
(2 templates, colors, fonts, banner/section images, 8 section types, add/remove/reorder, preview),
dynamic form builder (9 field types, options, mandatory, min/max rules, presets), ticket categories + per-event limit +
registration window + remaining seats + auto-stop, publish/unpublish/close/reopen/cancel/delete, unique readable URL,
public registration, registration ID, confirmation page, confirmation email, QR ticket (print/save),
participant list/search/filter/details/CSV export, per-event stats, admin panel (orgs, events, totals, activate/deactivate, take down).

Skipped: drag-and-drop ordering (up/down buttons used), charts, file-upload form fields, promo video / multiple images, automated tests.

## Assumptions
* One registration per email per event. Registration end date is inclusive; dates use the server time zone.
* New events get default sections, Name/Email/Phone fields (Name & Email cannot be removed) and a "General Admission" category (100 seats).
* Landing page section content is plain text (escaped, line breaks preserved) for safety.
* A ticket category that already has registrations cannot be deleted. Event URL slug never changes after creation.
* Confirmation page is reachable with the registration ID in the URL.

## Known issues
* This code was written without being compiled in the authoring environment - run `mvn clean package` first and fix any small compile issue.
* Uploaded files live on local disk (use S3/Cloudinary for multi-instance deploys).
* Bootstrap is loaded from a CDN (needs internet).
