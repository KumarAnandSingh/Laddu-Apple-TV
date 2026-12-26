# Laddu Apple TV

Independent Android TV project. No Apple affiliation. Does not run on tvOS.

**Pick an app. Put down the remote. The dock fades into art.**

An offline launcher for people who want a quieter Android TV home screen. Browse the apps already on your TV, then let the clock and controls disappear into a full-screen painting. No account, ads, analytics or network permission.

[**Download setup**](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.0.0/Laddu-Apple-TV-Setup.zip) · [Signed APK](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.0.0/Laddu-Apple-TV.apk) · [Checksums](https://github.com/KumarAnandSingh/Laddu-Apple-TV/releases/download/v1.0.0/SHA256SUMS)

[**Watch the 56-second tour**](https://kumaranandsingh.github.io/Laddu-Apple-TV/) · [**Watch the 28-second vertical reel**](https://kumaranandsingh.github.io/Laddu-Apple-TV/?film=reel)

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

## What changes on screen

| While browsing | When the remote rests |
| --- | --- |
| Clock, date and a scrolling app dock. The focused tile grows 16% and gets a bright outline. | After 20 seconds the controls fade. The first D-pad press brings them back without opening an app. |
| Eight locally bundled art interpretations crossfade about once a minute during active browsing. | The current painting holds for 65 seconds before the rotation timer resumes. The existing system screensaver or sleep timer can take over on its own schedule. |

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
