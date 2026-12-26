#!/bin/bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
cd "${1:?Pass an empty output directory containing the signed Laddu-Apple-TV.apk}"
test -f Laddu-Apple-TV.apk
test ! -e Laddu-Apple-TV-Setup.zip
hash=$(shasum -a 256 Laddu-Apple-TV.apk | cut -d ' ' -f 1)
for file in install.sh install.ps1; do
  grep -Fq "$hash" "$root/$file" || { echo "Refresh the APK pin in $file first" >&2; exit 1; }
done
cp "$root"/install.{sh,ps1} "$root"/packaging/Install.{command,cmd} "$root/docs/INSTALL.md" .
shasum -a 256 Laddu-Apple-TV.apk > SHA256SUMS
zip -X -q Laddu-Apple-TV-Setup.zip Install.command Install.cmd install.sh install.ps1 INSTALL.md SHA256SUMS Laddu-Apple-TV.apk
shasum -a 256 Laddu-Apple-TV-Setup.zip >> SHA256SUMS
