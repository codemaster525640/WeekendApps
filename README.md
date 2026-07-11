# Weekend Apps — Android

Kotlin + Jetpack Compose. Malaysia's weekend event marketplace.

## Run it

1. **Android Studio** (Ladybug 2024.2.1 or newer) → `File ▸ Open` → select this folder.
2. Android Studio will sync Gradle and generate the wrapper JAR automatically.
   (From a terminal instead? Run `gradle wrapper` once, then `./gradlew installDebug`.)
3. Pick an emulator or device (min **API 24**, Android 7.0) → hit ▶️ **Run**.

No API keys. No backend. No network. It boots straight into the app.

## What's wired up

| # | Screen | Route |
|---|--------|-------|
| 1 | Splash | `splash` |
| 2 | Onboarding | `onboard` |
| 3 | Login | `login` |
| 4 | Register (interest chips seed the recommender) | `register` |
| 5 | **Home — the Jom Rail** | `home` |
| 6 | Nearby (distance-bucketed) | `nearby` |
| 7 | Search (live filtering + trending) | `search` |
| 8 | Category | `category/{cat}` |
| 9 | Event detail | `event/{id}` |
| 10 | Map (price pills) | `map` |
| 11 | Saved | `saved` |
| 12 | Booking (stepper, live totals) | `booking/{id}` |
| 13 | Payment (FPX / DuitNow / Card / GPay) | `payment/{id}` |
| 14 | Ticket (offline QR) | `ticket/{id}` |
| 15 | Profile + loyalty | `profile` |
| 16 | Organizer dashboard | `dashboard` |
| 17 | Create event | `create` |
| 18 | Analytics (funnel) | `analytics` |
| 19 | Notifications | `notifications` |
| 20 | Settings (EN / BM live) | `settings` |

**Try this flow:** Home → tap *Rentak Ruang: Indie Night* → **Get tickets** → change quantity, watch the total recalculate → **Continue to payment** → **Pay** → you land on a real ticket with a QR.

**Switch roles:** Profile → *Switch to organizer mode*. The bottom bar changes to Dashboard / Create / Analytics.

**See Bahasa Malaysia:** device Settings → Languages → add *Bahasa Melayu*. `values-ms/strings.xml` is fully translated.

## Structure

```
data/Models.kt          Domain models + in-memory repository + rules recommender
nav/WeekendViewModel.kt Single StateFlow source of truth
ui/theme/Theme.kt       Design tokens — palette, type scale, category gradients
ui/components/          EventCard, EventRow, JomRail, chips, badges, stat tiles
ui/screens/             20 screens across 4 files
MainActivity.kt         NavHost + role-aware bottom bar
```

## Three decisions worth knowing

1. **Money is `Sen` (an integer value class).** `RM119.00` is `11900`. Floats in a ticketing app eventually cost you real money.
2. **The client never computes its own total.** `buildOrder()` mirrors what the server does; when you wire up the backend, the API's number wins.
3. **The ticket QR is offline-first.** It renders with the radio off — venues in KL basements have no signal, and a ticket that needs 4G is not a ticket.

## Wiring up a real backend

Everything is behind one seam. Replace the body of `EventRepository.nearby()` / `byId()` with Retrofit calls to `GET /v1/events/nearby` — **no UI code changes.** Full API spec, Postgres schema and deployment plan are in `weekend-apps-spec.md`.

Swap in when you're ready:
- **Images:** `EventPhoto` renders a gradient. Drop in Coil's `AsyncImage` — one composable.
- **Map:** `MapScreen` is a placeholder canvas. Add `com.google.maps.android:maps-compose`; the price-pill markers stay exactly as designed.
- **QR:** `QrBlock()` is a deterministic stand-in. Use ZXing's `BarcodeEncoder` on the signed HMAC payload.
- **Fonts:** the type scale is set in `Theme.kt`. Drop Bricolage Grotesque + Plus Jakarta Sans into `res/font` and everything inherits.

---
Made in Malaysia 🇲🇾
