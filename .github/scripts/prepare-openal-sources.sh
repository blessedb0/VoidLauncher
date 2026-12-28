#!/usr/bin/env bash
set -euo pipefail

ROOT="$(git rev-parse --show-toplevel)"
OBOE="$ROOT/openal_android/oboe"

if [[ ! -d "$OBOE" ]]; then
  echo "Pinned Oboe submodule is missing: $OBOE" >&2
  exit 1
fi

# The launcher builds Oboe from CMake sources only. Its Android demo/test
# projects contain unrelated Gradle wrapper JARs that are not build inputs.
# Keep the root CMake project and the complete public headers/source tree.
git -C "$OBOE" sparse-checkout init --cone
git -C "$OBOE" sparse-checkout set include src

test -f "$OBOE/CMakeLists.txt"
test -f "$OBOE/LICENSE"
test -d "$OBOE/include/oboe"
test -d "$OBOE/src"

if find "$OBOE" -name gradle-wrapper.jar -print -quit | grep -q .; then
  echo "Unexpected Oboe demo Gradle wrapper remains in the sparse source tree." >&2
  exit 1
fi

echo "Prepared pinned Oboe CMake source tree without unrelated demo/test wrappers."
