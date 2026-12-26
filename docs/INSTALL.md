# Try Laddu TV without replacing Home

Use an Android TV or Google TV device that advertises Leanback and runs Android 8.0 (API 26) or newer. Install only on hardware you own or manage with permission. A TV with a different operating system cannot run this APK.

**Preview update** — this beta updates the public 1.0.0 package. Keep the previous launcher enabled. Downgrading can require uninstalling the beta, which erases imported copies and preferences. Keep your original pictures separately.

Hold OK on a dock tile to choose its banner. Press Up to personalize or Down for guest mode. The first press wakes the controls if hidden. Gallery → Photos displays imported copies. The system picker may be missing on some Android TV models.

## One-click setup after authorization

1. On a trusted computer install [Android SDK Platform Tools](https://developer.android.com/tools/releases/platform-tools). Put the platform-tools directory on PATH. The installers use your existing `adb`. They never download or enable debugging tools.
2. Confirm that you can open system Settings independently and note the current Home app. Leave the original launcher enabled. If you prefer to avoid developer options, skip to manual installation.
3. [Connect your TV](#connect-your-tv). You must enable debugging and approve the computer on the TV yourself. For wireless debugging use a trusted network, follow the TV's pairing screen and [Google's ADB guide](https://developer.android.com/tools/adb), and use the separate connection port after pairing. Never publish pairing codes or expose ADB to the internet. If your manufacturer blocks debugging, use the manual option where allowed.
4. Run `adb devices`. Check that the only row marked `device` is the intended TV. Disconnect other targets. Stop any playback before starting the installer.
5. From the [v1.1.0-beta1 release](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/tag/v1.1.0-beta1) download **Laddu-Apple-TV-Setup.zip** for v1.1.0-beta1. Compare its SHA-256 against the separately published SHA256SUMS before running scripts. On macOS use `shasum -a 256 Laddu-Apple-TV-Setup.zip`, on Linux use `sha256sum Laddu-Apple-TV-Setup.zip`, and in PowerShell use `Get-FileHash Laddu-Apple-TV-Setup.zip -Algorithm SHA256`.
6. Extract the **entire** folder. Double-click **Install.command** on macOS or **Install.cmd** on Windows. On Linux run `bash ./install.sh` in the extracted folder. Approve any installation prompts on the TV. If local software policies block scripts, use manual installation instead of weakening those policies.
7. Look for the clock and dock. Press Left or Right to focus an app and OK to open it. Leave Laddu TV untouched for 20 seconds to see the gallery without controls. The first D-pad press restores the dock. Your TV controls system screensaver and sleep timing.
8. Disconnect the debugging session and return debugging permissions to their previous state. On a shared computer revoke its authorization if appropriate.

The click installs or updates only `org.laddu.appletv` using `adb install -r` and opens its standard launcher activity. It does not change defaults, hide packages, remap buttons, or configure the screensaver. Some TVs ask which Home to use. Choose your usual Home or **Just once** while testing.

## Connect your TV

1. Extract Platform Tools and run `adb version` in a terminal. If the command is missing, add the extracted platform-tools folder to PATH and reopen the terminal. Run setup from that terminal if your desktop cannot find ADB.
2. On many TVs, open **Settings → System or Device Preferences → About** and press OK seven times on **Android TV OS build** or **Build** to reveal Developer options. Menu names vary. Use [manual installation](#manual-installation) if you prefer to leave developer settings alone.
3. Return to **System** or **Device Preferences → Developer options**. Note the current settings so you can restore them. Choose **one** method below. The AI agent cannot accept a pairing or trust prompt for you.

### Wireless debugging with a pairing code

1. Connect the TV and computer to the same trusted local network. Open **Developer options → Wireless debugging**, turn it on and select **Pair device with pairing code**.
2. On the computer run `adb pair TV_IP:PAIR_PORT`, replacing both values with the address and port displayed in that dialog. Enter the code at the terminal prompt. Keep it out of chat and screenshots.
3. Run `adb devices`. If the TV has not connected automatically, return to the main **Wireless debugging** screen. Use its **IP address and port** in `adb connect TV_IP:CONNECT_PORT`. The connection port can differ from the temporary pairing port.

### Older TVs with manufacturer-supported network debugging

Some TVs lack the pairing menu. Check the manufacturer's instructions for your model. Only proceed if the vendor explicitly supports ADB over the network. A USB debugging toggle alone does not guarantee network access.

- Look under **Settings → Network & Internet → connected Wi-Fi network or Ethernet** or **About → Status → IP address**. Use the TV’s local address, not the router gateway or your public IP.
- On the same trusted network, enable the vendor’s documented debugging setting. Run `adb connect TV_IP:PORT` with the port shown on the TV or specified by the manufacturer. Do not assume port 5555. Approve the computer on the TV if prompted.
- Never forward ADB ports or use a shared public network. If the vendor does not document support, use the [manual APK method](#manual-installation).

### USB debugging with a data cable

1. Check that the TV supports a wired ADB connection and identify its designated device or service port from the manual. A USB port for flash drives alone is insufficient. Never connect two host ports with a USB-A to USB-A cable.
2. Enable **Developer options → USB debugging**. Connect the computer using the manufacturer-supported data cable. No IP address or Wi-Fi pairing is required.
3. When **Allow USB debugging?** appears on the TV, approve only the trusted computer you just connected. Avoid permanent approval on shared computers. If no device appears, check the cable, port and any required [Windows USB driver](https://developer.android.com/studio/run/oem-usb).

### Confirm the connection and finish

Run `adb devices`. The only entry below the heading should be your TV with status `device`. For `unauthorized`, check the TV for a trust prompt. For `offline`, reconnect and check the current address and port. Stop if multiple devices appear.

Return to the [agent instructions](../README.md#install-with-claude-code-or-codex), [terminal command](../README.md#one-command-in-a-terminal) or [ZIP setup step 4](#one-click-setup-after-authorization). After installation, disconnect the cable or run `adb disconnect TV_IP:CONNECT_PORT` with the actual network endpoint. Restore the previous debugging settings and forget the paired computer if you no longer need it.

## Command-line and source checkout

With a single authorized TV run `bash ./install.sh` or `.\install.ps1` from the project root. To target one of several devices, pass the exact serial from `adb devices` as the first argument on Bash or via `-Serial` on PowerShell.

- A sibling APK and SHA256SUMS take precedence and allow offline installation. An incomplete pair fails closed.
- In a Git clone the installer uses the GitHub origin and fetches the matching v1.1.0-beta1 assets over HTTPS. Bash needs curl and sha256sum or shasum. A source ZIP has no origin. Supply the official GitHub owner and project as `bash ./install.sh "" KumarAnandSingh/Laddu-Apple-TV` or `.\install.ps1 -Repo KumarAnandSingh/Laddu-Apple-TV`.
- Both scripts compare the APK against SHA256SUMS and a pinned digest. If [apksigner](https://developer.android.com/tools/apksigner) is on PATH, they also verify its signature and compare the signer. Use a trusted copy of the scripts. A compromised archive can replace its own checks.

## Manual installation

Download **Laddu-Apple-TV.apk** and **SHA256SUMS** from the same release. Use the hash commands above with the APK filename and compare to the release and trusted installer pin. To verify independently run `apksigner verify --print-certs Laddu-Apple-TV.apk`. The expected signer SHA-256 is `3ca2db456d1a165475623022f1a7bb194a751a83c3a5565f2d738b5625e3df1d`.

Transfer the APK to the TV using a supported method such as USB storage. Open it in a trusted file manager and follow system prompts. If necessary, allow installs only for that source and restore the prior permission afterward. Launch Laddu TV from Apps. Alternatively use these commands with one authorized TV connected.

```sh
adb install -r Laddu-Apple-TV.apk
adb shell am start -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER -n org.laddu.appletv/.MainActivity
```

## Troubleshooting and recovery

- **Offline or unauthorized** — confirm the TV's approval screen and reconnect. Do not proceed until the intended serial appears as a device.
- **Checksum or signing failure** — stop. Download a clean matching release. A separately signed local build cannot update the official build in place.
- **Home still opens the stock UI** — expected. Launch Laddu TV as an app. Only select it permanently if the TV explicitly offers a Home app chooser and you have confirmed recovery access. Some brands lock Home.
- **Missing apps** — only visible launchable activities appear. System services, restricted profiles and vendor-hidden apps may be absent. Try the stock app list.
- **Return to stock** — press Home and choose the original launcher. If you manually selected Laddu TV as default, open system Settings independently and restore the previous Home under Apps → Default apps → Home app, or clear Laddu TV's defaults. Labels vary. Confirm the stock launcher is working.
- **Remove** — use Settings → Apps → Laddu TV → Uninstall. If the UI is inaccessible and an authorized computer remains connected, confirm the target serial, ensure the original Home is enabled and use `adb -s SERIAL uninstall org.laddu.appletv`. This deletes Laddu TV's local data. Never remove the stock launcher.
- **Earlier build** — Android can reject downgrades. Restore stock Home first, uninstall only Laddu TV if you accept its data loss, then install an independently verified older release if one exists. There is no automatic data-preserving downgrade.
