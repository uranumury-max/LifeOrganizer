# Local Draft Storage

## Current behavior
The writing editor keeps one active draft on the device. The draft contains:
- Work title
- Short description
- Ordered chapter text entries

The editor restores this content when it opens and writes changes to Android Preferences DataStore after a short idle delay. Chapter entries are encoded as a JSON array so punctuation and line breaks in the text are preserved.

## Boundaries
- This is local device storage, not cloud backup.
- The draft is not yet associated with a signed-in user or a server-side work ID.
- Reinstalling the app or clearing its data removes the local draft.
- There is currently one working draft slot; multiple named drafts and draft management are future work.
- Publishing, conflict resolution and cross-device synchronization are not implemented.

## Next steps
1. Add multiple draft records with stable local IDs.
2. Add explicit save status and recovery handling.
3. Add editor tests for restoring title, description and chapter ordering.
4. Introduce account-aware synchronization only after authentication and backend policies are ready.
