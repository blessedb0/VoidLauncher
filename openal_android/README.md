# VOID OpenAL Android module

This module builds OpenAL Soft directly from its upstream source and links the
official Oboe source tree. It replaces the prebuilt
`com.github.MojoLauncher:alsoft-android-aar` artifact.

## Pinned sources

- OpenAL Soft 1.24.3: `kcat/openal-soft`
  - Commit: `dc7d7054a5b4f3bec1dc23a42fd616a0847af948`
- Oboe:
  - Commit: `b15f5e39c01a7ada306d959e5129620b145fb8b4`

Both are direct upstream repositories, not MojoLauncher forks. Submodule
revisions are pinned in the parent repository tree.

## Build configuration

The CMake options intentionally preserve the former Android AAR's backend
selection: Oboe and OpenSL ES are required; desktop, SDL, JACK, PulseAudio,
ALSA, PipeWire, and Wave backends are disabled. The NDK builds the library for
the ABIs configured by the launcher.

The module generates an AAR with Prefab enabled and packages the OpenAL Soft,
pffft, fmt, and Oboe license texts under `assets/licenses/`.

## License and source availability

OpenAL Soft is distributed under GNU LGPL 2.0. Oboe is Apache-2.0; the bundled
pffft and fmt components carry their own notices. The source submodules and
this module's build recipe are part of the public VOID repository. Keep the
corresponding source revisions and license files available with every release.
