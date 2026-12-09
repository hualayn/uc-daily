# UC Daily (溃结日常记录) Privacy Policy

> Version: V1.2.3 (matching the app version)
> Effective date: December 9, 2026
> Package name: com.ucdaily

## 1. Developer Information

This app is developed and operated by Shanghai Xiaodian Network Technology Co., Ltd.

Shanghai Xiaodian Network Technology Co., Ltd. is a capable network technology company currently growing rapidly. Its business covers multiple fields including technology services and development, software development, information system integration, industrial internet data services, and digital content production, and also extends to enterprise management consulting and the sale of software and hardware, with combined service capability from technology implementation to digital operations. As a relatively young technology company, Xiaodian Network operates with a lightweight team, committed to providing customers with comprehensive solutions covering technology consulting, system integration, and digital content.

## 2. Our Core Principle

UC Daily is a local record-keeping tool for people living with ulcerative colitis (UC). Your data stays entirely on your own device: no account, no cloud, no uploads, no collection of personal information. The developer has no backend and no server, and cannot access any data on your device.

## 3. Information We Store on Your Device (all of it entered or taken by you; stored locally only)

1) Health records (sensitive personal information): meal records (meal type, photos, food tags, notes), bowel records (time, Bristol stool form, blood in stool, mucus, abdominal pain scores, etc.), medication records (name, dose, time), daily notes, the food tolerance list, and the activity score calculated automatically from your bowel records; all stored in the local database (Room, uc_daily_db).
2) Photos: photos taken with the camera or picked from your gallery are compressed and copied into the app's private directory; they stay on this device only and are removed automatically when you uninstall the app.
3) Preferences: nickname, avatar, theme, font size, language, home slogans, common medications and doses, reminder times and reminder count — stored in a local preferences file.

## 3. What We Never Do

1) No account system: no sign-up, no sign-in, no device identifiers collected;
2) No network requests other than the in-app update check of the Google Play build (this app does not hold the INTERNET permission);
3) We do not collect, upload, share or sell any of your personal information;
4) No ads, no analytics, no crash reporting, no third-party data SDKs.

## 4. Permissions (all optional; declining does not affect core use)

1) Camera: requested only when you tap the take-photo button, to capture meal photos;
2) Notification (a runtime permission on Android 13 and above): requested only after your consent, used for medication reminder notifications and the app badge;
3) Photo picking: uses the system photo picker and is granted one photo at a time; we never read the rest of your gallery;
4) Boot completed: only if you have turned on medication reminders, the app re-registers its reminder alarms after a device restart (a system permission that needs no separate consent).

## 6. Auto-Start and Related Start-Up

There are only two background start-up scenarios, and both require you to first enable and consent to medication reminders in Profile → Med Settings (the switch is off by default): (1) at each reminder time you set, the system alarm wakes the app to check your doses and send a reminder notification; (2) the app starts once after a device reboot to re-register the reminder alarms. Turning the switch off stops all of the above immediately. Apart from these two cases, the app never auto-starts or starts in the background in any other way.

## 7. Control Over Your Data

You can view, edit and delete any record at any time inside the app; Profile → Export Records exports TXT / CSV by date range and type; Profile → Restore Records imports a CSV file you exported earlier; uninstalling the app permanently deletes the database, the preferences and the photos.

## 8. System Backup and Minors

This app allows Android system backups; whether app data is included is decided by your device and its backup policy, not initiated by the app. The app is not directed at children under 14 years of age.

## 9. Medical Disclaimer

The activity score (simplified UCDAI) and the daily management guide are for self-monitoring and reference only; they do not replace diagnosis, treatment or follow-up by a doctor. Always follow your doctor's instructions regarding medication.

## 10. Policy Updates and Contact

This policy is updated together with app releases. Developer: Shanghai Xiaodian Network Technology Co., Ltd. Project repositories: GitHub github.com/hualayn/uc-daily and GitCode gitcode.com/hualayn/uc-daily — please open an Issue there if you have any questions.
