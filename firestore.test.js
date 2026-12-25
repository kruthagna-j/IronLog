const { test, before, after, beforeEach } = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require("@firebase/rules-unit-testing");
const {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  getDocs,
  collection,
  query,
  where,
  writeBatch,
  increment,
  serverTimestamp,
  Timestamp,
} = require("firebase/firestore");

const PROJECT_ID = "demo-no-project";
const RULES_PATH = "./firestore.rules";

let testEnv;

before(async () => {
  const rules = fs.readFileSync(RULES_PATH, "utf8");
  const [host, portStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host,
      port: Number(portStr),
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

function pastTs() {
  return Timestamp.fromDate(new Date(Date.now() - 2000));
}

test("unauthenticated users cannot read or write any collection", async () => {
  const unauthedDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(getDoc(doc(unauthedDb, "users", "u1")));
  await assertFails(getDocs(collection(unauthedDb, "social_posts")));
  await assertFails(getDocs(query(collection(unauthedDb, "social_posts"), where("visibility", "==", "PUBLIC"))));
  await assertFails(
    setDoc(doc(unauthedDb, "social_posts", "post_1"), {
      authorId: "u1",
      authorName: "Alice",
      authorUsername: "alice",
      postType: "WORKOUT",
      title: "Leg Day",
      likesCount: 0,
      commentsCount: 0,
      visibility: "PUBLIC",
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    })
  );
});

test("user profile enforces owner isolation and immutable fields", async () => {
  const aliceDb = testEnv.authenticatedContext("alice").firestore();
  const bobDb = testEnv.authenticatedContext("bob").firestore();

  await assertSucceeds(
    setDoc(doc(aliceDb, "users", "alice"), {
      userId: "alice",
      displayName: "Alice Lifter",
      username: "alice_lifts",
      bio: "Strength athlete",
      profileVisibility: "PUBLIC",
      workoutVisibility: "PUBLIC",
      weightUnit: "KG",
      distanceUnit: "KM",
      barbellWeightKg: 20.0,
      defaultRestSeconds: 90,
      themeMode: "DARK",
      totalWorkouts: 0,
      createdAt: pastTs(),
      updatedAt: pastTs(),
    })
  );

  // Bob cannot read or overwrite Alice's private profile
  await assertFails(getDoc(doc(bobDb, "users", "alice")));
  await assertFails(updateDoc(doc(bobDb, "users", "alice"), { displayName: "Hacked", updatedAt: serverTimestamp() }));

  // Alice can update allowed fields
  await assertSucceeds(
    updateDoc(doc(aliceDb, "users", "alice"), {
      displayName: "Alice Strong",
      bio: "PR chasing",
      updatedAt: serverTimestamp(),
    })
  );

  // Alice cannot mutate userId or createdAt
  await assertFails(updateDoc(doc(aliceDb, "users", "alice"), { userId: "bob", updatedAt: serverTimestamp() }));
  await assertFails(updateDoc(doc(aliceDb, "users", "alice"), { createdAt: serverTimestamp(), updatedAt: serverTimestamp() }));
});

test("private workouts, routines, measurements, and following stay isolated per user", async () => {
  const aliceDb = testEnv.authenticatedContext("alice").firestore();
  const bobDb = testEnv.authenticatedContext("bob").firestore();

  await assertSucceeds(
    setDoc(doc(aliceDb, "users", "alice", "workouts", "w_1"), {
      userId: "alice",
      title: "Push Day",
      notes: "Felt great",
      startedAtMs: 1000,
      finishedAtMs: 4600,
      durationSeconds: 3600,
      totalVolumeKg: 5400.5,
      totalSets: 18,
      totalReps: 140,
      prCount: 2,
      visibility: "PUBLIC",
      payloadJson: "{}",
      createdAt: pastTs(),
      updatedAt: pastTs(),
    })
  );
  await assertFails(getDoc(doc(bobDb, "users", "alice", "workouts", "w_1")));
  await assertFails(getDocs(collection(bobDb, "users", "alice", "workouts")));

  await assertSucceeds(
    setDoc(doc(aliceDb, "users", "alice", "routines", "r_1"), {
      userId: "alice",
      name: "Upper A",
      folderName: "Strength",
      notes: "",
      exerciseCount: 6,
      scheduledDays: "MON,THU",
      payloadJson: "[]",
      createdAt: pastTs(),
      updatedAt: pastTs(),
    })
  );
  await assertFails(getDoc(doc(bobDb, "users", "alice", "routines", "r_1")));

  await assertSucceeds(
    setDoc(doc(aliceDb, "users", "alice", "measurements", "m_1"), {
      userId: "alice",
      metric: "Bodyweight",
      value: 72.5,
      unit: "kg",
      notes: "Morning",
      recordedAtMs: 1700000000000,
      createdAt: pastTs(),
    })
  );
  await assertFails(getDoc(doc(bobDb, "users", "alice", "measurements", "m_1")));

  await assertSucceeds(
    setDoc(doc(aliceDb, "users", "alice", "following", "bob"), {
      userId: "alice",
      targetUserId: "bob",
      targetUsername: "bob_barbell",
      targetDisplayName: "Bob",
      createdAt: pastTs(),
    })
  );
  await assertFails(getDoc(doc(bobDb, "users", "alice", "following", "bob")));
  await assertFails(
    setDoc(doc(aliceDb, "users", "alice", "following", "mismatch"), {
      userId: "alice",
      targetUserId: "charlie",
      targetUsername: "charlie",
      targetDisplayName: "Charlie",
      createdAt: pastTs(),
    })
  );
});

test("public feed allows filtered query, blocks unfiltered query, supports likes and comments", async () => {
  const aliceDb = testEnv.authenticatedContext("alice").firestore();
  const bobDb = testEnv.authenticatedContext("bob").firestore();

  await assertSucceeds(
    setDoc(doc(aliceDb, "social_posts", "post_pub"), {
      authorId: "alice",
      authorName: "Alice",
      authorUsername: "alice",
      postType: "PR",
      title: "New Squat PR",
      summary: "Hit 140kg!",
      exerciseSummary: "Back Squat 1x140kg",
      totalVolumeKg: 4200.0,
      durationSeconds: 3200,
      totalSets: 12,
      prCount: 1,
      likesCount: 0,
      commentsCount: 0,
      visibility: "PUBLIC",
      createdAt: pastTs(),
      updatedAt: pastTs(),
    })
  );
  await assertSucceeds(
    setDoc(doc(aliceDb, "social_posts", "post_priv"), {
      authorId: "alice",
      authorName: "Alice",
      authorUsername: "alice",
      postType: "WORKOUT",
      title: "Private Session",
      likesCount: 0,
      commentsCount: 0,
      visibility: "PRIVATE",
      createdAt: pastTs(),
      updatedAt: pastTs(),
    })
  );

  // Unfiltered query must fail for Bob
  await assertFails(getDocs(collection(bobDb, "social_posts")));

  // Filtered PUBLIC query succeeds
  const pubSnap = await assertSucceeds(
    getDocs(query(collection(bobDb, "social_posts"), where("visibility", "==", "PUBLIC")))
  );
  assert.equal(pubSnap.size, 1);

  // Bob cannot read Alice's PRIVATE post directly
  await assertFails(getDoc(doc(bobDb, "social_posts", "post_priv")));

  // Bob can like public post via atomic batch (matches CloudRepository.toggleLike)
  const likeBatch = writeBatch(bobDb);
  likeBatch.set(doc(bobDb, "social_posts", "post_pub", "likes", "bob"), {
    userId: "bob",
    reaction: "FIRE",
    createdAt: serverTimestamp(),
  });
  likeBatch.update(doc(bobDb, "social_posts", "post_pub"), {
    likesCount: increment(1),
    updatedAt: serverTimestamp(),
  });
  await assertSucceeds(likeBatch.commit());

  // Bob cannot cheat likesCount by +5 or edit title
  await assertFails(updateDoc(doc(bobDb, "social_posts", "post_pub"), { likesCount: increment(5), updatedAt: serverTimestamp() }));
  await assertFails(updateDoc(doc(bobDb, "social_posts", "post_pub"), { title: "Hijacked", updatedAt: serverTimestamp() }));

  // Bob can unlike via batch
  const unlikeBatch = writeBatch(bobDb);
  unlikeBatch.delete(doc(bobDb, "social_posts", "post_pub", "likes", "bob"));
  unlikeBatch.update(doc(bobDb, "social_posts", "post_pub"), {
    likesCount: increment(-1),
    updatedAt: serverTimestamp(),
  });
  await assertSucceeds(unlikeBatch.commit());

  // Cannot drop likesCount below 0
  await assertFails(updateDoc(doc(bobDb, "social_posts", "post_pub"), { likesCount: -1, updatedAt: serverTimestamp() }));

  // Bob can add a comment + increment commentsCount via atomic batch
  const commentBatch = writeBatch(bobDb);
  commentBatch.set(doc(bobDb, "social_posts", "post_pub", "comments", "c_1"), {
    authorId: "bob",
    authorName: "Bob",
    authorUsername: "bob",
    text: "Massive squat!",
    createdAt: serverTimestamp(),
  });
  commentBatch.update(doc(bobDb, "social_posts", "post_pub"), {
    commentsCount: increment(1),
    updatedAt: serverTimestamp(),
  });
  await assertSucceeds(commentBatch.commit());

  // Bob cannot delete Alice's post
  await assertFails(deleteDoc(doc(bobDb, "social_posts", "post_pub")));
  // Alice can delete her own post
  await assertSucceeds(deleteDoc(doc(aliceDb, "social_posts", "post_pub")));
});

test("public_profiles enforces visibility filtering and owner writes", async () => {
  const aliceDb = testEnv.authenticatedContext("alice").firestore();
  const bobDb = testEnv.authenticatedContext("bob").firestore();

  await assertSucceeds(
    setDoc(doc(aliceDb, "public_profiles", "alice"), {
      userId: "alice",
      displayName: "Alice",
      username: "alice",
      bio: "Lifter",
      visibility: "PUBLIC",
      totalWorkouts: 10,
      updatedAt: pastTs(),
    })
  );
  await assertFails(getDocs(collection(bobDb, "public_profiles")));
  const snap = await assertSucceeds(
    getDocs(query(collection(bobDb, "public_profiles"), where("visibility", "==", "PUBLIC")))
  );
  assert.equal(snap.size, 1);

  await assertFails(updateDoc(doc(bobDb, "public_profiles", "alice"), { displayName: "Spoof", updatedAt: serverTimestamp() }));
});
