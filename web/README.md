# IronLog Web

A responsive, web-only IronLog client built with Next.js, React and TypeScript. This project is intentionally separate from the existing Android app.

## Stack
- Next.js App Router + React + TypeScript
- CSS design system (no heavy UI framework)
- Firebase Web SDK for the existing IronLog Firebase project
- Browser-local persistence for fast/offline workout capture
- Recharts for analytics

## Run
1. Install Node.js 20+.
2. Copy .env.example to .env.local and fill in Firebase Web app values.
3. Run npm install.
4. Run npm run dev and open http://localhost:3000.

The UI can be explored without Firebase configuration. Until Firebase Web credentials and the existing project's web App Check setup are configured, records remain in this browser's local storage. Never commit .env.local.

## Existing backend
This web client is built alongside the existing Firebase backend branch. The Firestore rules and callable functions remain authoritative for account and social operations. Do not weaken default-deny Firestore rules to make the website work.

## Current milestone
The initial web foundation provides the app shell, responsive visual system, dashboard, typed workout domain and local-first storage. Workout logging, routine management, exercise library, analytics, authentication and cloud sync are implemented in subsequent milestones; do not represent this foundation as complete Hevy parity.
