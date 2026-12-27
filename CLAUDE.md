# CLAUDE.md — Syncing-Gallery

A native Android gallery (Kotlin, Jetpack Compose, Material 3), sideloaded for personal use. Each device keeps full local copies of photos and videos and syncs them two ways with a home NAS over WebDAV. Read `HANDOFF.md` for the current status, how sync works, known gaps and pitfalls.

## Operating rules

- **Issue first.** For any new feature or fix, write a GitHub issue from the requirements, wait for approval, and only then implement.
- Commit, push, merge and install only when asked.
- Never uninstall the app from a device without asking: it wipes the NAS settings, the trusted certificate and the database.
- The repo is public. Keep credentials and personal details out of it, and out of issues and logs.

## Versioning

The version is `Major.Minor.Patch` and lives in `version.properties`; the build reads it and the Menu page shows it. Update it as part of the change itself:
- **Minor:** add 1 for every new feature or fix (each issue), and reset Patch to 0.
- **Patch:** add 1 for each later small change that smooths problems in the feature or fix being worked on.
- **Major:** change only when the owner says so.

Documentation-only changes do not change the version.

## Code rules

- The UI (`ui/`) reaches `MediaStore`, Room and the network only through repositories and the sync layer. Sync logic lives in `sync/`.
- All NAS calls go through the `NasClient` interface.
- Before reporting a change done, run `./gradlew assembleDebug testDebugUnitTest`. New sync behaviour needs unit tests.
- Never swallow an error silently in the sync layer: write it to the sync log and show a readable message.
- Commit the Room schema in `app/schemas/` with any entity change.
- Do not add deprecated APIs without a comment saying why.

## Data safety rules

These protect the owner's photos. Do not weaken them without an approved issue that says so.

- Identify files by content, not path. A move or rename never uploads or downloads the file again.
- A deletion never removes its database row: keep a tombstone so it can reach the NAS and other devices.
- A delete on the NAS moves the file to `.trash/`. Never erase a NAS file.
- Never overwrite an existing photo or video, on the device or the NAS.
- A sync that would delete more than 10 files, or more than 10% of the synced library, holds those deletes for confirmation. Only deletes already confirmed in the app are exempt.
- A sync that would move more than 10 files previews them first. Only moves already approved are exempt.
- The first sync with a NAS never deletes.
