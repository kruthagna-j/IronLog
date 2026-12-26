# IronLog — Hevy parity audit (Phase 1)

**Audited revision:** `2a1699ad56439d846af0106a2428de3848ce16af`  
**Audit scope:** Source-level inspection of the initial Android project commit.  
**Important:** This is a source audit, not a successful build or device test. No feature below should be treated as runtime-verified until QA passes.

## Project identity and stack

- Native Android application using Kotlin and Jetpack Compose (not Flutter).
- Room local database, Kotlin Flow/ViewModel, Firebase Authentication and Firestore.
- Package ID currently `com.aistudio.ironlog.kqxvwm`.
- Build configuration currently requests compile SDK 37 / target SDK 37.
- Seed data contains 108 exercises and 4 program templates with 12 training-day templates.

## Feature inventory

| Area | Source evidence | Audit status |
|---|---|---|
| Main navigation / dashboard | Home, Workout, Exercises, Progress, Social tabs | Present; runtime not verified |
| Exercise catalogue | 108 seeded exercises, custom exercise CRUD, favorites, recent/popular/custom tabs, search history | Present; library depth is far below a large commercial catalogue |
| Anatomy and filters | Front/back anatomy selector, multiple muscles, primary/secondary/both, OR/AND, equipment filters | Present; runtime and filter edge cases unverified |
| Multi-select | Ordered selection, reorder controls, add to active workout/new routine/existing routine | Present |
| Exercise details | Dedicated detail screen and data fields for muscles, equipment, instructions, breathing, mistakes, alternatives | Present; media/demo coverage not established |
| Routines | Create/edit/delete/duplicate, folders, schedule days, targets, rest, exercise ordering, superset group tags | Present; richer program/folder workflows need QA |
| Programs | Four seeded templates | Present but small static catalogue |
| Active workout | Empty/from-routine start, pause/resume, persistent active tables, add/remove/reorder exercises, set add/duplicate/edit/delete, set types, RPE, rest timer, finish/discard | Present; important logging gaps below |
| Supersets | Group IDs and S1/S2/S3 assignment in routine editor; S1/S2 in active workout menu | Partial; no evidence of full giant-set/circuit workflow |
| Tracking modes | Data model has weight/reps, reps-only, bodyweight, assisted, duration, distance, weight+duration and cardio types | Partial; active set editor visibly exposes only weight, reps and RPE fields |
| History / PRs | Completed sessions, exercise/set history, PR entities, estimated 1RM, workout detail/edit/delete | Present; correctness needs edge-case tests |
| Progress | Volume/consistency charts, calendar, body measurements, progress photos | Present; runtime and data correctness unverified |
| Calculators | Plate and warm-up calculators | Present; calculator unit tests exist |
| Social | Profiles, feed, follows, likes, comments, Firestore rules | Present in source; security and end-to-end workflows need emulator/device tests |
| Notifications | Local notification helper, rest timer and PR notifications | Present; duplicate timer-notification path needs review |
| Backup | JSON export/import and clear-local-data repository functions | Present; round-trip and corruption tests missing |
| Settings | Theme, units, rest defaults, notifications and visibility preferences | Present; full settings QA missing |

## Critical issues to fix before calling this a reliable Hevy replacement

1. **Destructive database migration:** Room is at schema version 1 and uses `fallbackToDestructiveMigration(dropAllTables = true)`. A future schema upgrade can erase the user's local workout data. Replace this with explicit migrations and migration tests before shipping.
2. **Authentication blocks app entry:** The root composable shows the auth screen whenever Firebase has no signed-in user. That means a fresh user cannot use the local workout tracker offline before signing in. Make local workout tracking available without an account; cloud/social features can request sign-in separately.
3. **Tracking-mode UI mismatch:** The domain model declares duration, distance, reps-only, bodyweight, assisted bodyweight, weight+duration and cardio, but the active set row currently renders weight/reps/RPE inputs. Implement type-specific inputs and correct volume/PR calculations.
4. **Superset depth:** Current controls assign fixed S1/S2/S3 labels. Add arbitrary group creation, grouping/ungrouping, group reorder and clear visual grouping; implement giant sets/circuits only if their behavior is fully defined and tested.
5. **Exercise catalogue depth:** 108 seeded exercises is a useful starter catalogue, not Hevy-scale coverage. Add a normalized, maintainable exercise dataset with aliases, muscle roles, equipment, tracking type and verified media references. Do not invent exercise demonstration videos.
6. **Timer notification duplication:** Both the root activity and active workout screen watch rest-timer completion and can notify. Consolidate notification ownership into one lifecycle-safe service/worker.
7. **Release configuration:** The application ID is still an AI Studio-generated identifier. Release signing expects external keystore environment variables and a local upload keystore. Production package identity and secure signing must be configured before a distributable release.
8. **Automated test coverage:** Existing tests cover fitness calculators, but do not establish end-to-end correctness for exercise filtering, multi-select, routine persistence, workout recovery, PRs, backup/restore, cloud rules or notifications.

