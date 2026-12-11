# Security Baseline

Security requirements for Midad before public launch:

- Keep Supabase service-role keys exclusively on trusted server-side infrastructure.
- Use the public/anon key only with correctly configured Row Level Security policies.
- Every user-owned table must enforce ownership and role checks through RLS.
- Validate uploaded file type, size, ownership and storage path.
- Rate-limit account, review, chat, report and publishing actions.
- Provide block, mute, report and moderation workflows.
- Do not trust client-provided XP, ratings, reading completion or leaderboard totals.
- Store only the minimum personal data needed for the service.
- Provide account deletion and a clear privacy policy before production release.
- Never log passwords, access tokens, private messages or secret keys.
- Treat all user-generated text and uploaded files as untrusted input.

This document is a baseline, not a claim that production security has already been implemented.
