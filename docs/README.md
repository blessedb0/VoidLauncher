# Documentação técnica do Void Laucher

Este diretório reúne a documentação de arquitetura, dependências, independência técnica, migrações e manutenção. Esta página é o ponto de entrada para quem está conhecendo o repositório.

**Fonte principal de estado:** [INDEPENDENCE_STATUS.md](INDEPENDENCE_STATUS.md) registra o estado de independência e deve ser consultado antes de usar relatórios antigos como referência atual.

## Comece por aqui

- [Status de independência](INDEPENDENCE_STATUS.md) — acompanhamento principal do trabalho, componentes e pendências.
- [Auditoria de independência](INDEPENDENCE_AUDIT.md) — inventário e análise das áreas que ainda dependem de código adaptado ou externo.
- [Mapa de arquitetura nativa](NATIVE_INDEPENDENCE_MAP.md) — visão dos componentes e limites da camada nativa.
- [Dependências externas](EXTERNAL_DEPENDENCIES.md) — inventário das bibliotecas e integrações externas.
- [Procedência de terceiros](THIRD_PARTY_PROVENANCE.md) — origem, revisão e atribuições de componentes externos.

## Arquitetura e camada nativa

- [Mapa da API MojoExec](MOJOEXEC_API_MAP.md) — interfaces e pontos de integração existentes.
- [Auditoria da fonte fixada do MojoExec](MOJOEXEC_PINNED_SOURCE_AUDIT.md) — análise da revisão upstream incorporada.
- [Especificação de substituição do MojoExec](MOJOEXEC_REPLACEMENT_SPEC.md) — escopo e requisitos para substituições próprias.
- [Análise de migração do GLFW](GLFW_MIGRATION_ANALYSIS.md) — dependências, integração e possibilidades de migração.

## Plataforma, runtime e gráficos

- [Migração de identidade Android](ANDROID_IDENTITY_MIGRATION.md) — identificadores e namespace Android.
- [Auditoria de visibilidade de pacotes Android](ANDROID_PACKAGE_VISIBILITY_AUDIT.md) — comportamento e requisitos de visibilidade.
- [Migração do feed de runtimes Java](JRE_RUNTIME_FEED_MIGRATION.md) — distribuição e integração de runtimes.
- [Migração do VOID Mesa](MESA_VOID_MIGRATION.md) — integração do subsistema gráfico Mesa.

## Desempenho

- [Auditoria de otimização de desempenho](PERFORMANCE_OPTIMIZATION_AUDIT.md) — gargalos identificados e áreas de otimização.
- [Auditoria de desempenho e origem do LTW](LTW_PERFORMANCE_AUDIT.md) — inspeção do hot path de EGL, caminhos de upload/readback e migração do AAR.

## Desenvolvimento e continuidade

- [Guia do projeto para assistentes](CHATGPT_PROJECT_GUIDE.md) — contexto operacional e regras para agentes de desenvolvimento.
- [Continuidade de sessão](SESSION_HANDOFF.md) — notas para transferir trabalho em andamento entre sessões; confirme sempre o código e os commits atuais antes de agir.
- [Documentação da equipe](team/) — materiais complementares da equipe.

## Como interpretar os documentos

- O status principal é mantido em INDEPENDENCE_STATUS.md. Auditorias com datas no nome, como INDEPENDENCE_DEEP_SCAN_2026-12-25.md, são fotografias históricas e não substituem o status atual.
- Especificações descrevem objetivos e requisitos; não significam que uma implementação já foi concluída.
- Um componente listado como upstream, adaptado ou submódulo não deve ser descrito como implementação original do VOID.
- Preserve avisos de copyright, licenças e atribuições ao reorganizar ou substituir componentes.

## Estrutura dos arquivos

Os documentos existentes permanecem neste diretório para preservar links históricos usados pelo README, pela automação e por colaboradores. A organização temática acima fornece um índice sem mover arquivos nem alterar caminhos consumidos pelo projeto.