## Phase 1 exit criteria

- [x] Identify actual repository and commit.
- [x] Identify native Android/Kotlin stack.
- [x] Inventory core screens, database, repository, ViewModel and cloud modules.
- [x] Record implemented and partial feature areas.
- [ ] Obtain a reproducible local build.
- [ ] Run static analysis and existing tests.
- [ ] Add Room migration and workflow test plan.
- [ ] Capture reference-vs-IronLog screenshots on a real Android device.

## Recommended implementation order

1. Make local-first startup work without mandatory Firebase authentication.
2. Replace destructive Room migration behavior and add migration tests.
3. Complete tracking-type-aware set entry and calculations.
4. Improve exercise catalogue coverage and exercise-detail media.
5. Upgrade superset/group workflows.
6. Audit and test history, PRs, analytics and backup/restore.
7. Verify Firestore rules and social workflows with emulator tests.
8. Fix notification lifecycle and release signing.
9. Run full Android device QA and build the signed release APK.

**Release rule:** Do not label IronLog complete or Hevy-equivalent based on screen presence. Require tested end-to-end workflows and verified data persistence.


## Phase 2 implementation update

Changes committed after the initial audit:

- Guest/local mode now opens the app without a Firebase session. Local Room workout logging remains available; a sign-in action is retained for cloud/social features.
- Cloud observation streams return empty values while signed out instead of subscribing to Firestore paths that require authentication.
- Removed `fallbackToDestructiveMigration(dropAllTables = true)`. Future schema changes must ship with explicit migrations; this deliberately favors preserving existing workout data over silently wiping it.
- Active workout set rows now expose inputs based on the exercise tracking type:
  - Weight + reps: load and reps.
  - Reps only / bodyweight: reps.
  - Assisted bodyweight: assistance load and reps.
  - Duration: seconds.
  - Distance: meters.
  - Weight + duration: load and seconds.
  - Cardio: seconds and meters.
- Workout volume and load PR calculations are now restricted to weighted-rep exercises; rep PRs are supported for rep-based tracking types.
- App compile/target SDK changed from API 37 (not available in the CI SDK package index at build time) to stable API 36.

### Validation status

- [x] Source changes committed to `hevy-parity-phase1`.
- [x] CI workflow now uses stable Android API 36 packages.
- [ ] Gradle unit tests and debug APK build must complete successfully.
- [ ] Install and verify on a physical Android device.
- [ ] Test guest mode with network disabled, workout save/reopen, all tracking types, PRs and sign-in transition.

**Caution:** Removing destructive fallback prevents automatic erasure but does not itself provide migrations for future schema changes. Any Room entity/schema update must include and test a matching migration before release.

## Phase 3 implementation update

- Active workouts now support dynamically created superset groups and joining any existing group instead of only fixed S1/S2 choices.
- Routine editing now supports dynamically created and reused superset groups instead of fixed S1/S2/S3 chips.
- Active workout volume display now counts only completed non-warmup sets from weighted-rep exercises; bodyweight, assisted, distance and duration tracking no longer inflate load-volume totals.
- Rest-completion and PR notifications are now owned by the app root so the active screen and root do not both send the same alert. The root clears the rest timer after handling completion, including when the workout is minimized.
- Google Sign-In now resolves the optional web-client resource dynamically. Builds without a local `google-services.json` can compile the offline/local workout app; Google sign-in still requires the actual OAuth resource at runtime.

### Phase 3 validation status

- [x] Changes committed to `hevy-parity-phase1`.
- [ ] Re-run unit tests and build after the Google OAuth resource compile fix.
- [ ] Verify dynamic superset creation/joining in both routine editor and active workout on device.
- [ ] Verify exactly one rest notification and one PR notification per event.
- [ ] Verify volume totals for weighted, bodyweight, assisted, cardio and duration exercises.

## Phase 4 implementation update

- Workout history detail now formats each recorded set according to its exercise tracking mode. Examples: reps-only exercises display reps instead of a misleading 0 kg × 0; cardio displays duration and distance; duration-only and distance-only exercises display their actual recorded metric.
- Robolectric unit tests are pinned to API 35 while the application continues compiling against Android API 36. This avoids relying on an unsupported Robolectric runtime SDK level.
- The CI failure before this change was isolated to the Robolectric example test; Kotlin compilation completed. The API 35 change is awaiting a fresh CI result.

### Phase 4 validation status

- [x] History set display now uses tracking mode.
- [x] Robolectric test runtime moved to API 35.
- [ ] Confirm the new test run passes.
- [ ] Confirm debug APK build and artifact upload.
- [ ] Test all history tracking modes with real saved workout data.


