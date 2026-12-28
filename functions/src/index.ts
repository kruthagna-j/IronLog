import { initializeApp } from "firebase-admin/app";
import { getAuth } from "firebase-admin/auth";
import { FieldValue, getFirestore } from "firebase-admin/firestore";
import { HttpsError, onCall } from "firebase-functions/v2/https";
import { setGlobalOptions } from "firebase-functions/v2";

const app = initializeApp();
// Must match the named Firestore database configured in firebase.json.
const db = getFirestore(app, "ai-studio-android-ironlog-3d7706eb-cbbd-4959-96dc-e40694dd9c53");
setGlobalOptions({ region: "asia-south1", maxInstances: 10 });
const auth = getAuth();

type CallableRequest<T> = { auth?: { uid: string } | null; data: T };

function requireUid(request: CallableRequest<unknown>): string {
  const uid = request.auth?.uid;
  if (!uid) throw new HttpsError("unauthenticated", "Sign in to continue.");
  return uid;
}

function cleanString(value: unknown, field: string, max: number): string {
  if (typeof value !== "string") throw new HttpsError("invalid-argument", `${field} must be text.`);
  const result = value.trim();
  if (!result || result.length > max) {
    throw new HttpsError("invalid-argument", `${field} must be between 1 and ${max} characters.`);
  }
  return result;
}

function normalizeUsername(value: unknown): string {
  const username = cleanString(value, "Username", 24).toLowerCase().replace(/^@/, "");
  if (!/^[a-z0-9][a-z0-9_]{2,23}$/.test(username)) {
    throw new HttpsError("invalid-argument", "Username must be 3–24 characters using letters, numbers or underscores.");
  }
  return username;
}

function safeVisibility(value: unknown): "PUBLIC" | "PRIVATE" {
  return value === "PUBLIC" ? "PUBLIC" : "PRIVATE";
}

/**
 * Atomically reserves a unique username and creates the private/public profile.
 * The authenticated UID is always taken from the verified Firebase token.
 */
export const completeProfileSetup = onCall(
  { enforceAppCheck: true },
  async (request) => {
    const uid = requireUid(request);
    const displayName = cleanString(request.data?.displayName, "Display name", 80);
    const username = normalizeUsername(request.data?.username);
    const bio = typeof request.data?.bio === "string" ? request.data.bio.trim().slice(0, 280) : "";
    const usernameRef = db.doc(`usernames/${username}`);
    const profileRef = db.doc(`users/${uid}`);
    const publicRef = db.doc(`public_profiles/${uid}`);

    await db.runTransaction(async (tx) => {
      const [profileSnap, usernameSnap] = await Promise.all([
        tx.get(profileRef),
        tx.get(usernameRef),
      ]);
      if (usernameSnap.exists && usernameSnap.data()?.uid !== uid) {
        throw new HttpsError("already-exists", "That username is already taken.");
      }
      const oldUsername = profileSnap.data()?.username as string | undefined;
      const oldRef = oldUsername && oldUsername !== username ? db.doc(`usernames/${oldUsername}`) : null;
      const oldSnap = oldRef ? await tx.get(oldRef) : null;
      const now = FieldValue.serverTimestamp();
      if (oldRef && oldSnap?.data()?.uid === uid) tx.delete(oldRef);
      tx.set(usernameRef, { uid, username, createdAt: now });
      tx.set(profileRef, {
        userId: uid,
        displayName,
        username,
        bio,
        profileVisibility: safeVisibility(request.data?.profileVisibility),
        workoutVisibility: safeVisibility(request.data?.workoutVisibility),
        photoUrl: typeof request.data?.photoUrl === "string"
          ? request.data.photoUrl.trim().slice(0, 500)
          : (profileSnap.data()?.photoUrl ?? ""),
        weightUnit: request.data?.weightUnit === "LB" ? "LB" : (profileSnap.data()?.weightUnit ?? "KG"),
        distanceUnit: request.data?.distanceUnit === "MI" ? "MI" : (profileSnap.data()?.distanceUnit ?? "KM"),
        barbellWeightKg: Number.isFinite(Number(request.data?.barbellWeightKg))
          ? Math.min(100, Math.max(0, Number(request.data.barbellWeightKg)))
          : (profileSnap.data()?.barbellWeightKg ?? 20),
        defaultRestSeconds: Number.isFinite(Number(request.data?.defaultRestSeconds))
          ? Math.min(600, Math.max(10, Math.floor(Number(request.data.defaultRestSeconds))))
          : (profileSnap.data()?.defaultRestSeconds ?? 90),
        themeMode: ["DARK", "LIGHT", "SYSTEM"].includes(request.data?.themeMode)
          ? request.data.themeMode
          : (profileSnap.data()?.themeMode ?? "SYSTEM"),
        totalWorkouts: Number.isFinite(Number(request.data?.totalWorkouts))
          ? Math.max(0, Math.floor(Number(request.data.totalWorkouts)))
          : (profileSnap.data()?.totalWorkouts ?? 0),
        createdAt: profileSnap.exists ? profileSnap.data()?.createdAt : now,
        updatedAt: now,
      }, { merge: true });
      tx.set(publicRef, {
        userId: uid,
        displayName,
        username,
        bio,
        ...(typeof request.data?.photoUrl === "string" && request.data.photoUrl.trim()
          ? { photoUrl: request.data.photoUrl.trim().slice(0, 500) }
          : (profileSnap.data()?.photoUrl ? { photoUrl: profileSnap.data()?.photoUrl } : {})),
        visibility: safeVisibility(request.data?.profileVisibility),
        totalWorkouts: profileSnap.data()?.totalWorkouts ?? 0,
        updatedAt: now,
      });
    });
    return { ok: true, username };
  },
);

