#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/../../../../.." && pwd)
TMP_DIR=$(mktemp -d)
trap 'rm -rf "$TMP_DIR"' EXIT HUP INT TERM
CC=${CC:-cc}
CFLAGS="-std=c11 -Wall -Wextra -Werror -pedantic"
mkdir -p "$TMP_DIR/lib"
"$CC" -shared -fPIC "$ROOT/app_void/src/test/native/voidruntime_adapter/fake_loader.c" -o "$TMP_DIR/lib/libEGL-test.so"
"$CC" -shared -fPIC "$ROOT/app_void/src/test/native/voidruntime_adapter/fake_loader.c" -o "$TMP_DIR/lib/libGLES-test.so"
"$CC" -shared -fPIC -Wl,-soname,libvulkan.so "$ROOT/app_void/src/test/native/voidruntime_adapter/fake_loader.c" -o "$TMP_DIR/lib/libvulkan.so"
"$CC" $CFLAGS -I"$ROOT/app_void/src/main/jni/voidruntime" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_provider.c" \
  "$ROOT/app_void/src/test/native/void_runtime_provider_test.c" \
  -o "$TMP_DIR/provider-test"
"$CC" $CFLAGS -D_POSIX_C_SOURCE=200809L -pthread \
  -I"$ROOT/app_void/src/main/jni/voidruntime" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_vulkan_config.c" \
  "$ROOT/app_void/src/test/native/void_runtime_vulkan_config_test.c" \
  -o "$TMP_DIR/vulkan-config-test"
"$TMP_DIR/vulkan-config-test"
"$TMP_DIR/provider-test"
"$CC" $CFLAGS -I"$ROOT/app_void/src/main/jni/voidruntime" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_android_namespace.c" \
  "$ROOT/app_void/src/test/native/void_runtime_android_namespace_test.c" \
  -o "$TMP_DIR/android-namespace-test"
"$TMP_DIR/android-namespace-test" "$TMP_DIR/lib/libvulkan.so"
"$CC" $CFLAGS -D_POSIX_C_SOURCE=200809L -pthread \
  -I"$ROOT/app_void/src/main/jni/voidruntime" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_provider.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_loader_backend.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_glfw_loader_adapter.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_loader_api.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_vulkan_loader.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_vulkan_config.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_android_namespace.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_paths.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_gles_client.c" \
  "$ROOT/app_void/src/test/native/void_runtime_gles_client_test.c" \
  -ldl -o "$TMP_DIR/gles-client-test"
"$TMP_DIR/gles-client-test" "$TMP_DIR/lib/libEGL-test.so" "$TMP_DIR/lib/libGLES-test.so"
"$CC" $CFLAGS -pthread \
  -I"$ROOT/app_void/src/main/jni/voidruntime" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_provider.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_loader_backend.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_glfw_loader_adapter.c" \
  "$ROOT/app_void/src/test/native/voidruntime_adapter/void_glfw_loader_adapter_test.c" \
  -ldl -o "$TMP_DIR/adapter-test"
LD_LIBRARY_PATH="$TMP_DIR/lib${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}" \
  "$TMP_DIR/adapter-test" "$TMP_DIR/lib/libEGL-test.so"
"$CC" $CFLAGS -D_POSIX_C_SOURCE=200809L -pthread \
  -I"$ROOT/app_void/src/main/jni/voidruntime" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_provider.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_loader_backend.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_glfw_loader_adapter.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_loader_api.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_vulkan_loader.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_paths.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_vulkan_config.c" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_android_namespace.c" \
  "$ROOT/app_void/src/test/native/void_runtime_loader_api_test.c" \
  -Wl,--wrap=dlopen -ldl -o "$TMP_DIR/loader-api-test"
LD_LIBRARY_PATH="$TMP_DIR/lib${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}" \
  "$TMP_DIR/loader-api-test" "$TMP_DIR/lib/libEGL-test.so"
"$CC" $CFLAGS -pthread -I"$ROOT/app_void/src/test/native/stubs" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_vulkan_hook.c" \
  "$ROOT/app_void/src/test/native/void_runtime_vulkan_hook_test.c" \
  -o "$TMP_DIR/vulkan-hook-test"
"$TMP_DIR/vulkan-hook-test"
"$CC" $CFLAGS -pthread \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_fopen_hook.c" \
  "$ROOT/app_void/src/test/native/void_runtime_fopen_hook_test.c" \
  -o "$TMP_DIR/fopen-hook-test"
"$CC" $CFLAGS -D_POSIX_C_SOURCE=200809L -pthread \
  -I"$ROOT/app_void/src/main/jni/voidruntime" \
  "$ROOT/app_void/src/main/jni/voidruntime/void_runtime_library_overrides.c" \
  "$ROOT/app_void/src/test/native/void_runtime_library_overrides_test.c" \
  -o "$TMP_DIR/library-overrides-test"
"$TMP_DIR/library-overrides-test"
"$TMP_DIR/fopen-hook-test"
