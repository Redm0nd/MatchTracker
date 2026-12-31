#!/bin/bash
# Installs JDK 27 on macOS if it is not already there.
#   1. Homebrew, if it is installed:  brew install openjdk
#   2. Otherwise the Eclipse Temurin 27 build is downloaded from Adoptium's GitHub releases,
#      checked against its published SHA-256 and unpacked into ~/.jdks (no admin password needed).
set -e
here="$(cd "$(dirname "$0")" && pwd)"

if home=$("$here/find-java.sh"); then
    echo "JDK 27 is already installed at $home"
    "$home/bin/java" -version
    exit 0
fi

brew=""
for candidate in "$(command -v brew)" /opt/homebrew/bin/brew /usr/local/bin/brew; do
    if [ -n "$candidate" ] && [ -x "$candidate" ]; then brew="$candidate"; break; fi
done

if [ -n "$brew" ]; then
    echo "Installing with Homebrew: brew install openjdk"
    "$brew" install openjdk || echo "Homebrew could not install openjdk"
fi

if ! home=$("$here/find-java.sh"); then
    case "$(uname -m)" in
        arm64) arch=aarch64 ;;
        *) arch=x64 ;;
    esac
    file="OpenJDK27U-jdk_${arch}_mac_hotspot_27_35.tar.gz"
    url="https://github.com/adoptium/temurin27-binaries/releases/download/jdk-27%2B35/$file"
    echo "Downloading Eclipse Temurin 27 from $url"
    mkdir -p "$HOME/.jdks"
    cd "$HOME/.jdks"
    curl -fL -o "$file" "$url"
    curl -fsL -o "$file.sha256.txt" "$url.sha256.txt"
    shasum -a 256 -c "$file.sha256.txt"
    tar xzf "$file"
    rm "$file" "$file.sha256.txt"
    home=$("$here/find-java.sh")
fi

echo "JDK 27 is installed at $home"
"$home/bin/java" -version
