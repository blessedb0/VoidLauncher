# Contributing to Void Laucher

Thank you for considering a contribution. Reproducible bug reports, documentation, tests and focused pull requests are all valuable.

## Before you start

- Check repository Issues when the tracker is enabled; if it is unavailable, use the [official Discord](https://discord.gg/XZqdSvHgx6) to talk with the community.
- Discuss substantial proposals with maintainers before implementation.
- Keep each pull request focused on one goal.
- Read the [Code of Conduct](CODE_OF_CONDUCT.md).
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
6. Known limitations and compatibility risks.

Use the [pull request template](.github/PULL_REQUEST_TEMPLATE.md). Clearly distinguish tests that passed from tests that were not run.

## Bug reports

Include the device model, Android version, Void Laucher version/build, Minecraft version, loader, reproducible steps and relevant logs. Remove credentials and personal information before uploading logs.

The repository's issue forms are prepared, but issue tracker availability depends on GitHub repository settings. If it is unavailable, ask for support in the [official Discord](https://discord.gg/XZqdSvHgx6). A Discord message is not automatically a tracked engineering ticket.

## License

Contributions remain subject to the licenses applicable to the project and modified files. Review [LICENSE](LICENSE) and the third-party notices before submitting changes.
