#!/bin/bash
# Runs the demo and keeps a copy of what it printed, plus the Java version, in the output folder.
set -e
cd "$(dirname "$0")/.."
mkdir -p output
if home=$(scripts/find-java.sh); then java_bin="$home/bin/java"; else java_bin=java; fi
{
    echo "$ java -version"
    "$java_bin" -version 2>&1
    echo
    if command -v sw_vers > /dev/null; then
        echo "$ sw_vers"
        sw_vers
    fi
} | tee output/java-version.txt
./run.sh demo 2>&1 | tee output/demo.txt
echo
echo "Saved output/java-version.txt and output/demo.txt"
