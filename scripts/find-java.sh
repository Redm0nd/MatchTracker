#!/bin/bash
# Prints the home folder of a JDK 27 (or newer) on this machine, or exits with 1 if there is none.
for home in \
    "$JAVA_HOME" \
    "$(/usr/libexec/java_home -v 27 2>/dev/null)" \
    /opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home \
    /usr/local/opt/openjdk/libexec/openjdk.jdk/Contents/Home \
    "$HOME/.sdkman/candidates/java/current" \
    "$HOME"/.jdks/jdk-27*/Contents/Home; do
    if [ -n "$home" ] && [ -x "$home/bin/javac" ]; then
        major=$("$home/bin/javac" -version 2>&1 | sed -nE 's/^javac ([0-9]+).*/\1/p' | head -1)
        if [ "$major" -ge 27 ] 2>/dev/null; then
            echo "$home"
            exit 0
        fi
    fi
done
exit 1
