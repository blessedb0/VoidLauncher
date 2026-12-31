<div align="center">

<img src="assets/void-banner.svg" width="100%" alt="VOID Laucher — Minecraft Java on Android">

[![Android CI](https://img.shields.io/github/actions/workflow/status/blessedb0/VoidLauncher/android.yml?branch=void-launcher&style=flat-square&label=Android%20CI)](https://github.com/blessedb0/VoidLauncher/actions/workflows/android.yml)
[![Java tests](https://img.shields.io/github/actions/workflow/status/blessedb0/VoidLauncher/void-java-tests.yml?branch=void-launcher&style=flat-square&label=Java%20tests)](https://github.com/blessedb0/VoidLauncher/actions/workflows/void-java-tests.yml)
[![Stars](https://img.shields.io/github/stars/blessedb0/VoidLauncher?style=flat-square&label=stars)](https://github.com/blessedb0/VoidLauncher/stargazers)
[![License](https://img.shields.io/badge/license-LGPL--3.0-lightgrey?style=flat-square)](LICENSE)
[![Discord](https://img.shields.io/badge/Discord-Community-5865F2?style=flat-square&logo=discord&logoColor=white)](https://discord.gg/XZqdSvHgx6)

**Minecraft: Java Edition • Android • Open source**

[English](README_EN.md) · [Русский](README_RU.md) · [Downloads](https://github.com/blessedb0/VoidLauncher/releases) · [Discord](https://discord.gg/XZqdSvHgx6) · [Documentation](docs/README.md)

</div>

---

## Sobre o projeto

**VOID Laucher** é um projeto open source para instalar, organizar e executar Minecraft: Java Edition em dispositivos Android. O projeto combina uma interface monocromática própria com ferramentas de gerenciamento de instâncias e integração de componentes necessários para a experiência Java no mobile.

A identidade VOID é minimalista: preto, branco, tons neutros e foco na legibilidade. O objetivo técnico é desenvolver implementações e arquitetura próprias sempre que possível, sem remover dependências necessárias nem ignorar licenças.

> **Estado do projeto:** desenvolvimento ativo. A independência técnica está em andamento e a compatibilidade varia conforme aparelho, GPU, drivers, Android, versão do Minecraft e componentes selecionados. Uma build de CI ou teste unitário não equivale a uma validação completa em dispositivo.

## O que o projeto oferece

| Área | Recursos |
| --- | --- |
| Instâncias | Gerenciamento de instâncias e versões do Minecraft |
| Mod loaders | Fluxos de instalação para loaders compatíveis, incluindo Fabric, Quilt e Forge |
| Conteúdo | Catálogo e gerenciamento por instância de mods, modpacks, shaders e pacotes de recursos |
| Controles | Controles de toque personalizáveis |
| Plataforma | Integração Android com runtimes e renderizadores |

A disponibilidade de cada combinação depende da versão do jogo, do dispositivo e dos componentes utilizados. Consulte as notas da versão antes de instalar.

## Downloads e instalação

### Versões publicadas

Acesse **[GitHub Releases](https://github.com/blessedb0/VoidLauncher/releases)** e leia as notas da versão antes de instalar. Não presuma que a versão numericamente mais recente seja adequada para todos os dispositivos.

### Builds de desenvolvimento

1. Abra [Android CI no GitHub Actions](https://github.com/blessedb0/VoidLauncher/actions/workflows/android.yml?query=branch%3Avoid-launcher).
2. Selecione uma execução concluída com sucesso na branch `void-launcher`.
3. Abra a seção **Artifacts** e baixe `app-debug` para obter a variante completa.
4. Extraia o arquivo ZIP e instale o APK no Android.

A variante `app-debug-noruntime` não inclui o runtime Java e não é indicada para a maioria das instalações. Artefatos do Actions são temporários e podem expirar.

**Atenção:** builds de desenvolvimento podem conter regressões. Use-as para testes, não como garantia de estabilidade. Instale arquivos somente das publicações oficiais deste repositório.

## Compilar a partir do código-fonte

### Requisitos

- Git com suporte a submódulos.
- JDK 17.
- Android SDK (compile SDK 36).
- Android NDK 29.0.14206865.
- Gradle Wrapper incluído no repositório.

### Obter o código

```bash
git clone --recurse-submodules https://github.com/blessedb0/VoidLauncher.git
cd VoidLauncher
git checkout void-launcher
git submodule update --init --recursive
```

### Gerar APK de desenvolvimento

Linux/macOS:

```bash
./gradlew :app_void:assembleFullDebug
```

Windows:

```powershell
.\gradlew.bat :app_void:assembleFullDebug
```

APK esperado:

```
app_void/build/outputs/apk/full/debug/app_void-full-debug.apk
```

Para compilar sem o runtime incluído:

```bash
./gradlew :app_void:assembleNoruntimeDebug
```

## Capturas de tela

As capturas oficiais serão adicionadas quando houver imagens recentes obtidas de uma build identificada e validada. O projeto evita publicar mockups como se fossem telas reais do aplicativo.

## Comunidade

<div align="center">

### Entre para a comunidade VOID

Converse, tire dúvidas, compartilhe experiências e acompanhe o desenvolvimento.

[**ENTRAR NO DISCORD OFICIAL**](https://discord.gg/XZqdSvHgx6)

</div>

- [Guia da comunidade](docs/COMMUNITY_GUIDE.md)
- [Suporte e solução de problemas](SUPPORT.md)
- [Roadmap de desenvolvimento](docs/ROADMAP.md)
- [Como contribuir](CONTRIBUTING.md)
- [Código de conduta](CODE_OF_CONDUCT.md)
- [Política de segurança](SECURITY.md)

Se o VOID for útil para você, considere deixar uma estrela no GitHub. Isso ajuda outras pessoas a descobrir o projeto; feedback honesto e contribuições são ainda mais importantes.

## Documentação técnica

A documentação foi separada por assunto para facilitar a navegação:

- [Índice técnico completo](docs/README.md)
- [Status de independência](docs/INDEPENDENCE_STATUS.md)
- [Auditoria de independência](docs/INDEPENDENCE_AUDIT.md)
- [Mapa da arquitetura nativa](docs/NATIVE_INDEPENDENCE_MAP.md)
- [Inventário de dependências externas](docs/EXTERNAL_DEPENDENCIES.md)
- [Procedência e licenças de terceiros](docs/THIRD_PARTY_PROVENANCE.md)
- [Auditoria de desempenho](docs/PERFORMANCE_OPTIMIZATION_AUDIT.md)
- [Registro técnico de erros e validações](docs/ERRORS/README.md)

Os documentos de engenharia podem conter hipóteses, problemas em investigação e registros históricos. Consulte sempre a data, o commit e o resultado de validação antes de interpretar uma anotação como estado atual.

## Estrutura do repositório

| Caminho | Responsabilidade |
| --- | --- |
| `app_void/` | Aplicativo Android e integração principal |
| `assets/` | Identidade visual e recursos públicos |
| `caciocavallo8/`, `caciocavallo17/` | Módulos Gradle de compatibilidade Java |
| `forge_installer/` | Módulo auxiliar de instalação do Forge |
| `openal_android/` | Integração Android de áudio |
| `glfw/`, `mojoexec/`, `sdl/` | Submódulos de componentes nativos e de plataforma |
| `third_party/` | Dependências externas fixadas em revisões específicas |
| `.github/` | Workflows, modelos de issues, agentes e automações |
| `docs/` | Arquitetura, auditorias, migrações e guias |

Submódulos são dependências versionadas separadamente. Não os mova, renomeie ou substitua sem atualizar e validar referências em Git, Gradle, CMake e CI.

## Relatar um problema

Quando o issue tracker estiver habilitado, use os [formulários de Issues](https://github.com/blessedb0/VoidLauncher/issues/new/choose). Se estiver indisponível, procure suporte no [Discord oficial](https://discord.gg/XZqdSvHgx6).

Inclua versão/build do VOID, modelo do aparelho, versão do Android, versão do Minecraft, loader, renderer e passos reproduzíveis. Remova tokens, senhas, dados de conta e informações pessoais dos logs.

## Licenças, créditos e marcas

O código contém implementações próprias, componentes adaptados e bibliotecas de terceiros. Avisos de copyright, textos de licença e atribuições aplicáveis devem permanecer junto aos respectivos componentes.

Consulte [LICENSE](LICENSE), os avisos em `app_void/src/main/assets/licenses`, a [auditoria de independência](docs/INDEPENDENCE_AUDIT.md) e o [inventário de dependências](docs/EXTERNAL_DEPENDENCIES.md).

Projetos de origem e referências incluem [MojoLauncher](https://github.com/MojoLauncher/MojoLauncher) e [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher). A presença dessas referências reconhece a origem e componentes adaptados; não representa afiliação.

Minecraft é uma marca da Mojang Studios. VOID Laucher não é afiliado, associado ou endossado pela Mojang Studios ou Microsoft.
