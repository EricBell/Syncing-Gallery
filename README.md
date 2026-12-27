# Syncing-Gallery

A native Android gallery (Kotlin, Jetpack Compose, Material 3) that keeps full local copies of photos and videos on each device and syncs them two ways with a home NAS over WebDAV. It is a personal, sideloaded app.

## How sync works

- The NAS is the hub. Each device syncs the folders you choose when the app opens or when you pull to refresh.
- Files are identified by their content, not their path, so moving or renaming a file does not upload or download it again.
- Changes made offline are queued and sent when the NAS is reachable.
- A file deleted through sync is moved to `.trash/` on the NAS, not erased.
- A sync that would delete more than 10 files, or more than 10% of the synced library, holds those deletes until you confirm them. Deletes you already confirmed in the app are not asked about again.
- A sync that would move more than 10 files shows a preview first.
- The first sync with a NAS never deletes anything.

## Features

- **Pictures:** photos grouped by day, with Manage (move, delete), Compare (2 to 4 items side by side) and Share modes.
- **Albums:** create, rename, move and delete albums; sort by name or date created; move items into an album, with Undo.
- **Duplicates:** find likely duplicates by picture, and remove identical copies on the device.
- **Details:** size, date, camera and location information.
- **Name conflicts:** choose what to keep when a device and the NAS have different files under the same name.
- **Recently deleted:** restore from the NAS trash.
- **Check NAS:** upload again any files missing from the NAS that are still on the device.
- **Sync status and log:** progress, Stop and Resume, and a read-only log of what sync did.

## NAS setup

1. Enable WebDAV over HTTPS on the NAS and create a shared folder for the library.
2. In the app, open **Menu > NAS connection** and enter the address, including the shared folder, with your user name and password:

   ```
   https://<nas>:<port>/<share>/
   ```

   On a QNAP the WebDAV HTTPS port may be `5001`; check the NAS's WebDAV settings. Leaving out `<share>` lets **Test connection** succeed while every upload fails with a permission error.
3. Tap **Test connection**. For a self-signed certificate, check the fingerprint shown and trust it. Only that certificate is then accepted. Plain `http://` is off unless you allow it, because the password would travel unencrypted.
4. Open **Menu > Folders to sync** and choose folders. Nothing syncs until you do.

Before adding a second device, check that its folders are laid out like the ones on the NAS. **Select all** on a device with a different layout moves files to match the NAS.

Devices pointed at different shared folders are separate libraries.

To check from a computer that the share is reachable:

```bash
# Prompts for the password. 207 means the share and login work; 401 means the login was refused.
curl -s -o /dev/null -w "%{http_code}\n" -u <user> -X PROPFIND -H "Depth: 0" https://<nas>:<port>/<share>/
```

For a self-signed certificate `curl` also needs `-k`, which skips the certificate check, so use it only on your own network.

## Permissions

| Permission | Why |
|---|---|
| Photos and videos | To show and sync your library. Choose "Allow all"; limited access is not enough for full sync. |
| Photo location | Optional. Keeps GPS information when files are synced. |
| All files access | Optional. Lets deletes and moves from the NAS apply without a prompt for each. |
| Local network (Android 17) | To reach the NAS. |
| Notifications | To show sync progress while the screen is off. |

## Build and install

Needs a JDK (21 is used for development) and an Android SDK with platform 37. Android 10 (API 29) or later is required on the device.

```bash
export JAVA_HOME=<path to JDK> ANDROID_HOME=<path to Android SDK>

./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # unit tests
./gradlew installDebug         # install on the connected device
```

The version is in `version.properties` and is shown on the Menu page. An older version will not install over a newer one.

Updating with the same signing key keeps the app's data. Uninstalling removes the NAS settings, the trusted certificate and the sync database.

## More

- [`CLAUDE.md`](CLAUDE.md): operating, code, data-safety and versioning rules.
- [`HANDOFF.md`](HANDOFF.md): current status, what has been verified, known pitfalls.

## License

[MIT](LICENSE)
