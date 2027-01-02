#!/bin/sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
CMAKE="$ROOT/app_void/src/main/jni/CMakeLists.txt"
GLFW_BUILD_PATCH="$ROOT/app_void/src/main/jni/patches/apply-glfw-build-boundary.cmake"
SDL_BUILD_PATCH="$ROOT/app_void/src/main/jni/patches/apply-sdl-build-boundary.cmake"
MODULES="$ROOT/.gitmodules"
SETTINGS="$ROOT/settings.gradle"
GLFW_BUILD_PATCH_MARKER="VOID_GLFW_MOJOEXEC_DEPENDENCY_REMOVED"
RENDERER="$ROOT/app_void/src/main/java/git/artdeell/voidlauncher/game/renderer/spec/VoidGLESRenderSpec.java"
MESA_RENDERER="$ROOT/app_void/src/main/java/git/artdeell/voidlauncher/game/renderer/spec/VoidMesaRenderSpec.java"
VOID_PLATFORM="$ROOT/app_void/src/main/java/git/blessed/voidlauncher/platform/Platform.java"
VOID_CONCURRENCY="$ROOT/app_void/src/main/java/git/blessed/voidlauncher/concurrent"
VOID_RUNTIME_BRIDGE="$ROOT/app_void/src/main/java/git/artdeell/voidruntime/VoidRuntimeBridge.java"

# CMake intentionally mentions upstream MojoExec tokens inside patch scripts
# that rewrite pinned GLFW source. Only reject active target/submodule wiring.
if grep -Eq '^[[:space:]]*add_subdirectory\(mojoexec\)|^[[:space:]]*target_.*\(mojoexec|void_require_submodule_revision\("mojoexec"' "$CMAKE"; then
    echo "The Android native build still configures or links the MojoExec target" >&2
    exit 1
fi

if grep -qi 'mojoexec' "$MODULES"; then
    echo "The MojoExec source submodule is still registered" >&2
    exit 1
fi

if grep -Eq "^[[:space:]]*include .*mojoexec" "$SETTINGS" ||
   grep -qi 'mojoexec' "$ROOT/app_void/build.gradle" "$ROOT/build.gradle"; then
    echo "Gradle still includes a MojoExec project dependency" >&2
    exit 1
fi

if ! grep -q "$GLFW_BUILD_PATCH_MARKER" "$SETTINGS"; then
    echo "Root settings do not patch the pinned GLFW MojoExec Gradle dependency" >&2
    exit 1
fi

if ! grep -q 'package git.blessed.voidlauncher.platform;' "$VOID_PLATFORM" ||
   ! grep -q 'git.blessed.voidlauncher.platform.Platform' "$VOID_RUNTIME_BRIDGE"; then
    echo "VOID platform implementation or runtime bridge is not rooted in the VOID namespace" >&2
    exit 1
fi

if grep -Eq 'git\\.artdeell\\.mojo\\.Tools|git\\.artdeell\\.mojo\\.utils\\.lifecycle\\.ContextExecutor|Tools\\.runOnUiThread|ContextExecutor\\.executeActivity' "$VOID_PLATFORM"; then
    echo "VOID platform implementation still delegates main-thread dispatch to legacy Mojo utilities" >&2
    exit 1
fi

for source in VoidMainThread.java VoidContextExecutor.java VoidContextExecutorTask.java VoidActivityRunnable.java; do
    grep -q '^package git.blessed.voidlauncher.concurrent;' "$VOID_CONCURRENCY/$source" || { echo "Missing Blessed concurrency implementation: $source" >&2; exit 1; }
done
if grep -Eq 'git.artdeell.voidlauncher.concurrent.Void(MainThread|ContextExecutor)' "$VOID_PLATFORM" "$ROOT/app_void/src/main/java/git/artdeell/voidlauncher/VoidApplication.java"; then
    echo "Migrated VOID entry points still import legacy concurrency adapters" >&2
    exit 1
fi

if grep -q 'git.artdeell.mojo.game.platform.Platform' "$VOID_RUNTIME_BRIDGE"; then
    echo "VOID runtime bridge still targets the legacy platform class" >&2
    exit 1
fi

if grep -Eq 'MojoExec|mojoexec' "$RENDERER" "$MESA_RENDERER"; then
    echo "A VOID renderer still depends on the MojoExec Java loader" >&2
    exit 1
fi

if grep -Eq 'git\.artdeell\.mojo\.(Tools|game\.renderer\.extra\.GLESProvider|game\.renderer\.def\.Renderers)' "$RENDERER" "$MESA_RENDERER"; then
    echo "A VOID renderer still consumes legacy Mojo utility/provider/identifier classes" >&2
    exit 1
fi

grep -q '^package git.blessed.voidlauncher.renderer;' "$ROOT/app_void/src/main/java/git/blessed/voidlauncher/renderer/VoidGLESProvider.java"
grep -q '^package git.blessed.voidlauncher.renderer;' "$ROOT/app_void/src/main/java/git/blessed/voidlauncher/renderer/VoidRenderers.java"

grep -q 'add_library(voidruntime SHARED' "$CMAKE"
grep -q 'target_link_libraries(voidruntime PRIVATE log)' "$CMAKE"
grep -q 'add_library(voidlinkerhook SHARED' "$CMAKE"
grep -q 'apply-glfw-build-boundary.cmake' "$CMAKE"
grep -q 'VOID_GLFW_ANDROID_BUILD_BOUNDARY' "$GLFW_BUILD_PATCH"
grep -q 'apply-sdl-build-boundary.cmake' "$CMAKE"
grep -q 'VOID_SDL_ANDROID_EXPORT_BOUNDARY' "$SDL_BUILD_PATCH"
grep -q 'target_link_libraries(glfw PRIVATE voidruntime)' "$CMAKE"
grep -q 'target_include_directories(glfw PRIVATE "${CMAKE_CURRENT_LIST_DIR}/voidruntime")' "$CMAKE"
grep -q 'add_library(voidrt SHARED' "$CMAKE"
grep -q 'target_link_libraries(voidrt PRIVATE log voidruntime)' "$CMAKE"
if grep -Eq 'mojort|libmojort' "$CMAKE" "$ROOT/app_void/src/main/java"; then
    echo "Legacy mojort runtime library name remains in active build or Java sources" >&2
    exit 1
fi

echo "VOID runtime build boundary: no MojoExec target, submodule, Gradle project or GLES renderer fallback."