## Phase 5 implementation update

- Added exercise-level strength progression to Progress > Overview.
- Users can choose an exercise with completed weighted-rep sets and view its estimated 1RM trend across workout sessions.
- Each chart point uses the best eligible set from that session and the existing Epley formula. Warm-up sets, incomplete sets, invalid rep counts, and non-weighted tracking modes are excluded.
- The chart also displays best and latest estimated 1RM in the user's selected weight unit.

### Phase 5 validation status

- [x] Strength progression UI and session aggregation committed.
- [ ] Confirm Kotlin compilation and unit tests in CI.
- [ ] Confirm chart selection and values with real workout history on an Android device.
- [ ] Add focused unit tests for per-session best-set aggregation and tracking-mode exclusions.


## Phase 6 implementation update

- Added edit and delete actions to each completed workout set in Session Detail.
- Set editor fields follow the exercise tracking mode: weight/reps, reps-only, bodyweight, assisted bodyweight, duration, distance, weight/duration, or cardio.
- RPE, RIR, and set notes can be edited; weight input and display respect the selected kg/lb preference.
- Editing or deleting a set recalculates the parent workout's completed set count, rep count, and weighted volume.
- Personal records for the affected exercise are rebuilt chronologically from the complete remaining workout history. This avoids retaining PRs that were invalidated by editing or deleting their source set.
- Deleting a completed workout also rebuilds PR history for every exercise that was in that workout, so later records do not remain incorrectly attributed.
- Existing workout title/notes editing and repeat-workout behavior remain available.

### Phase 6 validation status

- [x] Per-set edit/delete UI and repository operations committed.
- [x] Workout totals recalculated after set changes.
- [x] Affected exercise PR histories rebuilt after set changes and workout deletion.
- [ ] Confirm Kotlin compilation and unit tests in CI.
- [ ] Exercise all tracking modes, delete-last-set behavior, and PR invalidation on an Android device.

- Added an explicit confirmation dialog before permanently deleting a completed workout.


## Phase 7 implementation update

- Added distinct circuit group creation and assignment in routine templates. Circuit groups use stable `CIRn` identifiers stored in the existing group field, so this feature does not require a Room schema migration.
- Added circuit group creation and reassignment in active workouts. Existing superset groups remain available and are labelled separately from circuits.
- Active workout cards and routine editor entries identify circuit membership separately from superset membership.
- Added previous-performance snapshots when starting a routine or adding an exercise to an active workout. The most recent completed session's first five working-set results are captured using the exercise's tracking mode.
- Active workout exercise cards now show a LAST TIME reference to help compare today's performance with the previous session. Newly added sets inherit the same snapshot.
- Existing move-up/move-down controls in active workouts and routine templates were confirmed during inspection; no duplicate reimplementation was necessary.

### Phase 7 validation status

- [x] Circuit groups in routine templates and active workouts committed.
- [x] Previous-performance snapshots and active workout display committed.
- [x] Existing exercise reorder controls retained.
- [ ] Confirm Kotlin compilation and unit tests in CI.
- [ ] Device-test circuit assignment, previous-performance accuracy, and all tracking types.
- [ ] Full round-based circuit execution and automated exercise substitution are not yet implemented; grouping is available, but these should not be represented as completed functionality.


## Phase 8 implementation update

- Added an in-workout **Replace Exercise** action with a searchable exercise-library picker.
- Replacement updates the existing active exercise record in place, preserving its position, superset/circuit membership, and rest setting while changing exercise identity, equipment, and tracking mode.
- Set rows are reset on replacement (load, reps, duration, distance, RPE/RIR, completion, PR flag, and notes) so values from one movement cannot silently carry into a different movement.
- The replacement's previous-performance summary is loaded from its latest completed session and shown in the active workout.
- The picker excludes the current exercise and supports searching by exercise name or primary muscle.

### Phase 8 validation status

- [x] Active-workout exercise substitution committed.
- [x] Safe set reset and tracking-mode update committed.
- [ ] Confirm Kotlin compilation and unit tests in CI.
- [ ] Device-test replacement across all tracking-mode combinations and ensure historical sessions remain unchanged.
- [ ] Routine-template substitution remains available by editing the routine's exercise list; a dedicated one-tap replacement control in the routine editor is not yet implemented.
- [ ] Automatic circuit round progression remains unimplemented.


## Phase 9 implementation update

- Added direct exercise replacement in the routine editor. The searchable picker supports exercise name and primary/secondary muscle matches and changes only the selected routine row's exercise ID; its target sets, reps, load, rest, notes, ordering, and superset/circuit assignment remain intact.
- Added live circuit round tracking in active workouts. For each circuit with at least two exercises, the UI derives completed rounds from the minimum number of completed non-warmup sets across all circuit members, and shows how many members have completed the current round.
- A circuit round advances only when every member has a completed working set for that round. The tracker updates from the persisted active set records, so it survives recomposition and app restarts with the existing active-workout storage.

