# Contributing to Void Laucher

Thank you for considering a contribution.

## Before you start

- Check the [open issues](https://github.com/blessedb0/VoidLauncher/issues).
- For substantial changes, discuss the proposal in an issue before implementation.
- Keep each pull request focused on one goal.
- Preserve copyright notices, attributions and all applicable third-party licenses.

## Engineering guidelines

- Do not change Minecraft startup, authentication, instances, renderers or controls without identifying affected flows.
- JNI, GLFW, SDL, EGL, runtime and native-library changes require build validation and, where possible, Android device testing.
- Do not rename packages, JNI symbols, Android authorities or identifiers without updating all references and planning the migration.
- Never replace dependency URLs with guessed locations. Verify the replacement artifact, version, origin and license first.
- Do not remove a dependency until an alternative is proven to preserve required behavior.
- Do not commit generated APKs, signing keys, passwords, tokens or personal data.

## Pull requests

Include:

1. A summary and motivation.
2. The affected files and modules.
3. Exact build/test commands and their results.
4. Device, Android and Minecraft versions used for testing, where applicable.
5. Screenshots for visual changes.

Use the repository's pull request template. Clearly distinguish tests that passed from tests that were not run.

## Bug reports

Include the device model, Android version, Void Laucher version/build, Minecraft version, loader, reproducible steps and relevant logs. Remove credentials and personal information before uploading logs.

## License

Contributions remain subject to the licenses applicable to the project and modified files. Review [LICENSE](LICENSE) and the third-party notices before submitting changes.
