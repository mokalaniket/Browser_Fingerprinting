# Guest User Fingerprinting Research

## Overview
Guest user fingerprinting is a technique that collects device and browser signals to generate a persistent pseudo-unique identifier for unauthenticated visitors. This helps track behavior across sessions without requiring login, while still preserving anonymity by avoiding personal identification data.

## Fingerprinting Approaches

### 1. FingerprintJS
- Open-source library that creates a consistent visitor identifier from a set of browser signals.
- Uses signals such as User-Agent, language, screen resolution, timezone, canvas, WebGL, and installed fonts.
- Strong support for browser updates and some anti-fraud features in the commercial version.
- Easy frontend integration and widely adopted.

### 2. ClientJS
- Smaller library for generating browser fingerprints and client metadata.
- Good for basic fingerprinting and freeform client-side data collection.
- Less actively maintained than FingerprintJS and less focused on robustness against browser changes.
- Fewer built-in signals and less community review compared to FingerprintJS.

### 3. Custom Approach
- Build fingerprinting manually using available browser APIs.
- Maximum control over which signals are captured.
- Higher engineering overhead and greater risk of missing important browser variability.
- Harder to maintain as browser fingerprint surfaces evolve and privacy restrictions tighten.

## Signal Comparison
Common fingerprinting signals include:
- User-Agent string
- Screen width/height and device pixel ratio
- Timezone and language
- Platform and hardware concurrency
- Browser plugins and installed fonts
- HTML5 Canvas fingerprinting
- WebGL renderer fingerprint
- Audio context fingerprint
- Local storage/local fingerprint storage

FingerprintJS supports many of these signals and handles normalization, making it the best fit for a prototype.

## Privacy & Compliance
Fingerprinting is privacy-sensitive and may be regulated under GDPR and other data protection laws.

Key considerations:
- Avoid linking fingerprints directly to personally identifiable information (PII).
- Use the fingerprint only for session analytics, fraud detection, and personalization.
- Provide clear privacy notices and opt-out choices where required.
- Allow users to delete or reset fingerprint-based tracking on request.
- Treat the fingerprint as a pseudonymous identifier rather than a user identity.

## Design Decisions

### Client-side fingerprint generation
Fingerprint generation happens on the client side using `@fingerprintjs/fingerprintjs`. This enables immediate capture of browser signals and reduces backend dependency on raw device detail.

### Data flow
1. Frontend generates `fingerprintId`.
2. Store `fingerprintId` locally in `localStorage` to preserve it across sessions.
3. Send events to backend API `/api/events` with `fingerprintId`.
4. Backend upserts a guest session in MongoDB.
5. Dashboard or logs query `/api/sessions` for verification.

### Events captured
- `page_view` — page load and basic metadata
- `click` — user action event
- `time_on_page` — elapsed time spent before leaving page

### Schema design
MongoDB collection: `guest_sessions`

Fields:
- `fingerprint_id` — guest identifier from FingerprintJS
- `first_seen` — session creation timestamp
- `last_seen` — most recent event timestamp
- `events` — list of tracked events
- `user_id` — optional account ID if user logs in later

Each event contains:
- `eventType`
- `pageUrl`
- `timestamp`
- `metadata`

## Prototype Implementation
The prototype includes:
- `frontend/index.html` and `frontend/app.js` for fingerprint capture and event transmission
- `frontend/dashboard.html` for session verification
- `backend` Spring Boot app with MongoDB persistence

### Backend behavior
- Accepts POST `/api/events`
- Stores or updates guest sessions in MongoDB
- Returns all sessions at GET `/api/sessions`
- Supports fingerprint-user stitching by accepting `userId` with an event payload

## Recommendation
For a production rollout, use FingerprintJS as the base fingerprint source and store only pseudonymous identifiers in MongoDB. Combine fingerprint tracking with other bot detection signals and session-based analytics, but ensure a strong privacy policy explaining guest tracking.

## Trade-offs
- Pros: better guest visibility without login, improved analytics/fraud detection, easy frontend integration
- Cons: browser fingerprinting can be evaded by privacy tools, and it raises compliance/privacy considerations

## Next Steps
- Add server-side enrichment for additional request signals
- Introduce fingerprint rotation handling and collision mitigation
- Implement opt-out and privacy controls
- Add a login stitching workflow when a guest authenticates
