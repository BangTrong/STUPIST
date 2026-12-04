# Firebase and cloud setup

This extension replaces demo Ranked identities with Firebase ID tokens. Room remains local. Public decks remain sample metadata. Existing demo RP is not migrated to real accounts. Matchmaking and match state remain in memory: use one backend instance. This is not production-ready; no end-to-end tests have been run.

## Backend

Use the same Firebase project as the Android app. Set FIREBASE_PROJECT_ID and GOOGLE_APPLICATION_CREDENTIALS (path to a service account credential supplied by the project owner, outside the repository). Never commit credentials. Local development: `mvn spring-boot:run` from backend. For cloud, use the backend Dockerfile with backend as build context, one instance, HTTPS at the hosting proxy, and health check `/api/health`. Set DB_URL to a JDBC PostgreSQL URL, DB_USER and DB_PASSWORD to the database credentials. Use the provider's secret-file facility for the Firebase credential and set GOOGLE_APPLICATION_CREDENTIALS to its mounted path. Do not expose database credentials to Android. PORT is supplied by the host (default 8080).

## Android

Build from root: `./gradlew assembleDebug -PbackendUrl=https://YOUR-HOST` (Windows: `gradlew.bat`). Local debug uses adb reverse and default loopback URL. Do not send Firebase tokens over public HTTP. All API routes except health require a Firebase bearer ID token. GET /api/me returns the current player; Ranked requests retain playerId but the server verifies ownership. POST /api/ranked/result is removed; submit answers instead. GET result remains available. Older demo API examples in other docs describe the previous version.

## Remaining limitations

No actual friend relationships or cloud deck sync; no migration of demo accounts; no durable match state, transactional match settlement, queue expiry or multi-instance matchmaking. Firebase token revocation is not checked immediately. Build and deployment must be confirmed separately.
