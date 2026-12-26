# What is in this release

## Personalization in 1.1.0-beta1

This beta bundles 55 previously public images. Names, month/day reminders, greetings, per-package banner choices, display preferences and recent startup history stay in app-private storage. Android’s file picker grants access to selected images only. A third-party provider may use its own network connection. The app makes a scaled JPEG copy, without copying the source EXIF block. Anyone in the room can see enabled personal content. Guest mode hides it until someone confirms return. It provides no authentication.

Use Personalize to forget individual birthdays, clear the greeting or remove all photo copies. Uninstalling removes local settings and copies. Original photos remain at their source. The browser demo previews a selected image through a temporary object URL in the tab.

## Original 1.0.0 review

The public edition started with a new Git root and a separate package, org.laddu.appletv. Its implementation was written afresh. No private branches, tags, source snapshots or earlier launcher binaries were imported. The original private working files remain separate.

**Excluded from publication** — family and birthday photos, names and schedules, greetings and voice clips, personal wallpaper settings, device inventory exports, remote mappings, device identifiers, pairing data, local paths, backups, raw logs, Gradle caches, machine-specific test reports and signing secrets. Eight generated paintings are bundled in the app. The feature tour also shows selected landscape, festival, devotional and art images from the original edition. The project name is intentional. Selected original TV screenshots show some app names and artwork. Personal greetings, activity timestamps and family photos are excluded.

**On the TV** — the app queries visible launchable activities to render names and icons in memory. It displays the system clock and reads its packaged artwork. It requests no Android permissions and uses no analytics SDK. It has no cloud gallery, private photo import or settings migration. ADB setup is a separate desktop action that installs the package and opens it. Android and other apps retain their own behavior.

**Publication review** — inspect the Git tree and commit metadata, archive members, decoded APK content, certificate, examples, demo frames, audio and media tags. Scan for known private names, hostnames, home paths, network addresses, private key material and common credential patterns. Review generated reports separately and publish only sanitized results. The repository owner's public GitHub handle is visible in GitHub URLs. The project uses neutral Git author metadata. This targeted review cannot guarantee detection of every possible secret.

The 1.0.0 staged tree and distribution folder returned no flags in the targeted scan, including nested archive members. The APK signer is Laddu Apple TV. The gallery and preview JPEGs reported no stream or container tags. Video tags identified the media format and encoder. Raw test XML included a build hostname and was kept out of Git.
