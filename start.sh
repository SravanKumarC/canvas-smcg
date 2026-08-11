#!/bin/bash
#
# Canvas Application Start Script
# Builds and runs the Canvas CLI. Works from any location.

set -e

# Run from the script's own directory so relative paths resolve correctly.
cd "$(dirname "$0")"

echo "Building Canvas Application..."
# Invoke the Gradle wrapper via 'sh' so it works even if the +x bit was lost on extract.
sh ./gradlew clean build -x test --quiet

echo "Starting Canvas Application..."
echo ""

# Run the fat JAR (contains all dependencies).
java -jar build/libs/canvas-1.0.0.jar

