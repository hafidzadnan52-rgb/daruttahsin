# Daruttahsin — Aplikasi Tahfizh (Android)

Native Android rewrite of the **Daruttahsin** Tahfizh Al-Qur'an management web/PWA application, built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Room**, and **OkHttp**.

## Core Features

- **Role-Based Authentication & Wali Registration**: Login as Ustadz (Admin) or Wali Murid, self-registration linking existing or new santri, and session persistence.
- **Dashboards (Ustadz & Wali Murid)**: Live Indonesian & Hijri date/clock (`IslamicCalendar`), auto-advancing banner carousel, target progress evaluation (daily, weekly, monthly, and murajaah), 114-surah Qur'an progress tracking (Juz 30 → Juz 1), achievement badges, and active payment reminders.
- **Santri, Learning Input & Attendance**: Manage santri rosters and targets (bulk & individual), record Ziyadah/Murajaah/Tilawah/Tahsin/Materi sessions (single or batch), record/play voice notes (`MediaRecorder`/`MediaPlayer`), and mark attendance (`Hadir`/`Izin`/`Sakit`/`Alpa`) with automatic Alfa calculation on missed schedule days.
- **AI Assistant & Reporting**: Offline/local student evaluation generator, OpenRouter AI integration (configurable API key & model), Class Radar, Leaderboard, Student Detail Recap, and native Android `PdfDocument` PDF export/sharing.
- **Community, Billing & Schedules**: Photo Announcements & Gallery (`PickVisualMedia` + `TakePicture`), Forum Chat, SPP/Infaq billing reminders & payment proof verification, Belajar panel (Tajwid, Makharijul Huruf, Fiqih Shalat), Study Reminders with `AlarmManager` + local notifications, Interactive Attendance Calendar, WhatsApp report deep-linking, Guides, and Account/Photo management.

## Tech Stack

- **UI**: Jetpack Compose + Material Design 3 + Custom Bundled Fonts (`Outfit`, `DM Sans`, `IBM Plex Mono`, `Amiri`)
- **Local Persistence**: Room Database (`AppDatabase`) + `SharedPreferences`
- **Cloud Sync & External APIs**: Firebase Realtime Database REST sync (`RemoteSyncService`) + OpenRouter Chat Completions API
- **Build**: Gradle Kotlin DSL, AGP 9.1.1 (built-in Kotlin), KSP 2.3.6