/** Creates a feed post using the verified profile, never caller-supplied author identity. */
export const createSocialPost = onCall(
  { enforceAppCheck: true },
  async (request) => {
    const uid = requireUid(request);
    const profileSnap = await db.doc(`users/${uid}`).get();
    const profile = profileSnap.data();
    if (!profile) throw new HttpsError("failed-precondition", "Complete your profile before posting.");

    const postType = ["WORKOUT", "ROUTINE", "PR", "PROGRESS"].includes(request.data?.postType)
      ? request.data.postType
      : "WORKOUT";
    const title = cleanString(request.data?.title, "Title", 120);
    const summary = typeof request.data?.summary === "string" ? request.data.summary.trim().slice(0, 1000) : "";
    const exerciseSummary = typeof request.data?.exerciseSummary === "string"
      ? request.data.exerciseSummary.trim().slice(0, 2000)
      : "";
    const visibility = safeVisibility(request.data?.visibility);
    const postRef = db.collection("social_posts").doc();
    await postRef.create({
      authorId: uid,
      authorName: String(profile.displayName ?? "Athlete").slice(0, 80),
      authorUsername: String(profile.username ?? "athlete").slice(0, 40),
      postType,
      title,
      summary,
      exerciseSummary,
      totalVolumeKg: Math.max(0, Number(request.data?.totalVolumeKg) || 0),
      durationSeconds: Math.max(0, Math.floor(Number(request.data?.durationSeconds) || 0)),
      totalSets: Math.max(0, Math.floor(Number(request.data?.totalSets) || 0)),
      prCount: Math.max(0, Math.floor(Number(request.data?.prCount) || 0)),
      likesCount: 0,
      commentsCount: 0,
      visibility,
      createdAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    });
    return { ok: true, postId: postRef.id };
  },
);

/** Server-controlled like toggle; clients cannot forge aggregate counters. */
export const togglePostLike = onCall(
  { enforceAppCheck: true },
  async (request) => {
    const uid = requireUid(request);
    const postId = cleanString(request.data?.postId, "Post ID", 128);
    const reaction = ["FIRE", "MUSCLE", "CLAP", "LIKE"].includes(request.data?.reaction)
      ? request.data.reaction
      : "LIKE";
    const postRef = db.doc(`social_posts/${postId}`);
    const likeRef = postRef.collection("likes").doc(uid);
    let liked = false;

    await db.runTransaction(async (tx) => {
      const [postSnap, likeSnap] = await Promise.all([tx.get(postRef), tx.get(likeRef)]);
      if (!postSnap.exists) throw new HttpsError("not-found", "Post not found.");
      const post = postSnap.data()!;
      if (post.visibility !== "PUBLIC" && post.authorId !== uid) {
        throw new HttpsError("permission-denied", "You cannot react to this post.");
      }
      const current = Number(post.likesCount ?? 0);
      if (likeSnap.exists) {
        tx.delete(likeRef);
        tx.update(postRef, { likesCount: Math.max(0, current - 1), updatedAt: FieldValue.serverTimestamp() });
        liked = false;
      } else {
        tx.create(likeRef, { userId: uid, reaction, createdAt: FieldValue.serverTimestamp() });
        tx.update(postRef, { likesCount: current + 1, updatedAt: FieldValue.serverTimestamp() });
        liked = true;
      }
    });
    return { ok: true, liked };
  },
);

