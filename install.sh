#!/bin/bash
set -euo pipefail
die() { printf '%s\n' "$*" >&2; exit 1; }
[[ $# -le 2 ]] || die "Usage: ./install.sh [serial] [owner/repo]"
serial=${1:-}
repo=${2:-}
dir=$(cd "$(dirname "$0")" && pwd)
offline=false
if [[ -e "$dir/Laddu-Apple-TV.apk" || -e "$dir/SHA256SUMS" ]]; then
  [[ -f "$dir/Laddu-Apple-TV.apk" && -f "$dir/SHA256SUMS" ]] || die "Incomplete release folder."
  offline=true
elif [[ -z "$repo" ]]; then
  origin=$(git -C "$(dirname "$0")" remote get-url origin 2>/dev/null) || die "Pass an owner/repo as argument two."
  case "$origin" in
    https://github.com/*) repo=${origin#https://github.com/};;
    git@github.com:*) repo=${origin#git@github.com:};;
    *) die "Expected a GitHub origin. Pass owner/repo explicitly.";;
  esac
  repo=${repo%.git}
fi
[[ "$offline" == true ]] || [[ "$repo" =~ ^[A-Za-z0-9][A-Za-z0-9-]*/[A-Za-z0-9][A-Za-z0-9._-]*$ ]] || die "Invalid repository."
command -v adb >/dev/null || die "Install Android SDK Platform Tools and put adb on PATH."
devices=$(adb devices)
online=$(printf '%s\n' "$devices" | awk '$2=="device"{print $1}')
if [[ -z "$serial" ]]; then
  [[ -n "$online" && "$online" != *$'\n'* ]] || die "Connect one authorized TV or pass its serial."
  serial=$online
fi
[[ "$serial" != -* && "$serial" != *[[:space:]]* ]] && printf '%s\n' "$online" | grep -Fxq -- "$serial" || die "Target must be online and authorized."
tv() { adb -s "$serial" "$@"; }
api=$(tv shell getprop ro.build.version.sdk | tr -d '\r')
[[ "$api" =~ ^[0-9]+$ && "$api" -ge 26 ]] || die "Android TV 8.0 or later required."
features=$(tv shell pm list features | tr -d '\r')
grep -Fxq 'feature:android.software.leanback' <<<"$features" || die "Device does not advertise Android TV support."

tmp=$(mktemp -d)
trap 'rm -f "$tmp/Laddu-Apple-TV.apk" "$tmp/SHA256SUMS"; rmdir "$tmp"' EXIT
base="https://github.com/$repo/releases/download/v1.0.0"
apk="$tmp/Laddu-Apple-TV.apk"
for file in SHA256SUMS Laddu-Apple-TV.apk; do
  if [[ "$offline" == true ]]; then
    cp "$dir/$file" "$tmp/$file"
  else
    curl --proto '=https' --proto-redir '=https' -fsSL --max-time 180 -o "$tmp/$file" "$base/$file"
  fi
done
expected=$(awk '$2=="Laddu-Apple-TV.apk"{print tolower($1)}' "$tmp/SHA256SUMS")
if command -v sha256sum >/dev/null; then hash=$(sha256sum < "$apk"); else hash=$(shasum -a 256 < "$apk"); fi
actual=${hash%% *}
[[ "$actual" == "$expected" ]] || die "SHA256SUMS mismatch."
[[ "$actual" == "63da87457381de1f24bde81e97cf6c9f2e4a55a6ebef97bcaaa12974620bf094" ]] || die "Unexpected release APK."
signer=3ca2db456d1a165475623022f1a7bb194a751a83c3a5565f2d738b5625e3df1d
if command -v apksigner >/dev/null; then
  cert=$(apksigner verify --print-certs "$apk" | awk '/^Signer #[0-9]+ certificate SHA-256 digest:/{print tolower($NF)}')
  [[ "$cert" == "$signer" ]] || die "Unexpected signing certificate."
fi
echo "Installing Laddu Apple TV on $serial"
result=$(tv install -r "$apk" | tr -d '\r')
grep -Fxq Success <<<"$result" || die "$result"
tv shell am start -W -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER -n org.laddu.appletv/.MainActivity
