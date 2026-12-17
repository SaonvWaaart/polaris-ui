#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
mkdir -p build
for n in 0 1 2 3 4 5 6 7 8; do
 xvfb-run -a -s '-screen 0 1600x1000x24 +extension GLX' env LIBGL_ALWAYS_SOFTWARE=1 \
 MESA_GL_VERSION_OVERRIDE="${MESA_GL_VERSION_OVERRIDE:-3.3}" java -jar jdk8/demo/liquidglass-ui-demo-jdk8.jar \
 "--page=$n" --frames=22 --no-animation "--screenshot=build/page-$n.png"
done
