# Guest User Fingerprinting Prototype

This workspace contains a prototype implementation for guest (unauthenticated) user fingerprinting using a frontend fingerprint library and a Spring Boot backend with MongoDB storage.

## Features
- Frontend captures a browser fingerprint with `@fingerprintjs/fingerprintjs`
- Sends event data with `fingerprintId` to backend APIs
- Backend stores guest sessions and event history in MongoDB
- Includes a simple dashboard view to verify session tracking
- Handles fingerprint-based session stitching / user linking

## Structure
- `frontend/` — static portal prototype and event tracking scripts
- `backend/` — Spring Boot application with Mongo repository
- `docker-compose.yml` — MongoDB service for local validation
- `research/guest_fingerprinting_research.md` — approach comparison and design rationale

## Quick Start
1. Install MongoDB locally and ensure it is running on `mongodb://localhost:27017`.
2. The backend is configured for database `fingerprinting_portal` with username `sandhu` and password `sandhu`.
3. Run backend:
   - `cd backend`
   - `mvn spring-boot:run`
4. Serve the frontend from a local static server:
   - `cd frontend`
   - `python -m http.server 8000`
   - open `http://localhost:8000/index.html`
5. View captured sessions:
   - `http://localhost:8000/dashboard.html`

## Notes
- This prototype uses a browser fingerprint ID as the primary guest identifier.
- Events include page views, clicks, and time-on-page metrics.
- `guest_sessions` are stored in MongoDB with `fingerprint_id`, `first_seen`, `last_seen`, and event history.
