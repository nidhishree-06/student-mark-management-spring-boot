#!/bin/sh
# Maven Wrapper script for Unix/macOS/Linux
# Downloads Maven if not cached and runs it

set -e

MAVEN_PROJECTBASEDIR="${MAVEN_BASEDIR:-$(cd "$(dirname "$0")" && pwd)}"
MAVEN_WRAPPER_PROPERTIES="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.properties"
MAVEN_WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"

if [ -f "$MAVEN_WRAPPER_PROPERTIES" ]; then
    DIST_URL=$(grep 'distributionUrl' "$MAVEN_WRAPPER_PROPERTIES" | cut -d'=' -f2- | tr -d '\r')
fi

DIST_URL="${DIST_URL:-https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip}"

MAVEN_HOME="$HOME/.m2/wrapper/dists/apache-maven-3.9.9"

MAVEN_CMD=$(find "$MAVEN_HOME" -name 'mvn' -path '*/bin/mvn' 2>/dev/null | head -1 || true)

if [ -z "$MAVEN_CMD" ]; then
    echo "Downloading Maven from $DIST_URL"
    mkdir -p "$MAVEN_HOME"
    if command -v curl > /dev/null; then
        curl -fsSL "$DIST_URL" -o "$MAVEN_HOME/maven.zip"
    elif command -v wget > /dev/null; then
        wget -q "$DIST_URL" -O "$MAVEN_HOME/maven.zip"
    else
        echo "Error: curl or wget is required to download Maven" >&2
        exit 1
    fi
    if command -v unzip > /dev/null; then
        unzip -qo "$MAVEN_HOME/maven.zip" -d "$MAVEN_HOME"
    elif command -v jar > /dev/null; then
        (cd "$MAVEN_HOME" && jar xf "$MAVEN_HOME/maven.zip")
        chmod +x "$MAVEN_HOME"/apache-maven-*/bin/*
    else
        echo "Error: unzip or jar is required to extract Maven" >&2
        exit 1
    fi
    rm -f "$MAVEN_HOME/maven.zip"
    MAVEN_CMD=$(find "$MAVEN_HOME" -name 'mvn' -path '*/bin/mvn' | head -1)
fi

if [ -z "$MAVEN_CMD" ]; then
    echo "Error: Could not find mvn executable in $MAVEN_HOME" >&2
    exit 1
fi

exec "$MAVEN_CMD" "$@"
