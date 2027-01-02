# VOID Dynamic Loading Screen — especificação oficial

Status: DIREÇÃO VISUAL CORRIGIDA E OBRIGATÓRIA  
Escopo: experiência exibida após o usuário tocar em **Jogar** e antes de a janela real do Minecraft Java estar pronta.

## Conceito correto

A tela dinâmica é uma experiência de carregamento visual inspirada no próprio Minecraft. Ela acompanha a inicialização real do jogo e cria uma transição imersiva entre o toque em **Jogar** e a primeira imagem da janela real do Minecraft.

Ela NÃO é uma tela de boas-vindas, uma nova Home, uma tela institucional do launcher nem uma cena de cidade futurista.

## Direção visual aprovada

- Universo visual do Minecraft: mundo, blocos, atmosfera, iluminação e linguagem visual compatíveis com o jogo.
- Partículas visíveis e efeitos ambientais integrados à cena.
- Composição imersiva e limpa, com identidade VOID aplicada com moderação.
- Movimento e transições suaves, sem competir com a inicialização.
- Não copiar a tela de carregamento do Mojo/Pojav; a implementação e composição devem ter identidade VOID.
- Não introduzir cidade realista/futurista, arquitetura brutalista urbana, skyline, neon ou estética de trailer genérico. A antiga proposta de cidade está explicitamente REJEITADA e não é requisito do produto.

## Fluxo funcional obrigatório

1. O usuário toca em **Jogar**.
2. O launcher inicia imediatamente a preparação real da instância, ambiente Java/JVM, bibliotecas e renderer.
3. A tela dinâmica é exibida durante esse trabalho, com partículas e visual inspirado no Minecraft.
4. O carregamento visual acompanha o estado real quando houver eventos confiáveis disponíveis. Não inventar porcentagens, contagens regressivas ou etapas concluídas.
5. A janela real do Minecraft assume assim que estiver pronta; a tela dinâmica é encerrada sem atrasar, bloquear ou substituir a janela do jogo.

A tela dinâmica deve existir somente nesse intervalo de inicialização. Não deve aparecer na Home, no editor de instâncias, como overlay persistente ou durante a partida.

## Desempenho e critérios de implementação

- Prioridade máxima: reduzir o tempo real entre tocar em Jogar e apresentar o primeiro frame do Minecraft.
- A animação nunca pode ser uma dependência serial que atrase JVM, renderer ou criação da janela.
- Evitar alocações contínuas, trabalho pesado na UI thread, carregamento redundante de texturas e efeitos caros que prejudiquem o bootstrap.
- Preferir recursos pré-carregados/compactos e animação eficiente; medir impacto em vez de presumir que é gratuito.
- Não reduzir configurações gráficas do Minecraft, distância de renderização, iluminação suave, texturas ou qualidade visual para acelerar o launcher.
- Não declarar melhoria de velocidade sem comparar tempos instrumentados em condições equivalentes.

## Estados e instrumentação

Estados possíveis devem refletir eventos reais, por exemplo: preparação da instância, inicialização do runtime/JVM, inicialização do renderer e preparação da janela do jogo. Só exibir uma etapa quando houver sinal confiável de que ela começou; não simular progresso.

Métricas úteis:
- toque em Jogar → início da preparação;
- início/fim da preparação de runtime;
- início/fim da inicialização da JVM;
- início/fim da preparação do renderer;
- criação da janela;
- primeiro frame real do Minecraft.

## Regra para todos os agentes

Este documento é a fonte oficial da direção visual e funcional da tela dinâmica. Em caso de conflito com prompts, relatórios, mockups ou documentação antiga, esta especificação prevalece. Agentes devem corrigir referências antigas à cidade futurista e não podem reintroduzir essa direção sem aprovação explícita do responsável pelo projeto.

## Fora de escopo

- Cidade noturna/futurista ou cenário urbano como identidade da tela.
- Tela de boas-vindas antes do usuário tocar em Jogar.
- Tela persistente dentro do jogo.
- Temporizadores, porcentagens ou barras que não representem progresso real.
- Efeitos visuais que atrasem o primeiro frame do Minecraft.
