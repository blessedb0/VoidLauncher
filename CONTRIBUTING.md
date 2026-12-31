# Contribuindo com o Void Laucher

Obrigado por considerar uma contribuição. O projeto recebe relatos reproduzíveis, documentação, testes e pull requests focados.

## Antes de começar

- Consulte as Issues quando o rastreador estiver habilitado; se estiver indisponível, use o [Discord oficial](https://discord.gg/XZqdSvHgx6) para conversar com a comunidade.
- Para mudanças grandes, apresente a proposta aos mantenedores antes de começar.
- Mantenha cada pull request focado em um objetivo.
- Leia o [Código de Conduta](CODE_OF_CONDUCT.md).
- Preserve avisos de copyright, atribuições e licenças de todos os componentes.

## Diretrizes técnicas

- Não altere inicialização do Minecraft, autenticação, instâncias, renderizadores ou controles sem identificar os fluxos afetados.
- Mudanças em JNI, GLFW, SDL, EGL, runtime ou bibliotecas nativas exigem validação de build e, quando possível, teste em dispositivo Android.
- Não renomeie pacotes, símbolos JNI, autoridades Android ou identificadores sem atualizar todos os pontos de referência e planejar a migração.
- Não substitua URLs de dependências por endereços presumidos. O artefato substituto precisa existir, ser versionado e ter origem/licença verificadas.
- Não remova dependências antes de comprovar que a alternativa mantém o comportamento.
- Não inclua APKs gerados, keystores, senhas, tokens ou dados pessoais.

## Pull requests

Inclua:

1. Resumo da mudança e motivação.
2. Arquivos ou módulos afetados.
3. Comandos de build/teste executados e resultados.
4. Dispositivo/Android/Minecraft usados nos testes, quando aplicável.
5. Capturas de tela para alterações visuais.
6. Limitações conhecidas e riscos de compatibilidade.

Use o [modelo de Pull Request](.github/PULL_REQUEST_TEMPLATE.md). Diferencie claramente testes aprovados de testes que não foram executados.

## Relatos de bugs

Informe dispositivo, versão do Android, build do Void Laucher, versão do Minecraft, loader, passos para reproduzir e logs sem dados pessoais. Nunca publique tokens, senhas, dados de conta ou chaves privadas.

O formulário de Issues está preparado no repositório, mas a disponibilidade do rastreador depende das configurações do GitHub. Se estiver indisponível, procure suporte no [Discord oficial](https://discord.gg/XZqdSvHgx6). Uma mensagem no Discord não é automaticamente um ticket de engenharia.

## Licença

As contribuições permanecem sujeitas às licenças aplicáveis ao projeto e aos arquivos modificados. Consulte [LICENSE](LICENSE) e os avisos de terceiros.
