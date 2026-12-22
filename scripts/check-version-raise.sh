#!/usr/bin/env bash
# Fails when a change to the shipped app does not raise versionCode and versionName.
# Usage: scripts/check-version-raise.sh <base commit>
set -euo pipefail
cd "$(dirname "$0")/.."

base=$1
gradle=app/build.gradle.kts

if git diff --quiet "$base" HEAD -- app gradle '*.gradle.kts' gradle.properties .gitmodules ':!app/src/test' ':!app/src/debug'; then
    echo "no change to the shipped app"
    exit 0
fi

field() { sed -n "s/.*$1 = \"\{0,1\}\([^\"]*\)\"\{0,1\}\$/\1/p"; }
old_code=$(git show "$base:$gradle" | field versionCode)
new_code=$(git show "HEAD:$gradle" | field versionCode)
old_name=$(git show "$base:$gradle" | field versionName)
new_name=$(git show "HEAD:$gradle" | field versionName)

if [ "$new_code" -gt "$old_code" ] && [ "$new_name" != "$old_name" ]; then
    echo "$old_name ($old_code) -> $new_name ($new_code)"
else
    echo "::error::raise versionCode and versionName in $gradle: base has $old_name ($old_code), this change has $new_name ($new_code)"
    exit 1
fi
