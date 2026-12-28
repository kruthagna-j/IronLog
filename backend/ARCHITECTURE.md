# IronLog Backend and Sync Architecture

## System

```text
Android UI
   |
   v
Room database  <---->  Repository layer  <---->  WorkManager sync queue
   |                                               |
   | offline-first                                 | online retry
   v                                               v
Workout engine                              Firebase Auth token
                                                   |
                                                   v
                                      Firebase Cloud Functions v2
                                                   |
                                                   v
                                             Cloud Firestore
```

## Ownership boundaries

- Room is authoritative for the active session and all local workout writes.
- Firestore is the cloud replica for authenticated cross-device use.
- Firebase Auth UID is the only user identity key.
- Callable Functions own operations requiring atomic validation or counters.
- The Android client may read its own private documents and public documents allowed by rules, but it cannot forge social aggregate counters.
- Exercise catalog and muscle metadata are bundled assets and remain available offline.

## Sync contract

Every locally mutable record needs:
- stable UUID/document ID generated on device;
- `createdAtMs`, `updatedAtMs`, and `localRevision`;
- `syncState` = PENDING, SYNCED, CONFLICT, or FAILED;
- tombstone timestamp for deletes;
- last server acknowledgement.

The sync worker processes oldest pending records in bounded batches, uses exponential backoff, and never blocks workout logging. On sign-out, local workout data remains on device. On account deletion, cloud data is removed only after explicit confirmation.

## Collections

- `users/{uid}`: private profile and preferences.
- `users/{uid}/routines/{routineId}`: user routines.
- `users/{uid}/workouts/{workoutId}`: completed workout summaries and full payload.
- `users/{uid}/measurements/{measurementId}`: body measurements.
- `users/{uid}/following/{targetUid}`: follow edges.
- `public_profiles/{uid}`: non-sensitive public profile projection.
- `usernames/{username}`: unique username reservation.
- `social_posts/{postId}`: public/private feed posts.
- `social_posts/{postId}/likes/{uid}`: one reaction per user.
- `social_posts/{postId}/comments/{commentId}`: comments.

## Operational requirements

- Deploy rules before releasing an app build that uses the new callable social APIs.
- Configure App Check and Authentication providers in Firebase Console.
- Add indexes only when Firestore reports a query requiring one.
- Monitor callable errors and Firestore usage; do not put private workout payloads in public feed documents.
- Keep the emulator suite in CI and run it before every rules change.
