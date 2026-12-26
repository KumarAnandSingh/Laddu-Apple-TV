# Try Laddu Apple TV without replacing Home

Use an Android TV or Google TV device that advertises Leanback and runs Android 8.0 (API 26) or newer. Install only on hardware you own or manage with permission. A TV with a different operating system cannot run this APK.

## One-click setup after authorization

1. On a trusted computer install [Android SDK Platform Tools](https://developer.android.com/tools/releases/platform-tools). Put the platform-tools directory on PATH. The installers use your existing `adb`. They never download or enable debugging tools.
2. Confirm that you can open system Settings independently and note the current Home app. Leave the original launcher enabled. If you prefer to avoid developer options, skip to manual installation.
3. Connect the intended TV using a supported debugging method. You must enable debugging and approve the computer on the TV yourself. For wireless debugging use a trusted network, follow the TV's pairing screen and [Google's ADB guide](https://developer.android.com/tools/adb), and use the separate connection port after pairing. Never publish pairing codes or expose ADB to the internet. If your manufacturer blocks debugging, use the manual option where allowed.
4. Run `adb devices`. Check that the only row marked `device` is the intended TV. Disconnect other targets. Stop any playback before starting the installer.
5. From the project's GitHub Releases page download **Laddu-Apple-TV-Setup.zip** for v1.0.0. Compare its SHA-256 against the separately published SHA256SUMS before running scripts. On macOS use `shasum -a 256 Laddu-Apple-TV-Setup.zip`, on Linux use `sha256sum Laddu-Apple-TV-Setup.zip`, and in PowerShell use `Get-FileHash Laddu-Apple-TV-Setup.zip -Algorithm SHA256`.
6. Extract the **entire** folder. Double-click **Install.command** on macOS or **Install.cmd** on Windows. On Linux run `bash ./install.sh` in the extracted folder. Approve any installation prompts on the TV. If local software policies block scripts, use manual installation instead of weakening those policies.
7. Look for the clock and dock. Press Left or Right to focus an app and OK to open it. Leave Laddu Apple TV untouched for 20 seconds to see the gallery without controls. The first D-pad press restores the dock. Your TV controls system screensaver and sleep timing.
8. Disconnect the debugging session and return debugging permissions to their previous state. On a shared computer revoke its authorization if appropriate.

The click installs or updates only `org.laddu.appletv` using `adb install -r` and opens its standard launcher activity. It does not change defaults, hide packages, remap buttons, or configure the screensaver. Some TVs ask which Home to use. Choose your usual Home or **Just once** while testing.

## Command-line and source checkout

With a single authorized TV run `bash ./install.sh` or `.\\install.ps1` from the project root. To target one of several devices, pass the exact serial from `adb devices` as the first argument on Bash or via `-Serial` on PowerShell.

- A sibling APK and SHA256SUMS take precedence and allow offline installation. An incomplete pair fails closed.
- In a Git clone the installer uses the GitHub origin and fetches the matching v1.0.0 assets over HTTPS. Bash needs curl and sha256sum or shasum. A source ZIP has no origin. Supply the official GitHub owner and project as `bash ./install.sh "" OWNER/REPO` or `.\\install.ps1 -Repo OWNER/REPO`.
- Both scripts compare the APK against SHA256SUMS and a pinned digest. If [apksigner](https://developer.android.com/tools/apksigner) is on PATH, they also verify its signature and compare the signer. Use a trusted copy of the scripts. A compromised archive can replace its own checks.

## Manual installation

Download **Laddu-Apple-TV.apk** and **SHA256SUMS** from the same release. Use the hash commands above with the APK filename and compare to the release and trusted installer pin. To verify independently run `apksigner verify --print-certs Laddu-Apple-TV.apk`. The expected signer SHA-256 is `3ca2db456d1a165475623022f1a7bb194a751a83c3a5565f2d738b5625e3df1d`.

Transfer the APK to the TV using a supported method such as USB storage. Open it in a trusted file manager and follow system prompts. If necessary, allow installs only for that source and restore the prior permission afterward. Launch Laddu Apple TV from Apps. Alternatively use these commands with one authorized TV connected.

```sh
adb install -r Laddu-Apple-TV.apk
adb shell am start -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER -n org.laddu.appletv/.MainActivity
```

## Troubleshooting and recovery

- **Offline or unauthorized** — confirm the TV's approval screen and reconnect. Do not proceed until the intended serial appears as a device.
- **Checksum or signing failure** — stop. Download a clean matching release. A separately signed local build cannot update the official build in place.
- **Home still opens the stock UI** — expected. Launch Laddu Apple TV as an app. Only select it permanently if the TV explicitly offers a Home app chooser and you have confirmed recovery access. Some brands lock Home.
- **Missing apps** — only visible launchable activities appear. System services, restricted profiles and vendor-hidden apps may be absent. Try the stock app list.
- **Return to stock** — press Home and choose the original launcher. If you manually selected Laddu Apple TV as default, open system Settings independently and restore the previous Home under Apps → Default apps → Home app, or clear Laddu Apple TV's defaults. Labels vary. Confirm the stock launcher is working.
- **Remove** — use Settings → Apps → Laddu Apple TV → Uninstall. If the UI is inaccessible and an authorized computer remains connected, confirm the target serial, ensure the original Home is enabled and use `adb -s SERIAL uninstall org.laddu.appletv`. This deletes Laddu Apple TV's local data. Never remove the stock launcher.
- **Earlier build** — Android can reject downgrades. Restore stock Home first, uninstall only Laddu Apple TV if you accept its data loss, then install an independently verified older release if one exists. There is no automatic data-preserving downgrade.
