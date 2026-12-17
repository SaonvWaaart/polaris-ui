#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
: "${JAVA_HOME:=$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")}"
mkdir -p build/test-classes
if javac --help 2>&1 | grep -q -- '--release'; then FLAGS='--release 8'; else FLAGS='-source 1.8 -target 1.8'; fi
javac $FLAGS -encoding UTF-8 -Xlint:-options -cp build/classes -d build/test-classes tests/LogicTest.java tests/GpuTest.java tests/MaterialSettingsTest.java tests/MaterialSettingsGpuTest.java tests/MaterialSettingsWindowTest.java
java -Djava.awt.headless=true -cp build/classes:build/test-classes MaterialSettingsTest
cc -O2 -shared -fPIC -I"$JAVA_HOME/include" -I"$JAVA_HOME/include/linux" tests/native/gpu_probe.c -ldl -o build/libgpu-probe.so
LIBGL_ALWAYS_SOFTWARE=1 MESA_GL_VERSION_OVERRIDE="${MESA_GL_VERSION_OVERRIDE:-3.3}" java -Djava.awt.headless=true -Dliquidglass.gpuProbe="$ROOT/build/libgpu-probe.so" -cp build/classes:build/test-classes MaterialSettingsGpuTest
xvfb-run -a -s '-screen 0 1700x1100x24 +extension GLX' env LIBGL_ALWAYS_SOFTWARE=1 MESA_GL_VERSION_OVERRIDE="${MESA_GL_VERSION_OVERRIDE:-3.3}" java -cp build/classes:build/test-classes MaterialSettingsWindowTest
