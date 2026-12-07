# UC Daily (溃结日常记录) Privacy Policy

> Version: V1.2.1 (matching the app version)
> Effective date: December 8, 2026
> Package name: com.ucdaily

## 1. Introduction

UC Daily (溃结日常记录, "the App") is a daily logging tool for people living with ulcerative colitis (UC). It helps you record meals, bowel movements, medications, and how you feel each day, for self-monitoring and follow-up visits.

We know that what you log in this app is **highly sensitive personal information** — your health condition, symptoms, and medications. From day one, the App has followed one core principle:

**All of your data stays on your own device. No accounts, no cloud, no network, no collection.**

This policy describes, accurately:

1. What information the App stores on your device, where it is stored, and why;
2. What the App **never does** (no collection, no upload, no sale, no sharing);
3. The rights you have over your data, and how to exercise them (edit, delete, export, restore, uninstall).

The App has no account system and no servers. **The developer cannot access, view, or obtain any data on your device**, and we hold no personal information of yours at all.

## 2. Information We Store on Your Device

Everything below is created by you while using the App (typed in or photographed by you) and is stored **only locally on your device**. It never appears in any network request.

### 2.1 Health records (sensitive personal information)

| Record type | Content stored | Purpose |
| --- | --- | --- |
| Meal records | Meal type (breakfast / lunch / dinner / snack), photos, food tags, text notes | Reviewing "what I ate before the flare", statistics, food-tag reference counts |
| Bowel records | Time, Bristol scale (1–7), blood, mucus, urgency, nocturnal diarrhea, abdominal pain score (0–10) and location, other discomfort | Automatic activity scoring (simplified UCDAI), calendar coloring, statistics |
| Medication records | Medication name, dose, time | Medication tracking and missed-dose reminders |
| Daily notes | One free-text entry per day | Bowel habits, sleep, mood, discomfort |
| Food tolerance list | Food names, tolerance status (tolerable / try / intolerant), ordering | Maintaining your "safe / try / avoid" food lists |
| Activity scores | Auto-computed from bowel records (0–8 points: remission / mild / moderate / severe) | Self-monitoring reference; not a substitute for medical diagnosis |

These records are stored in a local database on your device (Room database `uc_daily_db`).

### 2.2 Photos

1. Meal photos come from the camera or your gallery (up to 9 per record).
2. Photos picked from your gallery are **compressed to JPEG under 300KB** and copied into the app's private directory; your original photos are untouched.
3. Photos are stored only in the **app-private directory** on your device and are automatically deleted when the App is uninstalled, with no residue.

### 2.3 Preferences and settings

Nickname, avatar (generic / male / female), theme, font size, language, home-screen slogan list, frequent-medication shortcut list, and medication reminder count and times. Stored only in a local preferences file on your device; deleted on uninstall.

## 3. What We Never Do

1. **No account system**: no registration, no login, no identity verification, no collection of device identifiers;
2. **No network requests**: the App declares no `INTERNET` permission; except for the Google Play in-app update described in Section 4, every feature works fully offline;
3. **No collection or upload** of any personal information (health records, photos, or preferences);
4. **No sharing, selling, or providing** any of your data to any third party;
5. **No analytics, no ads, no crash reporting, no third-party data SDKs**;
6. **The developer never touches your data**: we have no backend, no servers, and no remote diagnostics, and cannot view any record on your device.
7. **No background self-start without consent**: by default the App performs no self-start or associated launch at all; only after you turn on "Medication reminders" and explicitly consent does the system start the App at your set reminder times, and once after a device reboot to re-register the reminders (see Section 6 for details).

## 4. The Only Exception: In-App Updates on Google Play

Only when the App is installed from Google Play:

1. The in-app update component (Google Play Core) silently checks at startup, and on manual check via "Profile → Settings → App Update", checks for and downloads **new versions of the App itself** through the **Google Play Store service**;
2. This process transfers only the app package — **none of your records, photos, or preferences are transmitted**;
3. Sideloaded (APK) versions do not perform in-app updates and make no network connection at all.

Apart from this, the App has no connection to any network service.

## 5. Permissions

| Permission | Purpose | Required? | If denied |
| --- | --- | --- | --- |
| Camera (CAMERA) | Photograph meals | Optional | You can still pick photos from the gallery |
| Notifications (runtime permission on Android 13+) | Medication reminder notifications (persistent red status-bar icon / app badge) | Optional | No reminder notifications (the home-page bell red dot still works) |
| Boot completed (RECEIVE_BOOT_COMPLETED; system permission, granted automatically at install, no separate consent) | Only re-registers medication reminder alarms after the device reboots when "Medication reminders" is on (you have consented); the App is not started when it is off | Declared by system | — |

