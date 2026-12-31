# GitHub repository settings — maintainer checklist

This checklist records repository-level settings that require GitHub administration access. It is intentionally separate from source-code changes: README badges and issue templates cannot enable repository features by themselves.

Repository: https://github.com/blessedb0/VoidLauncher  
Required development branch: void-launcher  
Official Discord: https://discord.gg/XZqdSvHgx6

## Suggested repository description

Open-source Android launcher project for Minecraft: Java Edition, focused on instance management and a mobile-first experience.

This wording describes the project without claiming complete technical independence or universal compatibility.

## Suggested GitHub Topics

Replace the misspelled topic `laucher` with `launcher`. Suggested topics:

- android
- android-app
- minecraft
- minecraft-java
- minecraft-launcher
- java
- kotlin
- open-source
- fabric
- forge
- quilt
- modded-minecraft

Keep only topics that accurately describe the current repository. Do not add unrelated trending topics for reach.

## Features to enable

### Issues

The repository currently reports Issues disabled. Enable Issues if maintainers can review incoming reports.

The repository already contains structured forms for bug reports and feature requests. The forms request device/build details and reproducible steps, and warn users not to upload credentials or personal data.

### Discussions

Discussions are currently disabled. Enable them only when maintainers are ready to moderate and answer community posts.

Suggested categories after enabling:

- Announcements — maintainer-only project news.
- Q&A — installation and usage questions.
- Ideas — feature proposals, without implying commitments.
- Show and tell — community setups, screenshots and experiences.
- Development — technical discussion that does not belong in a bug report.

### Security

Enable private vulnerability reporting in the Security tab if available. Keep security reports out of public Discord channels and public issues until maintainers have assessed the report.

### Homepage

Suggested homepage: https://discord.gg/XZqdSvHgx6

The Discord invite is also linked in all primary README language versions and the support/community guides.

## Verification checklist

- [ ] Repository description updated.
- [ ] Misspelled `laucher` topic removed and `launcher` added.
- [ ] Relevant Minecraft/Android/Java topics reviewed.
- [ ] Homepage points to the official community or project landing page.
- [ ] Issues enabled and bug/feature forms tested.
- [ ] Discussions enabled only if moderation is staffed.
- [ ] Private vulnerability reporting enabled, if available.
- [ ] README language links, release links and Discord invite tested.

## Why these settings are not changed by this documentation commit

The connected GitHub actions available for this work can read repository metadata and create/update repository files. They do not expose a repository-settings mutation action for description, homepage, topics, Issues or Discussions. These settings must be changed by a repository administrator in GitHub's repository settings UI.
