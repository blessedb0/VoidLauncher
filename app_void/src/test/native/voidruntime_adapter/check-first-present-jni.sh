#!/bin/sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/../../../../.." && pwd)
TMP_DIR=$(mktemp -d)
trap 'rm -rf "$TMP_DIR"' EXIT HUP INT TERM

JAVAC=$(command -v javac)
JAVA=$(command -v java)
JAVA_HOME=$(dirname "$(dirname "$(readlink -f "$JAVAC")")")
JNI_INCLUDE="$JAVA_HOME/include"
JNI_PLATFORM_INCLUDE="$JNI_INCLUDE/linux"

if [ ! -f "$JNI_INCLUDE/jni.h" ] || [ ! -f "$JNI_PLATFORM_INCLUDE/jni_md.h" ]; then
    echo "A JDK with JNI headers is required for the first-presentation host regression" >&2
    exit 1
fi

mkdir -p "$TMP_DIR/classes"
"$JAVAC" -Xlint:all -Werror -d "$TMP_DIR/classes" \
    "$ROOT/app_void/src/test/native/voidruntime_adapter/first-present-jni/git/artdeell/voidruntime/VoidRuntimeBridge.java" \
    "$ROOT/app_void/src/test/native/voidruntime_adapter/first-present-jni/git/artdeell/voidruntime/FakeActivity.java" \
    "$ROOT/app_void/src/test/native/voidruntime_adapter/first-present-jni/git/artdeell/voidruntime/FirstPresentJniTest.java"

"${CC:-cc}" -std=c11 -Wall -Wextra -Werror -pedantic -fPIC -shared -pthread \
    -I"$JNI_INCLUDE" -I"$JNI_PLATFORM_INCLUDE" \
    -I"$ROOT/app_void/src/main/jni/voidruntime" \
    "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_first_present_jni.c" \
    "$ROOT/app_void/src/test/native/voidruntime_adapter/first-present-jni-driver.c" \
    -o "$TMP_DIR/libvoid-first-present-test.so"

"$JAVA" -Dvoid.test.library="$TMP_DIR/libvoid-first-present-test.so" \
    -cp "$TMP_DIR/classes" git.artdeell.voidruntime.FirstPresentJniTest
