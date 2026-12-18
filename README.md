<div align="center">

# UC Daily · 溃结日常记录

**An Android app for recording daily life with ulcerative colitis (UC)**

Every day, log what you eat, your bowel movements, your medications, and how you feel — so you can look back and answer *"what did I eat before the flare started?"*, and easily share everything with your doctor at follow-up visits.

</div>

> 📄 **简体中文版**：[README-cn.md](./README-cn.md)
>
> 📦 **APK download** (latest release, auto-built by GitHub Actions after each `v*` tag): [uc-daily.apk](https://github.com/hualayn/uc-daily/releases/latest/download/uc-daily.apk)
>
> 📋 **Privacy Policy**: [docs/privacy-policy.md](./docs/privacy-policy.md)（简体中文：[隐私政策](./docs/隐私政策.md)）

---

## Screenshots

<table>
  <tr>
    <td align="center" width="50%"><img src="docs/screenshots/home.png" width="250" alt="Home"></td>
    <td align="center" width="50%"><img src="docs/screenshots/tolerance.png" width="250" alt="Tolerance"></td>
  </tr>
  <tr>
    <td align="center"><b>Home</b><br>Calendar (week / full month) · daily stats · today's records</td>
    <td align="center"><b>Tolerance</b><br>Food tolerance: tolerable / try / intolerant</td>
  </tr>
  <tr>
    <td align="center" width="50%"><img src="docs/screenshots/daily-management.png" width="250" alt="Daily Management"></td>
    <td align="center" width="50%"><img src="docs/screenshots/profile.png" width="250" alt="Profile"></td>
  </tr>
  <tr>
    <td align="center"><b>Daily Management</b><br>Evidence-based handbook · self-assessment</td>
    <td align="center"><b>Profile</b><br>Statistics · export / restore · settings</td>
  </tr>
</table>

## What this app is for

Built for people living with ulcerative colitis (UC). It helps you:

- **Find your triggers.** Log every meal (photos + food tags). When a flare starts, look back at the days before it and see what you had eaten. The **Tolerance** page keeps a running list of what you can eat, what to try cautiously, and what to avoid — each food shows how many meal records tagged it, so problem foods stand out.
- **Monitor disease activity.** Every bowel-movement record is automatically scored with a simplified, patient-self-report UCDAI and shown as a colored dot on the calendar: 🟢 remission · 🟡 mild · 🟠 moderate · 🔴 severe.
- **Stay on top of medication.** Set the daily reminder count and times. A missed dose lights the home bell in red and fires a system notification.
- **Show your doctor real data.** Export any date range as TXT or CSV and hand it over at your next visit.
- **Keep everything private.** All data lives on your device (local Room database + app-private photo storage). No accounts, no cloud, no network required.

> ⚠️ The activity score and the Daily Management handbook are for self-monitoring and reference only — they do **not** replace a doctor's diagnosis.

## Pages

Four bottom tabs + a center raised **"+"** button (opens the quick-add panel from any tab: 🍚 Meal · 💩 Bowel movement · 💊 Medication · 📝 Note).

### 🏠 Home

- **Welcome card**: avatar + time-of-day greeting + a rotating daily encouragement banner (the slogan list is editable under *Profile → Settings → Home Slogans*); a medication reminder bell in the top-right corner (shows a red dot when a reminder time has passed but the dose is not recorded yet; tap it to jump back to today and open the add-medication panel; a red system notification is posted at the same time)
- **Today card**: date header (left/right arrows switch week/month) + calendar. Week view by default (swipe left/right to change week, tap to select a date; days with a bowel record are colored by activity level). **Swipe down to expand the full-month view** (swipe up to collapse; in month view, swipe or use the arrows to change month)
- **Daily stats**: meals / bowel movements / medications (count · total); tapping a stat card filters that day's records by category; tap it again or tap "reset" to clear the filter
- **Today's records**: bowel / meal / medication entries mixed in chronological order (today's note pinned on top); on the home tab, tap a card to select it (single selection) to reveal edit/delete buttons

### 🍽️ Tolerance

