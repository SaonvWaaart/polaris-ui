#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
mkdir -p build/test-classes
if javac --help 2>&1 | grep -q -- '--release'; then FLAGS='--release 8'; else FLAGS='-source 1.8 -target 1.8'; fi
javac $FLAGS -encoding UTF-8 -Xlint:-options -cp build/classes:build/examples-jdk8 -d build/test-classes tests/LogicTest.java tests/EdgeOpticsSettingsTest.java tests/EdgeOpticsWindowTest.java
java -Djava.awt.headless=true -cp build/classes:build/test-classes EdgeOpticsSettingsTest
xvfb-run -a -s '-screen 0 1750x1150x24 +extension GLX' env LIBGL_ALWAYS_SOFTWARE=1 MESA_GL_VERSION_OVERRIDE="${MESA_GL_VERSION_OVERRIDE:-3.3}" java -cp build/classes:build/examples-jdk8:build/test-classes EdgeOpticsWindowTest
