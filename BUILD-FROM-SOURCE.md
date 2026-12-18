# Build PolarisUI 2.4.5 from source

This repository contains the Java version of the PolarisUI SDK, including
its C/JNI native renderer, GLSL shaders, examples, and tests. The independent
C++ SDK and the Cloudflare website are not included. The public SDK release
is available at <https://ui.polarise.lol/download>.

The project source is available under the [MIT License](LICENSE). Third-party
materials keep their separate licenses; see the
[third-party notices](THIRD-PARTY-NOTICES.md). The earlier SDK terms are
archived in `licenses/` and do not govern this MIT source publication.

1. Install a JDK. For both targets, use JDK 21 or later. Java 8 needs only
   the `8` build target.
2. Build the bundled native renderer **before** building Java JARs that need
   to open a window. Linux x64 needs a C compiler and X11 development headers:
   `sh native/build-linux.sh`. Windows x64 can use `native\build-windows.cmd`
   in a suitable Visual Studio Developer Command Prompt. The native shader
   runtime needs an OpenGL 3.3+ driver.
3. Run `sh build.sh all` on Linux, or `build.cmd all` on Windows. This compiles
   the two Java targets, source JARs and examples. Generated binaries belong
   in the build output, not in source control.
4. Run the logic suite with `sh tests/run-logic.sh`. To open the Linux
   desktop demo after building the native renderer, run
   `java -jar jdk21/demo/liquidglass-ui-demo-jdk21.jar` in a graphical session.
   For separate window/GPU checks see the scripts under `tests/`.

The SDK's source includes the original documentation and notices. The
repo omits generated Javadoc, demonstration images and all compiled
binaries. The existing build produces the binaries locally.

## Continuous integration (headless)

The GitHub Actions workflow compiles the Java sources with JDK 21 using both `--release 8` and `--release 21`, then runs `LogicTest` in headless mode on Linux and Windows. It does not build the native renderer or verify GPU, shader or window rendering. The native and graphical checks remain separate.

To reproduce locally with a POSIX shell and JDK 21:

```sh
out=build/ci-8
mkdir -p "$out"
find src/main/java -name '*.java' -type f | sort > "$out/sources.txt"
javac --release 8 -encoding UTF-8 -d "$out" @"$out/sources.txt"
javac --release 8 -encoding UTF-8 -cp "$out" -d "$out" tests/LogicTest.java
java -Djava.awt.headless=true -cp "$out" LogicTest
```

Repeat with release 21 and a different output directory. No OpenGL driver or external network access is needed for these logic checks.