- Manage food tolerance states: **tolerable (green)** / **try (yellow)** / **intolerant (red)**; foods are added from the "Add Meal" panel (pick the initial state when adding)
- Tap a tag to reveal an **X** badge for deletion; long-press a tag (hold 400 ms) to drag: release inside the same section = reorder, release in another section = change its tolerance state
- Shows how many meal records reference (tag) each food, making it easy to spot problem foods

### 📖 Daily Management

- Daily management handbook (accordion cards, one open at a time, *Diet* open by default): **Diet** / **Lifestyle** / **Medication & Medical Care** / **Psychological Adjustment** / **Self-Assessment & Symptom Reference**
- **Self-assessment**: typical flare-up vs. remission symptom comparison + a simple activity score (4 questions: bowel frequency, blood in stool, abdominal pain, body temperature; total 0–11 → remission / mild / moderate / severe activity)
- Evidence-based reference information — for self-reference only, not a substitute for a doctor's diagnosis

### 👤 Profile

- Avatar (default / male / female) and nickname (both editable)
- Menu:
  - **Statistics**: record days / meal count / bowel-movement days / medication count, activity-level distribution, food-tolerance distribution; tapping a count block opens the full-period record list for that type (year → month → day hierarchy; meal records can be searched by food name)
  - **Medication settings**: set the daily reminder count and reminder times (drives the home-screen bell + system notification)
  - **Export records**: pick a date range + record types (meals / meds / bowel / notes), output as TXT / CSV (CSV also includes all food tolerance), save to clipboard or a file
  - **Restore records**: pick a CSV produced by "Export records" to restore daily records and food tolerance (identical rows on the same day are skipped automatically; daily notes are overwritten by date; food tags are added or updated by name)
  - **Settings**: sub-page with **Home Slogans** (manage the welcome-card carousel list: edit / add / delete / restore the built-in 8) · **Theme** (light / dark / follow system) · **Font Size** · **Language** (12 options, switches instantly — see "Multilingual") · **App Update** (Google Play Core, see "Multilingual") · **About**

## Features

- **Meal records**: breakfast / lunch / dinner / snack, multiple per day; camera capture or multi-select from the gallery (up to 9 photos at a time), multiple photos per record; text note + food tags (maintained on the "Tolerance" tab, multi-selectable when recording)
- **Bowel movement records**: multiple per day (one entry at a time, sorted by time); record count, nighttime diarrhea, stool consistency (Bristol Stool Scale 1–7), blood in stool, mucus, abdominal pain (0–10 score + location), urgency, other discomfort; backfilling a past date can adjust the recorded time
- **Activity score**: a simplified patient-self-report UCDAI (bowel frequency 0–4 + blood in stool 0–4) automatically computes 0–8, classified as remission / mild / moderate / severe; drives the calendar dots and record cards (for self-monitoring only, not a substitute for diagnosis)
- **Medication records**: medication name (with quick picks for frequent meds; long-press a tag to remove the quick pick) + dose, multiple per day, supports edit / delete
- **Medication reminders**: set the reminder count / times under "Profile → Medication settings"; a dose counts as missed when "number of reminder times already due > number of med records today". When missed: the home bell shows a red dot (tap to go straight to add-medication) + a system notification (persistent red status-bar icon / launcher badge, text "You still have N missed doses, please take your medication soon!"). Sync is triggered at each reminder time by inexact alarms (AlarmManager, `setAndAllowWhileIdle`, no alarm permission needed) — reminders fire even when the app is backgrounded or killed by the system, and re-register after reboot; only the notification permission is required (runtime prompt on Android 13+)
- **Daily note**: one free-form text entry per day (bowel, sleep, mood, discomfort…); also supported when backfilling past dates
- **Record export**: TXT / CSV, filtered by date range and record type, output to clipboard or a file — handy for showing your doctor
- **Edit / delete**: every record card is editable (deletion asks for confirmation)
- **Fullscreen viewer**: tap a photo to view it enlarged (swipe between multiple photos)
- **Date backfill**: tap any date in the home week / full-month calendar to view or backfill that day's records
- **Theme**: light / dark / follow system (switch under "Profile → Settings → Theme")
- **Multilingual**: follows the system language by default; you can manually switch between 12 options under "Profile → Settings → Language" (follow system / 简体中文 / English / 日本語 / 한국어 / Français / Deutsch / Italiano / Español / Português / Русский / العربية). The UI, the medication-reminder notification and its channel description follow the selected language; Arabic automatically enables RTL layout
- **In-app updates**: integrated Google Play Core (app-update 2.x) Flexible in-app updates — a silent check at startup, plus a manual check under "Profile → Settings → App Update"; when a new version is found: "Update now" → background download → "Restart now" to apply

