# IronLog Cloud Backend

Firebase Cloud Functions v2 + Firebase Authentication + Cloud Firestore.

## Responsibilities

- Firebase Auth owns identity; client-provided user IDs are never trusted.
- Firestore stores profiles, routines, workout history, measurements and social records.
- Callable Functions reserve unique usernames and perform social mutations transactionally.
- The Android app remains local-first: Room is the source of truth for immediate workout logging. Sync jobs upload/download changes when online.
- No billing, subscription, or paid-feature entitlement system is included.

## Functions

| Callable | Purpose |
| --- | --- |
| `completeProfileSetup` | Validate profile data and reserve a unique username atomically |
| `togglePostLike` | Toggle a like/reaction and update the count in one transaction |
| `addPostComment` | Create a comment and increment its count transactionally |
| `deletePostComment` | Delete an owned comment and decrement the count transactionally |
| `deleteIronLogAccount` | Explicitly confirmed account deletion and associated data cleanup |

All callables require Firebase Authentication and App Check.

## Setup

1. Create/select the Firebase project in the Firebase Console.
2. Enable Authentication providers needed by the app (email/password and Google are typical).
3. Register the Android application using the exact `applicationId` in `app/build.gradle.kts`.
4. Download `google-services.json` into `app/`. Never commit service-account private keys or local secrets.
5. Enable Cloud Firestore and create the database in the same region as the Functions deployment. The current Functions region is `asia-south1`; if the existing Firestore database is in another region, change the Functions region before deploying.
6. Configure Android App Check with Play Integrity for production. Use the debug provider only for local development.
7. Install Firebase CLI and authenticate: `firebase login`.
8. Select the actual Firebase project: `firebase use --add`. Do not use the named database ID as a project ID.
9. From `functions/`, run `npm install` and `npm run build`.
10. From repository root, run `firebase deploy --only functions,firestore:rules`.

## Emulator

From repository root:

```bash
npm --prefix functions install
npm --prefix functions run build
firebase emulators:start --only auth,firestore,functions
```

The Firestore emulator is configured on port 8085. The Functions emulator uses its default port 5001.

## Data and offline guarantees

Workout entry must never wait for a network response. Persist every set, active-session checkpoint, rest deadline, routine edit and completed workout in Room first. Maintain a sync outbox with stable document IDs, operation type, local revision and retry state. Sync workers should use idempotent upserts and a server acknowledgement cursor; never delete local data just because an upload failed.

Do not sync an active workout by replacing the whole document blindly. Merge using stable workout/exercise/set IDs and a monotonically increasing local revision. Resolve conflicting edits explicitly; preserve the local copy until the server confirms the merged version.

## Security notes

- Firestore rules default-deny everything not explicitly matched.
- Private user data is scoped under `/users/{uid}`.
- Public profile documents contain only fields intended for discovery.
- Social counters are updated by trusted server callables, not arbitrary client increments.
- Never ship Admin SDK credentials or service-account JSON in the Android app.