Notes:

1. Picking photos uses the **system photo picker** with per-photo authorization; we request no permission to read your gallery and cannot see your other photos;
2. Medication reminders use standard system alarms (`setAndAllowWhileIdle`); **no** exact-alarm or background-activity special permissions are needed.

## 6. Self-Start and Associated Launch

**Scenarios**: the system may start the App without you opening it in exactly two cases:

1. **Medication reminder alarms**: after you turn on "Medication reminders" and explicitly consent, at each reminder time you set (default 08:00 / 14:00 / 20:00, adjustable), the system wakes the App via a standard alarm to check your medication intake and send a reminder notification;
2. **Re-registration after device reboot**: if "Medication reminders" is on when the device reboots, the App is started once after the reboot to re-register the reminder alarms.

**Purpose**: to ensure medication reminders arrive on time and are never missed.

**Rules**:

1. The "Medication reminders" switch is **off by default**; the behavior above happens only after you turn it on in "Settings → Medication Settings" and explicitly consent;
2. Whenever you turn the switch off, all registered reminder alarms, the background service, and reminder notifications are cancelled immediately, and the App no longer starts automatically in the background;
3. Apart from these two cases, the App performs **no other** self-start or associated launch behavior (no process self-restart, no periodic background wake-ups);
4. When the service is reclaimed by the system or the App is closed, it is **not** automatically recreated; reminders are guaranteed independently by the alarm mechanism.

**Necessity**: Android requires apps to use the system alarm mechanism for on-time reminders, which is necessary to implement the on-time medication reminder feature. This behavior is triggered only by the "Medication reminders" feature that you explicitly enabled, and is not used for any other purpose. If you do not use this feature, the App is never started in the background.

**Your control**: you can turn off the "Medication reminders" switch at any time in "Settings → Medication Settings"; once off, the behavior above does not occur.

## 7. You Have Full Control Over Your Data

| Right | How |
| --- | --- |
| Access & edit | Tap any record card on Home → Edit |
| Delete | Tap a record card on Home → Delete (with confirmation) |
| Full export | Profile → Export Records: TXT/CSV by date range and type, to clipboard or file |
| Move devices | Profile → Restore Records: pick a previously exported CSV file (photos must be backed up separately) |
| Complete deletion | Uninstall the App: database, preferences, and photos are all deleted automatically |

## 8. Sharing Data with Your Doctor

"Export Records" is the **only way** your data leaves your device, and it is entirely your decision (copy to clipboard, save a file, or send it to your doctor).

Please note that exported TXT/CSV files contain sensitive health information such as blood, abdominal pain, and medications:

1. Before copying into another app, make sure the recipient is someone you trust (e.g. your treating physician);
2. When sending via chat apps, be careful about the recipient's account;
3. Delete exported files you no longer need.

## 9. System Backups

The App allows Android system backups. If your device has system-level backup enabled (e.g. vendor cloud backup, `adb backup`) and its policy includes app data, the App's data (database, photos, preferences) **may** be included in backups you configure yourself. This is behavior of the device system, determined by your device and its settings; the App does not initiate it. If you do not want app data in system backups, please review the relevant backup options in your device settings.

To move your data to a new device, we recommend the built-in Export / Restore feature first.

## 10. Protection of Minors

The App is not directed at children under 14. Minors (14 and older) should use the App only with parental consent and guidance; their data is likewise stored only on their own device, and parents/guardians can manage or delete it, for example by uninstalling the App.

## 11. Medical Disclaimer

1. Activity scores (simplified UCDAI) and the daily-management handbook content are for self-monitoring and reference only, and **cannot** replace medical diagnosis, treatment, or follow-up;
2. If your condition worsens or you experience persistent rectal bleeding, fever, or similar symptoms, seek medical attention immediately;
3. Always follow your physician's instructions for medication; do not adjust doses or stop medication on your own.

## 12. Updates to This Policy

1. This policy is updated together with app releases; material changes will be announced on the app's "About" page and in the release notes.
2. Current version: V1.2.1, effective December 8, 2026.

## 13. Contact Us

1. Project repositories:
   - GitHub: [github.com/hualayn/uc-daily](https://github.com/hualayn/uc-daily)
   - GitCode: [gitcode.com/hualayn/uc-daily](https://gitcode.com/hualayn/uc-daily)
2. Questions or suggestions are welcome via the issue tracker of either repository.
