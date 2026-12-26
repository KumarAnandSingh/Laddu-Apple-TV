#!/bin/bash
cd "$(dirname "$0")" || exit 1
export PATH="$PATH:$HOME/Library/Android/sdk/platform-tools:/opt/homebrew/bin:/usr/local/bin"
bash ./install.sh
result=$?
read -r -p "Press Return to close. "
exit "$result"
