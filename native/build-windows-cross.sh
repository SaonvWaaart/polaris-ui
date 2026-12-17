#!/bin/sh
# Cross-build the x64 Windows WGL/JAWT backend using clang and lld-link.
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
: "${JAVA_HOME:=$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")}"
BUILD="$ROOT/build/windows-native"
mkdir -p "$BUILD/include" resources/natives/windows-x64
printf '/* jni.h does not require stdio declarations for this C translation unit. */\n' > "$BUILD/include/stdio.h"
cat > "$BUILD/include/jni_md.h" <<'EOF'
#ifndef _JAVASOFT_JNI_MD_H_
#define _JAVASOFT_JNI_MD_H_
#define JNIEXPORT __declspec(dllexport)
#define JNIIMPORT __declspec(dllimport)
#define JNICALL __stdcall
typedef long jint;
typedef __int64 jlong;
typedef signed char jbyte;
#endif
EOF
printf 'LIBRARY KERNEL32.dll\nEXPORTS\nLoadLibraryW\nLoadLibraryExW\nGetProcAddress\nGetLastError\n' > "$BUILD/kernel32.def"
printf 'LIBRARY GDI32.dll\nEXPORTS\nChoosePixelFormat\nSetPixelFormat\nGetPixelFormat\nDescribePixelFormat\nSwapBuffers\n' > "$BUILD/gdi32.def"
printf 'LIBRARY USER32.dll\nEXPORTS\nGetDesktopWindow\nGetDC\nReleaseDC\nGetClientRect\n' > "$BUILD/user32.def"
for name in kernel32 gdi32 user32; do
 lld-link /lib /machine:x64 "/def:$BUILD/$name.def" "/out:$BUILD/$name.lib"
done
clang --target=x86_64-pc-windows-msvc -std=c11 -O2 -DLG_NO_CRT -fno-stack-protector -fno-builtin -Wno-incompatible-pointer-types \
 -I"$BUILD/include" -I"$JAVA_HOME/include" -c native/renderer.c -o "$BUILD/renderer.obj"
lld-link /dll /noentry /nodefaultlib /machine:x64 /dynamicbase /nxcompat \
 "/out:$ROOT/resources/natives/windows-x64/liquidglass-ui.dll" \
 "$BUILD/renderer.obj" "$BUILD/kernel32.lib" "$BUILD/gdi32.lib" "$BUILD/user32.lib"
echo 'Built resources/natives/windows-x64/liquidglass-ui.dll (not a Windows runtime test).'