## Tech Stack

- **Kotlin** 2.2.10 / **AGP** 9.3.0 / **Gradle** 9.5.0
- **Jetpack Compose** + Material3 (bottom NavigationBar with four tabs + center quick-add; record panels are global overlays, openable from any tab)
- **Room** 2.7.1 (local SQLite, fresh database schema, version 1)
- **Coil** 2.7.0 (image loading)
- **MVVM** architecture (ViewModel + StateFlow)
- **Google Play Core** (`com.google.android.play:app-update:2.1.0`): Flexible in-app updates (delivers new versions of the multilingual app)

## Multilingual

- **String resources**: all UI copy lives in `app/src/main/res/values*/strings.xml` (Simplified Chinese by default + 10 locale directories: `values-en` / `values-ja` / `values-ko` / `values-fr` / `values-de` / `values-it` / `values-es` / `values-pt` / `values-ru` / `values-ar`). Code reads them via `stringResource(R.string.x)` / `context.getString(...)`; enum/list labels (meal types, tolerance states, Bristol scale, bleeding, pain location, activity level, theme, font size, weekdays, etc.) are defined as `@StringRes` resource ids.
- **Language switching**: `AppLocale` (`app/src/main/java/com/ucdaily/AppLocale.kt`) owns the language options and persistence (SharedPreferences `app_prefs / app_language`, default "follow system"); `UcDailyApp` and `MainActivity` wrap the base context with the selected locale in `attachBaseContext`, and `Activity.recreate()` applies the change instantly. The application-level locale ensures even background reminders (alarm / boot receiver / service) use the selected language.
- **Delivery via Google Play Core**: language resources ship inside the App Bundle (AAB) and Google Play delivers only the languages relevant to each user ("deliver languages relevant to the user" is enabled in Play Console), so users never download extra language packs. New versions (with new languages / features) are pushed through Google Play and can be installed in-app via Play Core (silent check at startup + manual check under "Profile → Settings → App Update" → background download → restart to apply). Note: in-app updates only work for builds installed from Google Play; sideloaded builds degrade silently.
- **Publishing tips**: when publishing the AAB in Play Console, tick "deliver only languages relevant to the user" to enable per-language delivery; keep `android:supportsRtl="true"` in the Manifest so Arabic renders right-to-left correctly.

## Requirements

- Android SDK 26+ (Android 8.0)
- JDK 17+ (the Gradle toolchain downloads the required JDK automatically at build time)
- Android Studio Iguana or later

## Build

```bash
# from the repo root
./gradlew assembleDebug        # Windows: gradlew.bat assembleDebug
```

The APK is produced at `app/build/outputs/apk/debug/`.

## Project Structure

