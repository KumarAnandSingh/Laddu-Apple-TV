# Security policy

Report vulnerabilities in the public launcher, installers, release files or build workflow through [GitHub’s private reporting form](https://github.com/KumarAnandSingh/Laddu-Apple-TV/security/advisories/new). Sign in and choose **Security → Report a vulnerability** if the direct link changes. Avoid public issues for sensitive findings.

## What to send

Include the release tag or commit, Android version, affected component, minimum steps using test data, expected behavior and potential impact. Use a generic device description. Remove personal photos, account details, network addresses, serials, ADB codes, credentials and signing material. Never attach a complete device backup.

## Scope and response

The current review scope covers the latest public release and main branch. There is no separate maintenance commitment for older versions. Maintainers should confirm the affected versions privately, reproduce the issue on an isolated device and coordinate a patch and disclosure with the reporter. No fixed response time is promised.

## Protect your TV

If a checksum or signer differs, stop installation. Revoke any unfamiliar debugging authorizations. If you suspect an installed build, restore the stock Home app before removing Laddu Apple TV. See [verification and recovery](docs/INSTALL.md). Report flaws in other apps or TV firmware to their respective vendors.
