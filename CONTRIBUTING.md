# Contributing to Midad

Thank you for your interest in مِداد.

## Before contributing
- Open an issue to discuss substantial changes.
- Keep the first release focused on the MVP.
- Preserve Arabic-first UX and correct right-to-left layout.
- Do not commit credentials, private user data, generated secrets or signing keys.

## Pull requests
- Describe the user problem being solved.
- Keep each pull request focused.
- Include screenshots for meaningful UI changes.
- Explain database and security implications for backend changes.
- Confirm the Android CI workflow passes.

## Code conventions
- Kotlin official style.
- Prefer small composables with clear responsibilities.
- Keep UI state separate from backend and persistence logic as the app grows.
- Never trust client-calculated permissions, XP totals or moderation outcomes.
