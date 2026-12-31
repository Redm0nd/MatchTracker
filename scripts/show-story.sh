#!/bin/bash
# Shows one user story from the demo on a clear terminal, e.g. scripts/show-story.sh US4
set -e
cd "$(dirname "$0")/.."
story="$1"
[ -f output/demo.txt ] || scripts/save-output.sh > /dev/null
clear
awk -v story="$story" '
    /^US[0-9]+ / { showing = ($1 == story) }
    /^=+$/ { next }
    showing { print }
' output/demo.txt
