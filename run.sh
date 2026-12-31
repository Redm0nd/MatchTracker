#!/bin/bash
# Compiles MatchTracker and runs it. Needs JDK 27 (scripts/install-java.sh installs it on macOS).
#   ./run.sh         live mode - type commands during a game
#   ./run.sh demo    runs every user story with sample data
# --enable-preview is required at compile time AND run time for the Java 27 preview features.
set -e
cd "$(dirname "$0")"
if home=$(scripts/find-java.sh); then
    export JAVA_HOME="$home"
    export PATH="$home/bin:$PATH"
fi
rm -rf out
javac --release 27 --enable-preview -d out $(find src -name "*.java")
java --enable-preview -cp out matchtracker.Main "$@"
