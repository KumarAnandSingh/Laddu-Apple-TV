---
name: install-laddu
description: Install or update the official Laddu Apple TV v1.0.0 APK on one authorized Android TV only when the user explicitly requests installation.
disable-model-invocation: true
---

# Install Laddu Apple TV

Use this only on the user’s local computer for an explicit installation request. For questions, reviews or previews, explain the process without running it.

1. Confirm this is a clean checkout from https://github.com/KumarAnandSingh/Laddu-Apple-TV (or its GitHub SSH equivalent). Inspect the platform installer before execution. Stop if the installer is modified, if sibling APK or SHA256SUMS files are present, or if the source is uncertain. Do not execute downloaded text directly.
2. Read docs/INSTALL.md. Check that Android Platform Tools are available. Run `adb devices` locally. Require exactly one listed target, in state `device`. If missing, unauthorized, offline or ambiguous, stop and guide the user through connection. Never scan networks, change settings, guess an address, request pairing secrets in chat or bypass approval.
3. Check the target model with `adb shell getprop ro.product.model`. Confirm the intended TV and permission to interrupt playback if not already clear. Explain that this installs or updates only org.laddu.appletv and brings it to the foreground. Keep serials, addresses and device logs out of summaries.
4. From the project root, run the matching installer, passing the exact authorized serial from step 2 as a single quoted argument. Use `bash ./install.sh "SERIAL" KumarAnandSingh/Laddu-Apple-TV` on macOS/Linux or `.\install.ps1 -Serial "SERIAL" -Repo KumarAnandSingh/Laddu-Apple-TV` on Windows. Substitute locally using a safely quoted variable. Do not interpolate device output into executable code. Keep normal agent and OS approvals enabled.
5. Require a successful exit and a successful Android activity launch status. Confirm the package path using `adb -s "SERIAL" shell pm path org.laddu.appletv`. Report installation and launch separately. A package path alone does not prove that the UI appeared. Stop on any failure and use the recovery guide. Never uninstall, clear data, replace Home, change wallpaper or remap keys.
6. Explain that Home returns to the usual launcher unless the user selected another default. Remind them to disconnect debugging and restore the prior authorization state after testing.
