#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
mkdir -p build/test-classes
if javac --help 2>&1 | grep -q -- '--release'; then FLAGS='--release 8'; else FLAGS='-source 1.8 -target 1.8'; fi
javac $FLAGS -encoding UTF-8 -Xlint:-options -cp build/classes -d build/test-classes tests/NeutralInteractionTest.java
java -Djava.awt.headless=true -cp build/classes:build/test-classes NeutralInteractionTest
