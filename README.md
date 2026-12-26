# Laddu TV

**A home screen for the people who live here.** Pick a painting for quiet evenings, show a family photo, or leave a greeting for someone coming home.

[**Try the remote in your browser**](https://kumaranandsingh.github.io/Laddu-Apple-TV/demo/) · [Previous release](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/tag/v1.0.0)

**1.1.0-beta1** is an opt-in Android TV preview. Physical testing is pending. The app now appears as Laddu TV. It updates the same public package as Laddu Apple TV 1.0.0 and keeps its existing repository URL. No Apple affiliation or tvOS support.

[**Download setup**](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.1.0-beta1/Laddu-Apple-TV-Setup.zip) · [Signed APK](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.1.0-beta1/Laddu-Apple-TV.apk) · [Checksums](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.1.0-beta1/SHA256SUMS)

[**Watch the 56-second tour**](https://kumaranandsingh.github.io/Laddu-Apple-TV/) · [**Watch the 28-second vertical reel**](https://kumaranandsingh.github.io/Laddu-Apple-TV/?film=reel)

[Full feature list](#full-feature-list) · [Install without an agent](#one-command-in-a-terminal) · [Recovery](docs/INSTALL.md#troubleshooting-and-recovery)

## Before you install

**Using a USB drive to open the [APK manually](docs/INSTALL.md#manual-installation)?** Skip Developer options, debugging and IP lookup. The TV may ask you to allow installation from your file manager.

**Using Claude Code, Codex, the terminal or the setup ZIP?** Install [Android Platform Tools](https://developer.android.com/tools/releases/platform-tools) on your computer. On the TV, open **Settings → System or Device Preferences → About**. Press OK seven times on **Android TV OS build** or **Build** to reveal **Developer options**. Menu names vary. Choose one supported connection.

| Connection | What to enable on the TV | Do I need the TV’s IP? |
| --- | --- | --- |
| Wi-Fi pairing | Wireless debugging → Pair device with pairing code | Yes. Use the IP and ports displayed on the TV. |
| Older TV with network ADB | Only the network debugging option documented by the manufacturer | Yes. Check Settings → Network & Internet → active connection. |
| USB data cable | USB debugging, then approve your computer on the TV | No. The TV must support a USB debugging connection. |

[Follow the connection steps](docs/INSTALL.md#connect-your-tv). Run `adb devices` on the computer. Continue only when your intended TV is the sole entry and shows `device`. Keep your usual Home enabled and restore your previous debugging settings afterward.

## Install with Claude Code or Codex

**One prompt after TV authorization.** Use a local agent on the computer connected to your TV. You need Git, [Android Platform Tools and one authorized TV](docs/INSTALL.md#connect-your-tv) running Android TV or Google TV 8.0+ with Leanback. Pause playback first. Review any tool approvals and accept TV prompts yourself. A cloud workspace cannot normally reach your TV.

Paste this into either agent, even if you have not downloaded the project.

```text
Install Laddu TV v1.1.0-beta1 on my one authorized Android TV and open it.
Clone branch preview/laddu-tv-1.1 from https://github.com/KumarAnandSingh/Laddu-Apple-TV.git into a fresh folder.
Review and follow .agents/skills/install-laddu/SKILL.md in that checkout.
Stop if the target is unclear or verification fails. Keep my existing Home,
apps, settings, wallpaper and remote mappings intact. Report the result.
```

**Already in a full clone?** Open the repository root in a local session. Run [`/install-laddu`](.claude/skills/install-laddu/SKILL.md) in Claude Code or [`$install-laddu`](.agents/skills/install-laddu/SKILL.md) in a skills-enabled Codex client. If discovery is unavailable, ask the agent to follow the linked file for installation. The agent uses the same release installer as the terminal instructions.

## One command in a terminal

With the prerequisites above, run from a directory without an existing Laddu-Apple-TV folder. These commands download a checkout and run its installer. Review [Bash](install.sh) or [PowerShell](install.ps1) first. The sparse checkout includes only root files. Use a regular clone for the agent shortcuts.

**macOS or Linux** with Bash, curl and shasum or sha256sum

```bash
git clone --branch preview/laddu-tv-1.1 --depth 1 --sparse https://github.com/KumarAnandSingh/Laddu-Apple-TV.git && bash ./Laddu-Apple-TV/install.sh
```

**Windows PowerShell**

```powershell
git clone --branch preview/laddu-tv-1.1 --depth 1 --sparse https://github.com/KumarAnandSingh/Laddu-Apple-TV.git
if ($LASTEXITCODE -eq 0) { .\Laddu-Apple-TV\install.ps1 }
```

The installer checks Android and Leanback support, downloads the release APK, verifies its SHA-256 against the release and a pinned value, then installs or updates only `org.laddu.appletv` and opens it. With `apksigner` available it also checks the signing certificate. If blocked, use the [manual APK route](docs/INSTALL.md#manual-installation). Keep your usual Home enabled. Restore prior debugging settings afterward.

**Verification boundary** — the Bash download and verification path was exercised with the real APK and simulated ADB responses. Agent execution, Windows installation and physical operation of the public release remain unverified.

## Full feature list

| Public v1.1.0-beta1 | What you get |
| --- | --- |
| App discovery | Finds visible TV and standard launcher apps, prefers TV entries, removes duplicate packages and sorts by localized name. Refreshes when the launcher resumes. |
| Dock | One horizontal row with installed icons, app labels and a larger selected title. The label remains if an icon fails to load. |
| Custom banners | Hold OK on a tile. Choose one of eight paintings, Automatic or Plain. Changes apply only to this dock. The installed app keeps its own icon. |
| Remote controls | Left and Right move focus. OK opens the selected app. Navigation stops at the row ends. An unavailable app triggers a message and a refresh. |
| Focus | The tile grows 16% with a spring-like bounce and a white outline. The row scrolls to keep it visible. The selection is retained during refresh if available, without saving it across restarts. |
| Screen layout | Recalculates spacing and scale when the view changes size. The layout allows 2–9 visible slots and leaves space at the edges. |
| Time | Clock follows the system’s 12/24-hour preference. Date shows weekday, month and day. |
| Personalize | Press Up with the dock visible. Enter a home greeting, choose a gallery, import a photo or set birthdays. A blank greeting clears it. |
| Guest mode | Press Down for art without your photos, greeting or celebrations. Press Up and confirm to restore them. This is a display preference, not a PIN lock. |
| Local gallery | 24 paintings, 8 destinations, 12 festival scenes and 11 devotional images. On cold starts, the selected collection avoids images used at startup in the last seven days when possible. The least recent returns when exhausted. Ordinary rotation can repeat. |
| Auto | Local time 05:00–09:00 and 18:00–21:00 shows devotional art. Outside those hours Auto shows Christmas on Dec 25, Holi on Mar 23, Ganesh Chaturthi on Sep 4 and Diwali on Oct 29 (the last three for 2027 only), otherwise art and places. Manual galleries override the schedule. |
| My photos | Import up to 24 pictures one at a time through a compatible system picker. Choose Photos to display the resized local copies. Empty albums display art. Remove all copies in Personalize. |
| Birthdays | Add names and dates. The nearest birthday appears up to three days ahead, shared dates celebrate together, and the day brings cake, balloons and poppers. February 29 appears in leap years. |
| New Year | Dec 31 timer, full screen from 23:55 and 30 seconds of silent fireworks at local midnight. Back dismisses the takeover. Turn off celebrations in Personalize. Laddu TV must be visible. It never interrupts another app or wakes the TV. |
| Transitions | Images load off the UI thread. The previous painting stays visible during loading and a 950 ms crossfade. Rotation runs about once a minute while active and pauses when the app leaves the foreground. |
| Idle display | After 20 seconds the clock and dock fade out. Rotation pauses for 65 seconds, then the minute timer restarts. Android controls sleep and the system screensaver. |
| Wake | The first D-pad, Enter, Back, gamepad button or touch wakes the controls without activating the selected app. |
| Privacy | No account, ads, analytics, network permission or requested Android permissions. Icons and artwork are loaded locally. |
| Home and recovery | Opens as a regular app and can appear as a Home choice where supported. No automatic default switch, button remapping, boot service or system wallpaper change. [Restore the previous Home](docs/INSTALL.md#troubleshooting-and-recovery). |

## Inside the public app

Eight of the 55 bundled images are shown below. The [browser preview](https://kumaranandsingh.github.io/Laddu-Apple-TV/demo/) demonstrates the dock, idle art and a temporary photo in your tab. The films show the original edition. Its movie-poster banners, spoken greetings, soundtrack and recorded fireworks are not bundled.

| Starry Night | The Great Wave | Padmapani | Water Lilies |
| --- | --- | --- | --- |
| ![Starry Night](app/src/main/assets/gallery/01.jpg) | ![The Great Wave](app/src/main/assets/gallery/02.jpg) | ![Padmapani](app/src/main/assets/gallery/03.jpg) | ![Water Lilies](app/src/main/assets/gallery/04.jpg) |
| **Travelers Among Mountains and Streams** | **The Ninth Wave** | **Sierra Nevada** | **Café Terrace at Night** |
| ![Travelers Among Mountains and Streams](app/src/main/assets/gallery/05.jpg) | ![The Ninth Wave](app/src/main/assets/gallery/06.jpg) | ![Sierra Nevada](app/src/main/assets/gallery/07.jpg) | ![Café Terrace at Night](app/src/main/assets/gallery/08.jpg) |

## Try it without replacing Home

**Experimental 1.1.0-beta1** · Built for Android TV and Google TV, Android 8.0 or newer. Physical TV validation is pending. Keep your original launcher enabled and confirm you can reach Settings independently.

**Which download do I need?**

- **TV and USB drive** — follow the [manual APK guide](docs/INSTALL.md#manual-installation). No debugging required.
- **Computer with Android Debug Bridge (ADB)** — download the [setup ZIP](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.1.0-beta1/Laddu-Apple-TV-Setup.zip). The one-click step starts after you authorize the TV connection. GitHub’s source archives are for development.

1. **Prepare once.** Install [Android Platform Tools](https://developer.android.com/tools/releases/platform-tools), [connect and authorize your computer](docs/INSTALL.md#connect-your-tv), and check that only your intended TV shows as connected in `adb devices`. Pause playback.
2. **Run setup.** Check the ZIP against the release checksum, extract everything and double-click **Install.command** on macOS or **Install.cmd** on Windows. Linux users can run `bash ./install.sh`. Setup checks the target and APK, installs Laddu TV and opens it. The TV may ask for approval. Restore debugging to your preferred state afterward.
3. **Try the dock.** Move left or right and press OK. To leave, press Home and select your usual launcher if prompted. Laddu TV never selects itself as the default.

No computer or scripts blocked? Transfer the signed APK to your TV, verify it and open it with a trusted file manager. You may need to approve that install source manually. [Full installation, authorization and recovery guide](docs/INSTALL.md).

Art lives inside the app. It does not replace the system wallpaper. There is no boot service, remote remapper or accessibility service. Apps launched from the dock still follow their own network, advertising and privacy policies.

## Original edition and optional wallpapers

![Original edition on TV with Stremio focused](media/preview-1.jpg)

*Edited captures of the original edition on a TV. The public beta uses a single row with installed app icons.*

![Original edition in full-screen gallery mode](media/preview-2.jpg)

[Preview all 55 images](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.0.0/Collection.jpg) · [Separate wallpaper ZIP](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.0.0/Original-55.zip)

## Compatibility

| Target | Evidence | Limits |
| --- | --- | --- |
| Android TV 8–10, API 26–29 | Minimum API 26, Java implementation | Older hardware, 32-bit performance and remotes untested |
| Android TV / Google TV 11–16, API 30–36 | Compiled and targeted API 36, scoped launcher queries | Profile visibility and vendor Home restrictions vary |
| SD, HD, Full HD, ultrawide, 4K, 8K | Ten JVM geometry cases passed | No panel, overscan or frame-rate certification. Image fit depends on the selected gallery |
| Non-Android TVs | Unsupported | Tizen, webOS and Roku require a compatible external Android TV device |

No brand is certified. The installer requires the Android Leanback feature. [Verification results and hardware test plan](docs/VERIFY.md)

## Troubleshooting and recovery

- **Home opens the old launcher.** Expected. Start Laddu TV from Apps. Some vendors do not allow changing Home.
- **An app is missing.** Check the stock app list and active profile. Hidden services do not appear. Mobile apps may need touch input.
- **Install rejected.** Check Android version, authorization, signature and free space. Avoid disabling security safeguards.
- **Go back.** If you manually chose Laddu TV as Home, restore your previous default in Settings first. Then remove only Laddu TV under Apps. [Recovery and uninstall commands](docs/INSTALL.md#troubleshooting-and-recovery)

## Build and contribute

With JDK 17, SDK 36 and Build Tools 35.0.0, run `./gradlew testDebugUnitTest lintDebug lintRelease assembleRelease`. See [reproduction details](docs/VERIFY.md). The wrapper pins Gradle and its distribution checksum.

Open an issue with the model family, Android version, display size, input sequence and expected result. Omit serials, account details, private screenshots and full system logs. For a pull request, add a regression test and report the checks run. Preserve offline operation, keyboard navigation and reversible setup.

## License and community

[Contribute](CONTRIBUTING.md) · [Code of conduct](CODE_OF_CONDUCT.md) · [Report a vulnerability privately](SECURITY.md)

The source uses the [Apache License 2.0](LICENSE). Keep the license and applicable [notices](NOTICE) when redistributing, and identify files you modify. Third-party names and logos remain with their owners.

[Apache-2.0](LICENSE) · [Media credits](docs/MEDIA.md) · [Privacy review](docs/PRIVACY.md) · [Changes](CHANGELOG.md) · [Community launch plan](docs/DISTRIBUTION.md)
