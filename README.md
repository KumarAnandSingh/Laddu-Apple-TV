# Laddu Apple TV

[![Android checks](https://github.com/KumarAnandSingh/Laddu-Apple-TV/actions/workflows/check.yml/badge.svg?branch=main)](https://github.com/KumarAnandSingh/Laddu-Apple-TV/actions/workflows/check.yml) [![License](https://img.shields.io/badge/license-Apache_2.0-215e51)](LICENSE) [![Android TV](https://img.shields.io/badge/Android_TV-8.0%2B-284d66)](docs/INSTALL.md)

Independent Android TV project. No Apple affiliation. Does not run on tvOS.

**Pick an app. Put down the remote. The dock fades into art.**

An offline launcher for people who want a quieter Android TV home screen. Browse the apps already on your TV, then let the clock and controls disappear into a full-screen painting. No account, ads, analytics or network permission.

[**Try the interactive demo**](https://kumaranandsingh.github.io/Laddu-Apple-TV/demo/) · [**Laddu TV 1.1 beta**](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/tag/v1.1.0-beta1) · [Beta source and controls](https://github.com/KumarAnandSingh/Laddu-Apple-TV/tree/preview/laddu-tv-1.1#full-feature-list)

[![Browser preview showing the remote moving between apps and the dock disappearing](media/dock.gif)](https://kumaranandsingh.github.io/Laddu-Apple-TV/demo/)

**Browser preview** · Sample apps and accelerated transitions. The browser illustrates controls and artwork. Physical testing of the public beta is pending.

[60-second narrated tour](https://kumaranandsingh.github.io/Laddu-Apple-TV/stories/tour.mp4) · [USB setup video](https://kumaranandsingh.github.io/Laddu-Apple-TV/stories/install.mp4) · [Five shorts and captions](docs/ROADMAP.md#watch) · [Discussions](https://github.com/KumarAnandSingh/Laddu-Apple-TV/discussions) · [Roadmap](docs/ROADMAP.md)

## Which edition should I try?

| Feature | Default 1.0.0 | Opt-in 1.1 beta |
| --- | --- | --- |
| Offline gallery | 8 paintings | 55 images across four collections |
| App banners | Installed icons | Hold OK to choose an art backdrop for each app |
| Birthday celebrations | — | Local reminders, cake, animated balloons and poppers |
| Festival automation | — | Christmas plus selected festivals in 2027 |
| Devotional schedule | — | Morning and evening in Auto |
| New Year | — | December 31 clock, full final five minutes and silent fireworks |
| Personalization | — | Photo picker, greeting, guest mode and local birthday list |
| Repeat prevention | — | Seven-day startup history with oldest-first fallback when exhausted |

Both editions are experimental. The beta updates the same public app and needs physical TV testing. No personal content comes with either APK. [Use the beta installer](https://github.com/KumarAnandSingh/Laddu-Apple-TV/tree/preview/laddu-tv-1.1#before-you-install) for the new features. The commands and downloads below install **1.0.0**.

## Default download

[**Download setup**](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.0.0/Laddu-Apple-TV-Setup.zip) · [Signed APK](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.0.0/Laddu-Apple-TV.apk) · [Checksums](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.0.0/SHA256SUMS)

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
Install Laddu Apple TV v1.0.0 on my one authorized Android TV and open it.
Clone https://github.com/KumarAnandSingh/Laddu-Apple-TV.git into a fresh folder.
Review and follow .agents/skills/install-laddu/SKILL.md in that checkout.
Stop if the target is unclear or verification fails. Keep my existing Home,
apps, settings, wallpaper and remote mappings intact. Report the result.
```

**Already in a full clone?** Open the repository root in a local session. Run [`/install-laddu`](.claude/skills/install-laddu/SKILL.md) in Claude Code or [`$install-laddu`](.agents/skills/install-laddu/SKILL.md) in a skills-enabled Codex client. If discovery is unavailable, ask the agent to follow the linked file for installation. The agent uses the same release installer as the terminal instructions.

## One command in a terminal

With the prerequisites above, run from a directory without an existing Laddu-Apple-TV folder. These commands download a checkout and run its installer. Review [Bash](install.sh) or [PowerShell](install.ps1) first. The sparse checkout includes only root files. Use a regular clone for the agent shortcuts.

**macOS or Linux** with Bash, curl and shasum or sha256sum

```bash
git clone --depth 1 --sparse https://github.com/KumarAnandSingh/Laddu-Apple-TV.git && bash ./Laddu-Apple-TV/install.sh
```

**Windows PowerShell**

```powershell
git clone --depth 1 --sparse https://github.com/KumarAnandSingh/Laddu-Apple-TV.git
if ($LASTEXITCODE -eq 0) { .\Laddu-Apple-TV\install.ps1 }
```

The installer checks Android and Leanback support, downloads the release APK, verifies its SHA-256 against the release and a pinned value, then installs or updates only `org.laddu.appletv` and opens it. With `apksigner` available it also checks the signing certificate. If blocked, use the [manual APK route](docs/INSTALL.md#manual-installation). Keep your usual Home enabled. Restore prior debugging settings afterward.

**Verification boundary** — the Bash download and verification path was exercised with the real APK and simulated ADB responses. Agent execution, Windows installation and physical operation of the public release remain unverified.

## Full feature list

| Public v1.0.0 | What you get |
| --- | --- |
| App discovery | Finds visible TV and standard launcher apps, prefers TV entries, removes duplicate packages and sorts by localized name. Refreshes when the launcher resumes. |
| Dock | One horizontal row with installed icons, app labels and a larger selected title. The label remains if an icon fails to load. |
| Remote controls | Left and Right move focus. OK opens the selected app. Navigation stops at the row ends. An unavailable app triggers a message and a refresh. |
| Focus | The tile grows 16% with a spring-like bounce and a white outline. The row scrolls to keep it visible. The selection is retained during refresh if available, without saving it across restarts. |
| Screen layout | Recalculates spacing and scale when the view changes size. The layout allows 2–9 visible slots and leaves space at the edges. |
| Time | Clock follows the system’s 12/24-hour preference. Date shows weekday, month and day. |
| Local gallery | Eight bundled paintings fill the screen with center cropping. The starting image depends on the current minute. Rotation follows a fixed sequence and can repeat on restart. |
| Transitions | Images load off the UI thread. The previous painting stays visible during loading and a 950 ms crossfade. Rotation runs about once a minute while active and pauses when the app leaves the foreground. |
| Idle display | After 20 seconds the clock and dock fade out. Rotation pauses for 65 seconds, then the minute timer restarts. Android controls sleep and the system screensaver. |
| Wake | The first D-pad, Enter, Back, gamepad button or touch wakes the controls without activating the selected app. |
| Privacy | No account, ads, analytics, network permission or requested Android permissions. Icons and artwork are loaded locally. |
| Home and recovery | Opens as a regular app and can appear as a Home choice where supported. No automatic default switch, button remapping, boot service or system wallpaper change. [Restore the previous Home](docs/INSTALL.md#troubleshooting-and-recovery). |

**Separate from the APK** — the [55-image download](#original-edition-and-optional-wallpapers) is for external viewing. The original edition’s app grid, custom entertainment banners, quotes, birthday celebrations, scheduled devotional and festival art, New Year countdown, fireworks and personalized audio are outside v1.0.0. There is no photo import, weekly repeat prevention or live wallpaper service in this build.

## Inside the public app

These are the eight paintings bundled in v1.0.0. Select any image to see it at full size. The videos and TV screenshots show the original edition.

| Starry Night | The Great Wave | Padmapani | Water Lilies |
| --- | --- | --- | --- |
| ![Starry Night](app/src/main/assets/gallery/01.jpg) | ![The Great Wave](app/src/main/assets/gallery/02.jpg) | ![Padmapani](app/src/main/assets/gallery/03.jpg) | ![Water Lilies](app/src/main/assets/gallery/04.jpg) |
| **Travelers Among Mountains and Streams** | **The Ninth Wave** | **Sierra Nevada** | **Café Terrace at Night** |
| ![Travelers Among Mountains and Streams](app/src/main/assets/gallery/05.jpg) | ![The Ninth Wave](app/src/main/assets/gallery/06.jpg) | ![Sierra Nevada](app/src/main/assets/gallery/07.jpg) | ![Café Terrace at Night](app/src/main/assets/gallery/08.jpg) |

## Try it without replacing Home

**Experimental 1.0.0** · Built for Android TV and Google TV, Android 8.0 or newer. Physical TV validation is pending. Keep your original launcher enabled and confirm you can reach Settings independently.

**Which download do I need?**

- **TV and USB drive** — follow the [manual APK guide](docs/INSTALL.md#manual-installation). No debugging required.
- **Computer with Android Debug Bridge (ADB)** — download the [setup ZIP](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.0.0/Laddu-Apple-TV-Setup.zip). The one-click step starts after you authorize the TV connection. GitHub’s source archives are for development.

1. **Prepare once.** Install [Android Platform Tools](https://developer.android.com/tools/releases/platform-tools), [connect and authorize your computer](docs/INSTALL.md#connect-your-tv), and check that only your intended TV shows as connected in `adb devices`. Pause playback.
2. **Run setup.** Check the ZIP against the release checksum, extract everything and double-click **Install.command** on macOS or **Install.cmd** on Windows. Linux users can run `bash ./install.sh`. Setup checks the target and APK, installs Laddu Apple TV and opens it. The TV may ask for approval. Restore debugging to your preferred state afterward.
3. **Try the dock.** Move left or right and press OK. To leave, press Home and select your usual launcher if prompted. Laddu Apple TV never selects itself as the default.

No computer or scripts blocked? Transfer the signed APK to your TV, verify it and open it with a trusted file manager. You may need to approve that install source manually. [Full installation, authorization and recovery guide](docs/INSTALL.md).

Art lives inside the app. It does not replace the system wallpaper. There is no boot service, remote remapper or accessibility service. Apps launched from the dock still follow their own network, advertising and privacy policies.

## Original edition and optional wallpapers

![Original edition on TV with Stremio focused](media/preview-1.jpg)

*Original edition on a real TV. These edited captures show the inspiration for this release. The public app uses a single scrolling dock with installed icons and eight paintings. The original grid, custom banners, quotes, full wallpaper collections, New Year countdown and fireworks are not included in the public APK.*

![Original edition in full-screen gallery mode](media/preview-2.jpg)

[Preview the collection](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.0.0/Collection.jpg) · [Download all 55 wallpapers](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.0.0/Original-55.zip)

Extract the ZIP to browse 24 artworks, 8 destinations, 12 festival scenes and 11 devotional images. Use them with an image viewer of your choice. Version 1.0.0 has no wallpaper import option. Downloading this pack leaves the app and system wallpaper unchanged.

## Compatibility

| Target | Evidence | Limits |
| --- | --- | --- |
| Android TV 8–10, API 26–29 | Minimum API 26, Java implementation | Older hardware, 32-bit performance and remotes untested |
| Android TV / Google TV 11–16, API 30–36 | Compiled and targeted API 36, scoped launcher queries | Profile visibility and vendor Home restrictions vary |
| SD, HD, Full HD, ultrawide, 4K, 8K | Ten JVM geometry cases passed | No panel, overscan or frame-rate certification. Gallery images scale from 1152 × 648 |
| Non-Android TVs | Unsupported | Tizen, webOS and Roku require a compatible external Android TV device |

No brand is certified. The installer requires the Android Leanback feature. [Verification results and hardware test plan](docs/VERIFY.md)

## Troubleshooting and recovery

- **Home opens the old launcher.** Expected. Start Laddu Apple TV from Apps. Some vendors do not allow changing Home.
- **An app is missing.** Check the stock app list and active profile. Hidden services do not appear. Mobile apps may need touch input.
- **Install rejected.** Check Android version, authorization, signature and free space. Avoid disabling security safeguards.
- **Go back.** If you manually chose Laddu Apple TV as Home, restore your previous default in Settings first. Then remove only Laddu Apple TV under Apps. [Recovery and uninstall commands](docs/INSTALL.md#troubleshooting-and-recovery)

## Build and contribute

With JDK 17, SDK 36 and Build Tools 35.0.0, run `./gradlew testDebugUnitTest lintDebug lintRelease assembleRelease`. See [reproduction details](docs/VERIFY.md). The wrapper pins Gradle and its distribution checksum.

Open an issue with the model family, Android version, display size, input sequence and expected result. Omit serials, account details, private screenshots and full system logs. For a pull request, add a regression test and report the checks run. Preserve offline operation, keyboard navigation and reversible setup.

## License and community

[Contribute](CONTRIBUTING.md) · [Code of conduct](CODE_OF_CONDUCT.md) · [Report a vulnerability privately](SECURITY.md)

The source uses the [Apache License 2.0](LICENSE). Keep the license and applicable [notices](NOTICE) when redistributing, and identify files you modify. Third-party names and logos remain with their owners.

[Apache-2.0](LICENSE) · [Media credits](docs/MEDIA.md) · [Privacy review](docs/PRIVACY.md) · [Changes](CHANGELOG.md) · [Community launch plan](docs/DISTRIBUTION.md)