/** Adds a comment and increments its post counter in one transaction. */
export const addPostComment = onCall(
  { enforceAppCheck: true },
  async (request) => {
    const uid = requireUid(request);
    const postId = cleanString(request.data?.postId, "Post ID", 128);
    const body = cleanString(request.data?.text, "Comment", 500);
    const postRef = db.doc(`social_posts/${postId}`);
    const commentRef = postRef.collection("comments").doc();
    const profileSnap = await db.doc(`users/${uid}`).get();
    const profile = profileSnap.data();
    if (!profile) throw new HttpsError("failed-precondition", "Complete your profile before commenting.");

    await db.runTransaction(async (tx) => {
      const postSnap = await tx.get(postRef);
      if (!postSnap.exists) throw new HttpsError("not-found", "Post not found.");
      const post = postSnap.data()!;
      if (post.visibility !== "PUBLIC" && post.authorId !== uid) {
        throw new HttpsError("permission-denied", "You cannot comment on this post.");
      }
      tx.create(commentRef, {
        authorId: uid,
        authorName: String(profile.displayName ?? "Athlete").slice(0, 80),
        authorUsername: String(profile.username ?? "athlete").slice(0, 40),
        text: body,
        createdAt: FieldValue.serverTimestamp(),
      });
      tx.update(postRef, {
        commentsCount: Number(post.commentsCount ?? 0) + 1,
        updatedAt: FieldValue.serverTimestamp(),
      });
    });
    return { ok: true, commentId: commentRef.id };
  },
);

/** Deletes an author's own comment and keeps the aggregate count consistent. */
export const deletePostComment = onCall(
  { enforceAppCheck: true },
  async (request) => {
    const uid = requireUid(request);
    const postId = cleanString(request.data?.postId, "Post ID", 128);
    const commentId = cleanString(request.data?.commentId, "Comment ID", 128);
    const postRef = db.doc(`social_posts/${postId}`);
    const commentRef = postRef.collection("comments").doc(commentId);

    await db.runTransaction(async (tx) => {
      const [postSnap, commentSnap] = await Promise.all([tx.get(postRef), tx.get(commentRef)]);
      if (!postSnap.exists || !commentSnap.exists) throw new HttpsError("not-found", "Comment not found.");
      if (commentSnap.data()?.authorId !== uid && postSnap.data()?.authorId !== uid) {
        throw new HttpsError("permission-denied", "Only the comment author or post owner can delete it.");
      }
      tx.delete(commentRef);
      tx.update(postRef, {
        commentsCount: Math.max(0, Number(postSnap.data()?.commentsCount ?? 0) - 1),
        updatedAt: FieldValue.serverTimestamp(),
      });
    });
    return { ok: true };
  },
);

/** Privacy-safe account deletion. Requires an explicit confirmation flag. */
export const deleteIronLogAccount = onCall(
  { enforceAppCheck: true },
  async (request) => {
    const uid = requireUid(request);
    if (request.data?.confirm !== true) {
      throw new HttpsError("failed-precondition", "Explicit account deletion confirmation is required.");
    }

    const userRef = db.doc(`users/${uid}`);
    const profileSnap = await userRef.get();
    const username = profileSnap.data()?.username as string | undefined;

    // Remove authored posts and their subcollections before deleting the account.
    const posts = await db.collection("social_posts").where("authorId", "==", uid).get();
    for (const post of posts.docs) {
      await db.recursiveDelete(post.ref);
    }
    await db.recursiveDelete(userRef);
    await db.doc(`public_profiles/${uid}`).delete().catch(() => undefined);
    if (username) {
      const usernameRef = db.doc(`usernames/${username}`);
      await db.runTransaction(async (tx) => {
        const snap = await tx.get(usernameRef);
        if (snap.data()?.uid === uid) tx.delete(usernameRef);
      });
    }
    await auth.deleteUser(uid);
    return { ok: true };
  },
);
