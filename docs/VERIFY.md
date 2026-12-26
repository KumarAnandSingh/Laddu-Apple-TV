# 1.1.0-beta1 verification

Local clean Gradle build passed 14 JVM tests, including banner selection, layout, gallery schedule and startup history, birthday selection, shared dates, countdown boundaries and photo sampling. Both Android lint reports returned no issues. Gradle reported deprecated build features. The signed APK uses the same certificate as 1.0.0 and requests no permissions. All 55 packaged image hashes matched the public collection.

Hardware validation is pending. Before recommending an update, test launch and return to stock Home, remote input, idle wake, photo import and erasure, guest mode, birthday display, system sleep and uninstall on representative hardware. The browser demo uses sample icons and does not run the APK. Windows setup and agent execution remain unverified.

# 1.0.0 verification

These results describe a local build of the public edition. No physical Android TV was connected. They do not carry over from another application or constitute a brand certification.

## Local results

| Check | Result |
| --- | --- |
| Gradle clean build, debug unit tests, debug and release lint, release APK | Successful. 2 JUnit tests, 0 failures, 0 skipped. Both lint reports read “No issues found.” Gradle reported deprecated build features. |
| Dock geometry | Passed at 720×480, 720×576, 1024×768, 1280×720, 1366×768, 1920×1080, 2560×1080, 3840×2160, 7680×4320 and portrait 720×1280. Tested overscan margins, bounds, focused scale allowance and scroll endpoints. |
| Selected item | All 5,050 selections across app counts 1–100 at 1920×1080 fell within the viewport in layout math. |
| Installer | Bash with simulated ADB and download responses checked single and multiple devices, explicit selection, unknown target, no device, old API, missing Leanback, mismatched hash, unexpected signer and invalid argument. Extracted setup also passed with real APK and apksigner, simulated ADB. A substituted file with a matching sidecar hash was rejected. |
| APK | Android Build Tools verified the signature. Manifest has zero requested permissions. No native libraries. |
| Media | H.264 and AAC. 1920×1080, 1,680 frames, 56 s and 1080×1920, 840 frames, 28 s. Both decoded at 30 fps. Updated post-release media includes edited original TV screenshots, gallery samples and fireworks. The public APK was not run on a device. |
| Unverified | Windows execution, desktop security prompts, physical installation, OEM defaults, remote handling, real text layout, animations, memory, accessibility, sleep, screensaver, removal and recovery. |

## Rebuild

The reference environment was macOS arm64, JDK 20.0.1 with Java 17 language level, Android SDK 36, Build Tools 35.0.0, Gradle 8.14.9 and Android Gradle Plugin 8.10.1. The workflow uses JDK 17. Ensure ANDROID_HOME is set. First builds require dependency access.

```sh
./gradlew --no-daemon clean testDebugUnitTest lintDebug lintRelease assembleRelease
shasum -a 256 app/build/outputs/apk/release/app-release-unsigned.apk
```

Two separate directories on the same host produced identical unsigned bytes. The VCS info field is disabled to avoid checkout-specific differences. Other hosts and toolchains may differ.

- Unsigned APK SHA-256 `eb9a7febba56b8da3fb681c556e371763d317bb234ae44caea064cd1be219591`
- Published APK SHA-256 `63da87457381de1f24bde81e97cf6c9f2e4a55a6ebef97bcaaa12974620bf094`
- Signer SHA-256 `3ca2db456d1a165475623022f1a7bb194a751a83c3a5565f2d738b5625e3df1d`

Use `./gradlew assembleDebug` for a development install on a separate test target. Official signed bytes require the private release key. For a fork, choose a distinct namespace for installation via applicationId, adjust both installers and documentation, sign the unsigned build with your own apksigner key, then verify the result. Refresh both digest and certificate pins in both scripts, the version and download location. Place Laddu-Apple-TV.apk alone in a new directory and run `bash packaging/bundle.sh /absolute/path/to/directory`. Check SHA256SUMS before distribution. The setup ZIP contains file dates and is not expected to reproduce byte for byte.

## Pending physical matrix

Test a low-memory 32-bit Android TV 8–10 box at 720p, a different vendor’s Android TV 11–12 panel at 1080p and a recent Google TV 4K device. Record actual UI resolution separately from panel resolution. Include a vendor with locked Home and one with a chooser.

For each, record the stock launcher, app list, button mappings and screensaver first. Test as a normal app. Confirm independent Settings access. Exercise the first and last tiles, long names, 100 left/right presses, OK, Back, app return, sleep/wake, offline launch and a newly installed app. Watch two crossfades and the 20-second idle fade. Check that one D-pad press only wakes the dock. Wait through the normal system screensaver interval. Check that existing defaults and apps remain intact and restore stock Home before testing removal. Report regressions with sanitized steps, never raw logs.