### Phase 9 validation status

- [x] Routine-template exercise replacement committed.
- [x] Circuit round progress tracking committed without a Room schema change.
- [ ] Confirm compilation and automated tests in CI.
- [ ] Device-test circuit progress when exercises have unequal set counts, warmups, skipped sets, and replacement during an active circuit.
- [ ] Guided next-exercise navigation and automatic between-round rest sequencing remain future work; the current tracker measures round completion but does not force exercise order.


## Phase 10 implementation update

- Added guided next-exercise navigation to each active circuit tracker.
- The tracker identifies the next circuit member that has not completed a working set in the current round and exposes a **Go to exercise** action.
- Selecting the action smoothly scrolls the active workout list to that exercise. When every member has completed the configured rounds, the tracker reports that the circuit is complete.
- This is guided navigation, not forced sequencing: users can still train in any order, edit groups, or skip exercises.
- Auto-rest behavior now respects circuit rounds: completing an individual circuit exercise does not start rest immediately; rest starts when every circuit member has completed a working set for the round. Non-circuit exercises retain the existing per-set auto-rest behavior.

### Phase 10 validation status

- [x] Guided next-exercise target is derived from saved active-set completion state.
- [x] Scroll navigation added without a database schema change.
- [x] Circuit auto-rest now starts at completed round boundaries instead of after every circuit exercise set.
- [ ] Confirm Kotlin compilation and unit tests in CI.
- [ ] Device-test multiple circuits, non-contiguous circuit members, deleted/replaced members, unequal set counts, completed circuits, and circuit auto-rest timing.


## Phase 11 implementation update

- Extracted circuit round calculation into a pure domain helper shared by the workout UI and automatic rest logic.
- The helper defines total circuit rounds using the member with the fewest configured working sets, caps completed rounds to that total, identifies the next unfinished member, and detects whether a set completion advanced the shared round.
- Warm-up exclusion remains explicit at the call sites, preventing warm-up completion from falsely advancing a circuit round.
- Added unit tests for single-member groups, unequal set counts, incomplete rounds, next-exercise selection, completed-round capping, and round-boundary transitions.

### Phase 11 validation status

- [x] Shared circuit calculation extracted from UI and ViewModel.
- [x] Six focused unit tests added for circuit progression edge cases.
- [ ] Confirm tests and APK build in CI.
- [ ] Device-test circuit progression and rest timer behavior on Android hardware.


## Phase 12 implementation update

- Upgraded JSON backup exports to version 2 and now include routine folders, custom exercises, complete routine metadata and exercise targets, completed workout sessions, workout exercise rows, every recorded set, personal records, body measurements, and progress-photo metadata.
- Import now validates the IronLog backup identity and supported version before writing data. It accepts both version 1 backups and the expanded version 2 format.
- Restore writes related rows in foreign-key-safe order inside a Room transaction. A malformed backup fails without leaving a half-imported set of records.
- Restore merges by stable IDs using Room upserts; it does not wipe unrelated local records.
- Progress-photo URI metadata is preserved, but the image files themselves are not embedded in the JSON. An app-private or device-specific URI may not resolve after moving the backup to another device. The currently active workout is not included in this backup format.

### Phase 12 validation status

- [x] Version 2 export covers completed workout history, set detail, routines, custom exercises, PRs, measurements, and photo metadata.
- [x] Version 1 routine backup compatibility retained.
- [x] Import validation and transactional restore added.
- [ ] Confirm compilation, unit tests, and APK build in CI.
- [ ] Device-test export/import round trips, duplicate imports, invalid JSON, older version 1 files, and missing exercise references.



## Phase 13 implementation update

- Upgraded JSON backups to version 3 and added the currently in-progress workout: session metadata, pause state, rest timer state, exercise order and grouping, tracking types, all set values, RPE/RIR, completion flags, notes, and previous-performance snapshots.
- Restore recreates the active workout, exercises, and sets in dependency order inside the same Room transaction as the rest of the backup.
- To prevent accidental loss of a workout already in progress on the destination device, restore rejects a backup containing an active workout when the destination already has one. The user must finish or discard the destination workout first.
- Version 1 and version 2 backups remain accepted. Older backups without active-workout data do not clear or replace a currently active local workout.

### Phase 13 validation status

- [x] Version 3 export includes active workout state and set details.
- [x] Restore handles active workout data transactionally and checks for an active-workout conflict before writing any imported records.
- [x] Version 1 and version 2 import compatibility retained.
- [ ] Confirm Kotlin compilation, unit tests, and APK build in CI.
- [ ] Device-test restoring an active workout, restoring over an existing active workout, and restoring older backups.
