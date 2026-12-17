#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
mkdir -p build/test-classes
if javac --help 2>&1 | grep -q -- '--release'; then FLAGS='--release 8'; else FLAGS='-source 1.8 -target 1.8'; fi
javac $FLAGS -encoding UTF-8 -Xlint:-options -cp build/classes -d build/test-classes tests/StepperWindowTest.java
xvfb-run -a -s '-screen 0 1600x1050x24 +extension GLX' env LIBGL_ALWAYS_SOFTWARE=1 MESA_GL_VERSION_OVERRIDE="${MESA_GL_VERSION_OVERRIDE:-3.3}" java -cp build/classes:build/test-classes StepperWindowTest
