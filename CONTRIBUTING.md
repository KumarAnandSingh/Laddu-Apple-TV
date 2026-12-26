# Contributing to Laddu Apple TV

A useful first contribution is a reproducible remote-navigation or display report. Check [existing issues](https://github.com/KumarAnandSingh/Laddu-Apple-TV/issues) and the [test matrix](docs/VERIFY.md). Use [private reporting](SECURITY.md) for security problems. Follow the [code of conduct](CODE_OF_CONDUCT.md).

## Test a change

Fork the repository and create a branch from main. Use JDK 17, Android SDK 36 and Build Tools 35.0.0. Set ANDROID_HOME to the SDK directory. From the checkout run the same Android checks as CI.

```sh
./gradlew --no-daemon testDebugUnitTest lintDebug lintRelease assembleRelease
```

On Windows use `gradlew.bat`. For installer changes also check the relevant shell syntax and exercise rejection paths such as an unauthorized target or a bad checksum. The installer targets the published APK. Building from source does not give you the official signing key.

## Before opening a pull request

- Describe one user-visible problem and how reviewers can reproduce it. Add a regression test for behavior changes.
- For dock changes, check D-pad movement, focus near both ends, OK, idle fade and waking without launching an app. State which checks were automated and which ran on hardware. Report untested cases explicitly.
- Keep the launcher offline. Preserve stock Home access, other apps, button mappings and system idle behavior.
- Remove private captures, identifiers, local paths and signing files from every commit. Document the origin and redistribution rights of new artwork in [media credits](docs/MEDIA.md).
- Include the checks run and any failures. Update the installation or recovery guide when those steps change.

Contributions are submitted under the repository’s [Apache 2.0 license](LICENSE). Only submit material you have the right to share.
