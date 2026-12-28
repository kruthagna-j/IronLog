# Firebase deployment checklist

Do these in the Firebase Console before deployment:

- [ ] Confirm the Firebase project ID (it is not the Firestore database ID).
- [ ] Confirm the Firestore database ID is `ai-studio-android-ironlog-3d7706eb-cbbd-4959-96dc-e40694dd9c53`, or update the Admin SDK initialization and `firebase.json` if the database was recreated.
- [ ] Confirm the Firestore database location. The Cloud Functions region in `functions/src/index.ts` must be changed to the same/nearest supported region before deployment.
- [ ] Enable Email/Password and Google sign-in providers in Firebase Authentication.
- [ ] Configure Play Integrity App Check for the Android package ID.
- [ ] Download the correct `google-services.json` into `app/` (do not commit it unless project policy explicitly allows public client config; never commit service-account credentials).
- [ ] Confirm Cloud Functions deployment eligibility and billing requirements for the Firebase project.
- [ ] Deploy Firestore rules and Cloud Functions together.
- [ ] Run emulator tests and a signed-in device smoke test before enabling social writes in a release.

Commands after selecting the real Firebase project with `firebase use --add`:

```bash
npm --prefix functions install
npm --prefix functions run build
firebase emulators:exec --project demo-no-project --only firestore "node --test firestore.test.js"
firebase deploy --only firestore:rules,functions
```

Do not deploy with a guessed project ID or a mismatched Firestore region.
