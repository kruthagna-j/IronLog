# IronLog Web
Web-only IronLog client built with Next.js App Router, React, TypeScript and Firebase Web SDK. This lives in its own /web folder and does not change the Android app.

## Run locally
1. Install Node.js 22 or later.
2. Copy .env.example to .env.local and add Firebase Web app values.
3. From this folder run npm install, then npm run dev.
4. Open http://localhost:3000.

The workout UI works in local-first mode without Firebase credentials. Local records are browser-specific. Firebase sign-in and Firestore sync require a registered Firebase Web app and Email/Password authentication enabled.

## Current milestone
Responsive shell, dashboard, live workout logging, local autosave, rest timer, exercise filters, routine creation/duplication, workout history, volume chart, profile, JSON backup/restore, Firebase email/password auth and manual Firestore sync foundation. Cloud sync is inactive until Firebase Web credentials are supplied. Social feed, friends, comments, advanced PR analytics, measurements and conflict resolution remain future work. This is not full Hevy parity yet.
