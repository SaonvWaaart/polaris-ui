#!/bin/sh
set -eu
cd "$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
mkdir -p build/tools
javac -encoding UTF-8 -source 8 -target 8 -Xlint:-options -d build/tools tools/BuildDocs.java
java -cp build/tools BuildDocs
