# Trivo-M — On-Demand Home & Commercial Cleaning

A high-end, dark-mode, mobile-first single-page app for luxury on-demand cleaning: homes, apartments, and commercial spaces. The experience is modeled on the Marriott Bonvoy mobile app's visual system, navigation, seamless authentication, and loyalty mechanics — reimagined for spotless spaces and Trivo-M Points.

## What's included

- `index.html` — the complete production-shaped app (zero build step): splash, auth, onboarding, home feed, Book/Explore, booking drawer, Bookings + specialist chat, Saved, and the Account member hub.
- `bonvoy-app/index.html` — standalone copy used as the mobile web app source.
- `android/` — native WebView wrapper with the same app bundled in `app/src/main/assets/www/index.html`.
- `favicon.svg`, `site.webmanifest` — Trivo-M brand assets and PWA metadata.
- `vercel.json`, `robots.txt`, `sitemap.xml` — deployment and crawl configuration.

## Run locally

Open `index.html` directly, or serve the folder:

```bash
python -m http.server 8080
# or
npx serve .
```

Then visit `http://localhost:8080`. The layout is phone-first and becomes a centered 480px app shell on larger screens.

## Demo access

- Tap **Continue as Demo Member** on the logged-out Home screen for instant access.
- Or open **Sign In** and tap **Quick-fill demo credentials**, then **Sign In**.
  - Email: `alex.morgan@example.com`
  - Member ID: `TM-849201`
  - Password: `TrivoM123!`
- Joining creates a unique `TM-######` Member ID and starts the account at `0 Cleanings • 500 Pts`.
- Sessions persist in `localStorage` under `trivo_m_app_v1`, including bookings, chats, points, saved packages, and preferences.
- Enable **Biometrics** to see the one-tap passkey/biometric quick sign-in prompt on the next visit.

## Feature map

| Area | Highlights |
| --- | --- |
| Design | `#1C1C1E` / `#2A2A2D` dark palette, `#E86C3A` coral accent, Plus Jakarta Sans, white pill CTAs, uppercase micro-labels |
| Navigation | Persistent 5-tab bottom bar: Home, Book, Bookings, Saved, Account; coral active indicator; sticky search pill |
| Auth | Sign-in bottom sheet with inline validation, show/hide password, password recovery flow, biometrics toggle, loading state, registration with live password strength, Data Privacy Center |
| Home | Editorial hero, coral member status bar, recommended offers carousel, services carousel, rewards & tier breakdown |
| Book | Live search/filter, featured packages, wide experience cards, Signature and Specialty tier carousels |
| Booking drawer | Property size, add-ons, date/time window, saved address, live price + points summary, confirmation into Bookings |
| Bookings | Active/upcoming cleaning cards with specialist, arrival window, Smart Lock status, reschedule demo action |
| Chats | Empty-state illustration with helper copy, live mock thread after booking, send messages and specialist auto-replies |
| Saved | Save/remove packages from search results, book directly from saved list |
| Account | Member card with ID/tier/points, inline editable profile, cleaning preferences, biometrics, password change, payment methods, notifications, sign out |

## Deploy to Vercel

Import the repository with **Framework: Other**, **Build Command: none**, **Output Directory: `.`**, or use the CLI:

```bash
npm i -g vercel
vercel --prod
```

Update the placeholder `trivo-m.vercel.app` URLs in `robots.txt` and `sitemap.xml` when using a custom domain.

## Android app

Open the `android/` folder in Android Studio, let Gradle sync, then run on a device/emulator or build a debug APK:

```bash
cd android
gradle assembleDebug
```

The WebView loads the bundled Trivo-M experience from `app/src/main/assets/www/index.html`. After changing `index.html`, copy it there (and to `bonvoy-app/index.html`) so all three copies stay in sync. The GitHub Actions workflow in `.github/workflows/build-android.yml` builds and uploads a debug APK.

## Production integration points

This is a complete client-side demo. Before accepting live bookings or payments:

- Replace local auth with a real identity provider (OAuth/OIDC/passkeys) and a secure token store; the demo hashes passwords locally only to validate the flow.
- Wire the booking drawer to availability/pricing and payment services.
- Connect specialist chat to a real messaging backend.
- Move the loyalty ledger (points, tiers, cleanings) to a server-side source of truth.
- Replace Unsplash demo photography with licensed brand assets.
