# Midad Architecture

## Android app
The Android client is a native Kotlin application using Jetpack Compose and Material 3. The current MainActivity is intentionally a first UI prototype.

Planned package boundaries as the project grows:
- core/design: colors, typography, reusable components
- core/navigation: app destinations and navigation
- core/model: domain models
- core/data: repositories and data sources
- feature/read: discovery, work details, chapter reader
- feature/write: drafts, editor and publishing
- feature/explore: categories and search
- feature/community: discussions and membership
- feature/profile: public profiles and preferences
- feature/leaderboard: ranks, XP and badges

## Backend
Supabase is planned for:
- Auth: identity and sessions
- Postgres: profiles, works, chapters, reviews and communities
- Storage: covers and optional audio
- Realtime: community discussion updates

All user-facing database access must be protected by Row Level Security. Privileged operations belong on trusted server-side functions, never in the Android client.

## Offline reading
Room is planned for downloaded works, chapter content and reading position. A download should be explicit and removable by the user. Sync must handle changed or deleted published content safely.

## Current limitations
The reading, discovery, community and leaderboard screens currently show honest empty states; they do not contain fabricated books, profiles or activity. The writing screen stores a single working draft locally with Preferences DataStore. Authentication, cloud sync, publishing, realtime chat, offline book downloads and audio are not implemented yet.
