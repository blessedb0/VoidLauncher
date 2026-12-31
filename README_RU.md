<div align="center">

<img src="assets/void-banner.svg" width="100%" alt="VOID Laucher — Minecraft Java на Android">

[![Android CI](https://img.shields.io/github/actions/workflow/status/blessedb0/VoidLauncher/android.yml?branch=void-launcher&style=flat-square&label=Android%20CI)](https://github.com/blessedb0/VoidLauncher/actions/workflows/android.yml)
[![Звёзды](https://img.shields.io/github/stars/blessedb0/VoidLauncher?style=flat-square&label=stars)](https://github.com/blessedb0/VoidLauncher/stargazers)
[![Лицензия](https://img.shields.io/badge/license-LGPL--3.0-lightgrey?style=flat-square)](LICENSE)
[![Discord](https://img.shields.io/badge/Discord-Community-5865F2?style=flat-square&logo=discord&logoColor=white)](https://discord.gg/XZqdSvHgx6)

**Minecraft: Java Edition • Android • Open source**

[Português](README.md) · [English](README_EN.md) · [Скачать](https://github.com/blessedb0/VoidLauncher/releases) · [Discord](https://discord.gg/XZqdSvHgx6) · [Документация](docs/README.md)

</div>

---

## О проекте

**VOID Laucher** — open-source проект для установки, организации и запуска Minecraft: Java Edition на Android. Проект сочетает собственный монохромный интерфейс с инструментами управления игровыми экземплярами и необходимыми платформенными интеграциями.

Проект находится в активной разработке. Техническая независимость развивается постепенно; совместимость зависит от устройства, GPU, драйверов, версии Android, Minecraft и выбранных компонентов. Успешная CI-сборка или unit-тест сами по себе не подтверждают работу на каждом устройстве.

## Возможности

- Управление игровыми экземплярами и версиями Minecraft.
- Процессы установки совместимых загрузчиков, включая Fabric, Quilt и Forge.
- Каталог и управление модами, сборками, шейдерами и пакетами ресурсов.
- Настраиваемое сенсорное управление.
- Интеграция Android с runtime и графическими рендерерами.

Совместимость зависит от конфигурации. Перед установкой прочитайте примечания к выпуску.

## Загрузки и сборки

- [Опубликованные версии](https://github.com/blessedb0/VoidLauncher/releases)
- [Тестовые сборки GitHub Actions](https://github.com/blessedb0/VoidLauncher/actions/workflows/android.yml)

Тестовые сборки могут содержать ошибки и не являются гарантией стабильности. Используйте только файлы из официального репозитория.

## Сообщество

Присоединяйтесь к официальному [Discord VOID Laucher](https://discord.gg/XZqdSvHgx6), чтобы задавать вопросы, делиться опытом и следить за разработкой.

- [Руководство сообщества](docs/COMMUNITY_GUIDE.md)
- [План разработки](docs/ROADMAP.md)
- [Техническая документация](docs/README.md)
- [Правила участия](CODE_OF_CONDUCT.md)

## Сборка из исходного кода

Требования: Git с поддержкой submodules, JDK 17, Android SDK, Android NDK 29.0.14206865.

```bash
git clone --recurse-submodules https://github.com/blessedb0/VoidLauncher.git
cd VoidLauncher
git checkout void-launcher
git submodule update --init --recursive
./gradlew :app_void:assembleFullDebug
```

APK:

```
app_void/build/outputs/apk/full/debug/app_void-full-debug.apk
```

## Лицензии и происхождение

В проекте есть собственные реализации, адаптированные компоненты и сторонние библиотеки. Сохраняйте все необходимые уведомления об авторских правах и лицензиях.

См. [LICENSE](LICENSE), [аудит независимости](docs/INDEPENDENCE_AUDIT.md) и [инвентарь зависимостей](docs/EXTERNAL_DEPENDENCIES.md).

Minecraft является товарным знаком Mojang Studios. VOID Laucher не связан с Mojang Studios или Microsoft.
