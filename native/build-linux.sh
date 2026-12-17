#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
: "${JAVA_HOME:=$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")}"
mkdir -p resources/natives/linux-x64
cc -std=c11 -O2 -Wall -Wno-unused-variable -Wno-misleading-indentation -shared -fPIC \
 -I"$JAVA_HOME/include" -I"$JAVA_HOME/include/linux" native/renderer.c -ldl -lX11 \
 -o resources/natives/linux-x64/libliquidglass-ui.so
