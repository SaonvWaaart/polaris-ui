#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
cd "$ROOT"
if [ -n "${JAVA_HOME:-}" ]; then JAVAC="$JAVA_HOME/bin/javac"; JAVA="$JAVA_HOME/bin/java"; else JAVAC=javac; JAVA=java; fi
mkdir -p build/tools
"$JAVAC" -encoding UTF-8 -source 8 -target 8 -Xlint:-options -d build/tools tools/Build.java
"$JAVA" -cp build/tools Build "$@"