```
app/src/main/java/com/ucdaily/
├── UcDailyApp.kt         # Application: applies the selected locale (default: follow system)
├── AppLocale.kt          # Multilingual: language options, persistence, attachBaseContext wrapping
├── MainActivity.kt       # Entry: bottom tab layout, camera/gallery launchers, global panel layer, in-app update UI
├── MedReminder.kt        # Med reminders: post/cancel system notification + alarm scheduling + alarm/boot receivers (works in background)
├── MedReminderService.kt # Med-reminder service (coroutine scope for reminder sync)
├── play/
│   └── AppUpdate.kt      # Google Play Core in-app update (Flexible): check / download / restart
├── ui/
│   ├── MealLogViewModel.kt      # ViewModel: state management (single MealUiState), drafts, data operations
│   ├── HomeScreen.kt            # Home tab: welcome card (med bell), calendar (week / full month), daily stats, today's records
│   ├── ToleranceScreen.kt       # Tolerance tab: food tolerance (tap to delete / drag to reorder / drag across sections to change state)
│   ├── DailyManagementScreen.kt # Daily Management tab: management handbook (accordion cards) + self-assessment score
│   ├── ProfileScreen.kt         # Profile tab: avatar / nickname + menu (stats / med settings / export / restore / settings)
│   ├── SettingsScreen.kt        # Settings page: home slogans / theme / font size / language / app update / about
│   ├── HomeSloganScreen.kt      # Home Slogans page: welcome-card carousel list (edit / add / delete / restore default)
│   ├── StatsScreen.kt           # Statistics page: record volume, activity-level distribution, food-tolerance distribution
│   ├── MedSettingsScreen.kt     # Med settings page: reminder count, reminder times
│   ├── RecordPanels.kt          # Global record panels: meal / bowel / med / note panels, fullscreen photo viewer
│   ├── RecordListScreen.kt      # Record summary list: year → month → day hierarchy for a record type (opened from Statistics; meal records searchable by food name)
│   ├── MealLogScreen.kt         # Shared components: meal / bowel record cards, export dialog, weekday / activity helpers
│   ├── DesignSystem.kt          # Design system: palette, cards, buttons, badges, section headers, top bar
│   └── Theme.kt                 # Blue color theme (light / dark)
├── data/
│   ├── MealRecord.kt / MealRecordDao.kt     # Meal record entity + meal-type enum (food tags JSON codec)
│   ├── DailySymptom.kt / DailySymptomDao.kt # Bowel/symptom entity + activity score (simplified UCDAI)
│   ├── MedRecord.kt / MedRecordDao.kt       # Medication record entity
│   ├── DailyNote.kt / DailyNoteDao.kt       # Daily note entity (unique per date)
│   ├── FoodTag.kt / FoodTagDao.kt           # Food tag entity + tolerance enum (tolerable / try / intolerant) + sort key
│   ├── RestoreImporter.kt                   # CSV restore: parses this app's own export format
│   └── AppDatabase.kt                       # Room database config (v1, fresh schema, no legacy migrations)
└── util/
    └── PhotoCompressor.kt      # Photo compression (JPEG < 300 KB before storage)
```

## Data Storage

- Records are stored in the local Room database `uc_daily_db` (tables: `meal_records` meals, `daily_symptoms` bowel, `med_records` meds, `daily_notes` notes, `food_tags` food tags; meals / bowel / meds allow multiple entries per day and bowel records carry a time; notes are unique per date)
- Photos are stored in the app-private directory (`getExternalFilesDir`) and are cleaned up automatically on uninstall
- Photos picked from the gallery are compressed (JPEG < 300 KB) and copied into the app-private directory, so they stay viewable until the app is uninstalled
- Preferences (nickname / avatar / theme / font size / home slogans / frequent meds / med reminder times) are stored in SharedPreferences
- Med reminders: the notification uses the system channel `med_reminder` (ongoing, tintable); on-time triggering uses system inexact alarms (AlarmManager, `setAndAllowWhileIdle`, one slot per reminder time, up to 6, no exact-alarm permission needed), re-registered on app launch / reminder-time change / boot complete

## About the Activity Score

Based on the patient-self-reportable parts of the UCDAI (Ulcerative Colitis Disease Activity Index) — used for daily records and calendar coloring:

- Bowel frequency score: ≤4/day = 0, 5–6 = 1, 7–10 = 2, 11–14 = 3, ≥15 = 4
- Blood in stool score: none = 0, slight = 1, obvious = 3, clots = 4
- Total 0–8: 0 = remission (green), 1–3 = mild (yellow), 4–5 = moderate (orange), 6–8 = severe (red)

> This score is for self-monitoring and medical reference only — it does not replace a doctor's diagnosis. The full UCDAI also requires physician assessment (general condition + disease extent).
>
> Note: the "Daily Management" tab provides an independent quick self-assessment (4 questions: bowel frequency / blood in stool / abdominal pain / body temperature, total 0–11) for a fast stage comparison. It uses a different scale from the UCDAI-based score above — do not mix the two.
