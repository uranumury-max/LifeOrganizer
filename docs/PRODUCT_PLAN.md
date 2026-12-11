# Midad — Product Plan

**Product:** مِداد (Midad)  
**Developer credit:** برمجة وتطوير: كرم محمد الشيخ

## Product purpose
Midad is an Arabic-first literary community connecting readers and writers. Writers publish structured works and chapters; readers discover, read, save, review and discuss them.

## Product principles
1. Reading comfort comes before decorative effects.
2. Arabic RTL layout and typography are first-class requirements.
3. User-generated content needs reporting, blocking, moderation and clear community rules.
4. XP and rankings must reward meaningful activity, not spam or automated engagement.
5. Offline reading must clearly distinguish downloaded content from content that still needs a network connection.
6. No secret keys or service-role credentials may be committed to the Android app or repository.

## MVP scope
- Account registration and profile
- Explore and search published works
- Work details and chapter reader
- Writer workspace with drafts and chapters
- Ratings and reviews with abuse controls
- Bookmarks and reading progress
- Basic work communities and moderated text discussion
- Server-authoritative XP and badges
- Offline cache for downloaded reading content

## Later releases
- Writer-recorded chapter audio
- Scheduled reading events and reminders
- Synchronized group reading
- Live voice rooms
- Advanced recommendation system

## Technical direction
- Native Android: Kotlin + Jetpack Compose
- Backend: Supabase Auth, Postgres, Storage and Realtime
- Push notifications: Firebase Cloud Messaging
- CI: GitHub Actions
- Local persistence: Room and DataStore (to be introduced with offline reading)

## Current implementation status
The current Android screen is a UI prototype. Sample books, communities and leaderboard entries are local demonstration data. They are not live user content and are not connected to Supabase yet.
