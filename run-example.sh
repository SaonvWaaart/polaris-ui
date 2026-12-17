#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
cd "$ROOT"
TARGET="${1:-8}"
MAIN="${2:-Main}"
sh compile-examples.sh "$TARGET"
exec java -cp "build/examples-jdk$TARGET:jdk$TARGET/lib/liquidglass-ui-jdk$TARGET.jar" "$MAIN"
