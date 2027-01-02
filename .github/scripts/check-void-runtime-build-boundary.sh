#!/bin/sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
CMAKE="$ROOT/app_void/src/main/jni/CMakeLists.txt"
MODULES="$ROOT/.gitmodules"
SETTINGS="$ROOT/settings.gradle"

if grep -Eq 'add_subdirectory\(mojoexec\)|target_(link_libraries|include_directories|sources)\(mojoexec|void_require_submodule_revision\("mojoexec"' "$CMAKE"; then
    echo "The Android native build still configures or links the MojoExec target" >&2
    exit 1
fi

if grep -Eq '^\[submodule "mojoexec"\]|^[[:space:]]*path = mojoexec
grep -q 'add_library(voidruntime SHARED' "$CMAKE"
grep -q 'add_library(voidlinkerhook SHARED' "$CMAKE"
grep -q 'target_link_libraries(glfw PRIVATE voidruntime)' "$CMAKE"
grep -q 'target_link_libraries(mojort PRIVATE log voidruntime)' "$CMAKE"

RENDERER="$ROOT/app_void/src/main/java/git/artdeell/voidlauncher/game/renderer/spec/VoidGLESRenderSpec.java"
if grep -Eq 'MojoExec|mojoexec|git\\.artdeell\\.mojoexec' "$RENDERER"; then
    echo "VOID GLES renderer still depends on the MojoExec Java loader" >&2
    exit 1
fi

echo "VOID runtime build boundary: no MojoExec target or submodule; VOID loader targets remain wired."
 "$MODULES"; then
    echo "The MojoExec source submodule is still registered" >&2
    exit 1
fi

if grep -Eq "include[[:space:]].*mojoexec|project\\(['\"]:mojoexec" "$SETTINGS" "$ROOT/app_void/build.gradle" "$ROOT/build.gradle"; then
    echo "Gradle still includes a MojoExec project dependency" >&2
    exit 1
fi

grep -q 'add_library(voidruntime SHARED' "$CMAKE"
grep -q 'add_library(voidlinkerhook SHARED' "$CMAKE"
grep -q 'target_link_libraries(glfw PRIVATE voidruntime)' "$CMAKE"
grep -q 'target_link_libraries(mojort PRIVATE log voidruntime)' "$CMAKE"

RENDERER="$ROOT/app_void/src/main/java/git/artdeell/voidlauncher/game/renderer/spec/VoidGLESRenderSpec.java"
if grep -Eq 'MojoExec|mojoexec|git\\.artdeell\\.mojoexec' "$RENDERER"; then
    echo "VOID GLES renderer still depends on the MojoExec Java loader" >&2
    exit 1
fi

echo "VOID runtime build boundary: no MojoExec target or submodule; VOID loader targets remain wired."
