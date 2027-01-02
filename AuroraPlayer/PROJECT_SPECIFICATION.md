Vou estruturar o projeto como um **documento mestre de desenvolvimento (Project Specification)**, pensado para ser entregue a uma IA de programação, como Cursor, Claude Code, ChatGPT Work ou outra ferramenta de desenvolvimento assistido.

O documento explicará não apenas o que construir, mas também como implementar, quais tecnologias utilizar, como organizar os arquivos, como testar e quais critérios determinam que cada funcionalidade está concluída.

# **Aurora Player — Documento mestre do projeto**

# **Aurora Player**

Especificação principal

[Windows 11�̈�ʃ��\[�U�\[�����ɐV�����u�������v�Ɓu���f�B�A�v���C���\[�v��񋟊J�n - ITmedia PC USER](https://images.openai.com/static-rsc-4/_wnfnOQOHOPuSWKwBwT_HcvKjOa3EM5dk_nQ3d76ull_E1hH0wdzNRzB5j-D00Y_8-G6qtkLxyx51K_fiJ6K08BVdTY0TIiFSmDlIQCVl7gq5p3HIeo0T7qojT5dyOWbFm46hUKdvdoBADcQjnZWrqCO-qonV4kV6KVVvNWxP1E?purpose=inline)

[itmedia.co.jp](https://www.itmedia.co.jp/pcuser/articles/2202/16/news188.html?utm_source=chatgpt.com)

Projeto: reprodutor multimídia para Windows 11

| Propriedade     | Definição                       |
| --------------- | ------------------------------- |
| Nome            | Aurora Player                   |
| Plataforma      | Windows 11 x64                  |
| Linguagem       | Kotlin                          |
| Interface       | Compose Multiplatform           |
| Design          | Windows 11 Fluent Design        |
| Distribuição    | Portátil, sem instalação        |
| Formato         | Pasta ZIP com executável `.exe` |
| Desenvolvimento | Completo, por etapas            |
| Idioma inicial  | Português brasileiro            |

# **1. Objetivo principal**

Desenvolver um aplicativo desktop de reprodução multimídia chamado Aurora Player, destinado ao Windows 11.

O aplicativo deverá permitir que o usuário organize, visualize e reproduza arquivos locais de áudio e vídeo em uma interface moderna, intuitiva e visualmente consistente com o Windows 11.

O projeto deverá priorizar:

- Experiência de utilização fluida.
- Interface moderna e responsiva.
- Reprodução multimídia confiável.
- Organização inteligente da biblioteca local.
- Baixo consumo de recursos sempre que possível.
- Independência de instalações externas.
- Arquitetura modular e fácil manutenção.

**Finalidade:** oferecer uma alternativa moderna aos reprodutores multimídia tradicionais, reunindo música, vídeos e gerenciamento de biblioteca em um único aplicativo.

# **2. Requisitos obrigatórios**

A IA responsável pelo desenvolvimento deverá obedecer às seguintes regras.

## **2.1 Plataforma e distribuição**

- Desenvolver exclusivamente para Windows 11 x64 inicialmente.
- Utilizar Kotlin e Compose Multiplatform.
- Não utilizar Visual Studio como requisito.
- Não exigir instalação de Java no computador do usuário.
- Não exigir instalação de VLC, MPV ou codecs externos.
- Incluir runtime Java e dependências nativas necessárias.
- Gerar um executável próprio chamado `AuroraPlayer.exe`.
- Distribuir o aplicativo em uma pasta portátil compactada em ZIP.
- Permitir execução após extrair a pasta, sem instalador.

O desenvolvimento poderá utilizar ferramentas instaladas no computador do desenvolvedor, mas o produto final deverá ser independente delas.

## **2.2 Identidade visual**

Adotar Windows 11 Fluent Design como referência principal.

[Windows 11�̈�ʃ��\[�U�\[�����ɐV�����u�������v�Ɓu���f�B�A�v���C���\[�v��񋟊J�n - ITmedia PC USER](https://images.openai.com/static-rsc-4/_wnfnOQOHOPuSWKwBwT_HcvKjOa3EM5dk_nQ3d76ull_E1hH0wdzNRzB5j-D00Y_8-G6qtkLxyx51K_fiJ6K08BVdTY0TIiFSmDlIQCVl7gq5p3HIeo0T7qojT5dyOWbFm46hUKdvdoBADcQjnZWrqCO-qonV4kV6KVVvNWxP1E?purpose=inline)

[Windows 11: como será o novo Explorador de Arquivos redesenhado](https://images.openai.com/static-rsc-4/e_Tr2xhkuuNRgxdHAPLx48yiWaxRrgDPd5WG9aOMyM2VJqplKW_AUVBkD8pslLrlIV8mnsrIGUpyG0FZCUbkXIe_62DddZ5i1QgwkB_gKMlIYz77SoPbGC5O26SfHQu6qYKYFmZLwt0Y8z0OQ81nSbNg5m-FctH4YI4KqLbtHQk?purpose=inline)

[Windows 11 Dev Channel gets a new Media Player app - Neowin](https://images.openai.com/static-rsc-4/sECQ1UXYvglx5VmrdtUWExIuUoEUZKH_KnXJLcoiTZ1e9G-YF-YsBKARcjzGgxu3YkPbGJC0wsluiQqj_sR-y01v51Mnehg4mMO69M9cZNKz6gOjKVypPexaToM6pH0DqOoH4lgzs61HI4M4YHOrDoRf3Umv8rGogM3GszS5G24?purpose=inline)

14

Características obrigatórias:

- Cantos arredondados.
- Superfícies com profundidade visual.
- Transparências e efeitos Mica quando tecnicamente disponíveis.
- Animações discretas.
- Ícones minimalistas.
- Tipografia legível.
- Hierarquia visual consistente.
- Espaçamento equilibrado.
- Tema escuro e claro.
- Adaptação ao tamanho da janela.

Não utilizar interfaces genéricas com aparência de páginas web.

# **3. Organização da interface**

A interface deverá ser dividida em cinco regiões principais.

[Melosik - Music Player for Windows - Free download and install on Windows | Microsoft Store](https://images.openai.com/static-rsc-4/XZIVnwQ87ASYlcXoLKDlm1urxsJDIdYuXjy88dCEsP4VHXoJ6BQfg9NiRhAxbNgnY-ZwXL9WwJ_lHCMAWCKUQt4_MXt5WPosAKp4i0vNvdbtmmvES3bc1fynE-qBroQ5AUdxNXaoB0RYtidGzZA9s01vGEW3traPDKvocwusQD0?purpose=inline)

[apps.microsoft.com](https://apps.microsoft.com/detail/9nh759pmh26m?gl=US\&hl=en-US\&utm_source=chatgpt.com)

| Região           | Responsabilidade                      |
| ---------------- | ------------------------------------- |
| Barra lateral    | Navegação principal                   |
| Cabeçalho        | Pesquisa e ações gerais               |
| Área principal   | Conteúdo da página selecionada        |
| Mini player      | Controles permanentes de reprodução   |
| Player expandido | Experiência completa de áudio e vídeo |

## **3.1 Navegação lateral**

Criar as seguintes páginas:

1. Início.
2. Biblioteca.
3. Músicas.
4. Vídeos.
5. Álbuns.
6. Artistas.
7. Playlists.
8. Favoritos.
9. Histórico.
10. Configurações.

A navegação deverá preservar o estado do player ao trocar de página.

## **3.2 Tela inicial**

Exibir:

- Músicas reproduzidas recentemente.
- Vídeos recentes.
- Álbuns adicionados.
- Playlists.
- Favoritos.
- Acesso rápido à biblioteca.

Quando não existir conteúdo, apresentar uma tela vazia elegante, com instruções para adicionar arquivos.

## **3.3 Mini player**

O mini player deverá permanecer visível na parte inferior da janela.

Exibir:

- Capa ou miniatura.
- Nome da mídia.
- Artista ou informações do vídeo.
- Play/Pause.
- Anterior e próximo.
- Barra de progresso.
- Volume.
- Botão para expandir.

# **4. Sistema de reprodução multimídia**

Essa é uma das partes centrais do projeto.

## **4.1 Reprodução de áudio**

Implementar:

- MP3.
- FLAC.
- WAV.
- AAC.
- OGG.
- M4A.
- WMA, se suportado pelo mecanismo escolhido.

Controles:

- Reproduzir.
- Pausar.
- Avançar.
- Retroceder.
- Repetir uma música.
- Repetir fila.
- Reprodução aleatória.
- Controle de volume.
- Busca na linha do tempo.

## **4.2 Reprodução de vídeo**

Implementar:

- MP4.
- MKV.
- AVI.
- MOV.
- WebM.

Controles:

- Play/Pause.
- Avançar e retroceder.
- Controle de volume.
- Tela cheia.
- Controle de proporção.
- Seleção de faixa de áudio.
- Seleção de legendas.
- Sincronização de legendas.
- Controle de velocidade.

A compatibilidade efetiva dependerá dos codecs e contêineres suportados pelo mecanismo de reprodução escolhido.

## **4.3 Mecanismo de reprodução**

Criar uma camada independente chamada `MediaEngine`.

A interface não deverá se comunicar diretamente com MPV, LibVLC ou outras bibliotecas.

Criar contratos como:

```kotlin
interface MediaEngine {
    fun load(uri: String)
    fun play()
    fun pause()
    fun stop()
    fun seekTo(positionMs: Long)
    fun setVolume(volume: Float)
    fun release()
}
```

O mecanismo definitivo deverá ser escolhido após testes técnicos comparativos.

Critérios de escolha:

- Compatibilidade com áudio e vídeo.
- Reprodução de MKV.
- Suporte a legendas.
- Estabilidade.
- Desempenho.
- Facilidade de empacotamento.
- Licenciamento compatível com distribuição.

# **5. Biblioteca multimídia**

A biblioteca deverá permitir adicionar pastas locais.

Funcionalidades:

- Selecionar diretórios.
- Examinar arquivos.
- Identificar formatos suportados.
- Ler metadados.
- Extrair capas de álbuns.
- Organizar artistas e álbuns.
- Identificar vídeos.
- Atualizar biblioteca.
- Remover arquivos da biblioteca sem apagar os arquivos originais.

A aplicação deverá respeitar as permissões de acesso aos arquivos do Windows.

## **Banco de dados**

Utilizar SQLite para armazenar informações como:

- Caminhos dos arquivos.
- Nome das mídias.
- Artistas.
- Álbuns.
- Duração.
- Capas.
- Favoritos.
- Histórico.
- Playlists.
- Preferências.

Nunca armazenar cópias desnecessárias dos arquivos originais de mídia.

# **6. Estrutura de arquivos**

A IA deverá utilizar uma organização modular, evitando arquivos gigantescos com muitas responsabilidades.

```plaintext

AuroraPlayer/
│
├── composeApp/
│   └── src/
│       ├── commonMain/
│       │   └── kotlin/com/aurora/player/
│       │       ├── App.kt
│       │       ├── navigation/
│       │       ├── design/
│       │       │   ├── theme/
│       │       │   ├── components/
│       │       │   └── icons/
│       │       ├── presentation/
│       │       │   ├── home/
│       │       │   ├── library/
│       │       │   ├── music/
│       │       │   ├── video/
│       │       │   ├── albums/
│       │       │   ├── artists/
│       │       │   ├── playlists/
│       │       │   ├── favorites/
│       │       │   ├── history/
│       │       │   └── settings/
│       │       ├── domain/
│       │       │   ├── model/
│       │       │   ├── repository/
│       │       │   └── usecase/
│       │       └── application/
│       │           ├── player/
│       │           └── library/
│       │
│       ├── desktopMain/
│       │   └── kotlin/com/aurora/player/
│       │       ├── Main.kt
│       │       ├── media/
│       │       ├── filesystem/
│       │       ├── database/
│       │       └── windows/
│       │
│       └── commonTest/
│
├── docs/
│   ├── ARCHITECTURE.md
│   ├── ROADMAP.md
│   ├── CHANGELOG.md
│   └── TESTING.md
│
├── assets/
│   ├── icons/
│   ├── images/
│   └── fonts/
│
├── packaging/
│   └── windows/
│
├── gradle/
│   └── libs.versions.toml
│
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md

```

A IA poderá acrescentar arquivos e módulos quando necessário, mas deverá manter a separação de responsabilidades e atualizar a documentação.

# **7. Tecnologias**

| Tecnologia            | Finalidade               |
| --------------------- | ------------------------ |
| Kotlin                | Linguagem principal      |
| Compose Multiplatform | Interface                |
| Gradle                | Build                    |
| Kotlin Coroutines     | Operações assíncronas    |
| Koin                  | Injeção de dependências  |
| SQLite                | Persistência             |
| MPV ou LibVLC         | Reprodução multimídia    |
| jpackage              | Empacotamento do runtime |
| Git                   | Controle de versões      |

As versões das bibliotecas deverão ser verificadas antes da implementação. Não utilizar dependências abandonadas ou incompatíveis apenas para acelerar o desenvolvimento.

# **8. Planejamento de desenvolvimento**

A IA deverá desenvolver o aplicativo na sequência abaixo.

1. **Fase 1 — Fundação**
   - Criar projeto Kotlin.
   - Configurar Compose.
   - Criar janela principal.
   - Configurar Gradle.
   - Validar compilação.
   - Gerar primeira distribuição portátil.

   Entrega: aplicativo inicial abrindo no Windows.
2. **Fase 2 — Interface Fluent Design**
   - Criar sistema de cores.
   - Criar tipografia.
   - Implementar sidebar.
   - Implementar cabeçalho.
   - Criar componentes.
   - Implementar navegação.

   Entrega: interface visual completa.
3. **Fase 3 — Motor de mídia**
   - Testar mecanismos de reprodução.
   - Implementar áudio.
   - Implementar vídeo.
   - Criar controles.
   - Integrar legendas.

   Entrega: reprodução funcional.
4. **Fase 4 — Biblioteca**
   - Importar pastas.
   - Identificar mídias.
   - Ler metadados.
   - Gerenciar banco de dados.
   - Implementar pesquisa.

   Entrega: biblioteca funcional.
5. **Fase 5 — Funcionalidades avançadas**
   - Playlists.
   - Favoritos.
   - Histórico.
   - Atalhos.
   - Configurações.
   - Notificações.

   Entrega: produto funcional completo.
6. **Fase 6 — Testes e otimização**
   - Testes de reprodução.
   - Testes de interface.
   - Tratamento de erros.
   - Desempenho.
   - Compatibilidade.

   Entrega: versão candidata.
7. **Fase 7 — Distribuição**
   - Incluir runtime.
   - Incluir bibliotecas nativas.
   - Gerar executável inicializador.
   - Gerar ZIP.
   - Testar em Windows sem dependências externas.

   Entrega: Aurora Player Portable.

# **9. Regras de comportamento da IA desenvolvedora**

Esta parte é especialmente importante. A IA não deverá simplesmente escrever código sem verificar se ele funciona.

1. Antes de alterar arquivos, analisar a estrutura existente.
2. Não apagar arquivos ou funcionalidades sem justificativa.
3. Não substituir tecnologias sem explicar o motivo.
4. Implementar uma funcionalidade por vez.
5. Separar componentes visuais da lógica.
6. Não utilizar dados fictícios como se fossem funcionalidades reais.
7. Não deixar botões sem ação.
8. Tratar erros de leitura e reprodução.
9. Testar a compilação depois de cada etapa.
10. Atualizar documentação e changelog.
11. Gerar uma versão portátil de teste ao concluir entregas importantes.
12. Não avançar para uma fase seguinte se a atual apresentar erros críticos.

**Regra de ouro:** uma funcionalidade só está concluída quando está implementada, compilada e testada.

# **10. Critérios de qualidade**

O aplicativo deverá atender aos seguintes critérios antes de ser considerado concluído:

- Abrir sem instalação externa.
- Funcionar em Windows 11 x64.
- Não depender de Java instalado.
- Não depender de VLC instalado.
- Reproduzir arquivos suportados.
- Não perder a biblioteca após fechar.
- Não interromper a reprodução ao navegar entre páginas.
- Não travar a interface durante operações demoradas.
- Apresentar erros compreensíveis.
- Manter aparência consistente.
- Permitir atualização de versão sem perder as configurações.

# **11. Entregáveis finais**

Ao concluir o projeto, a IA deverá entregar:

| Entregável   | Resultado                                       |
| ------------ | ----------------------------------------------- |
| Código-fonte | Projeto Kotlin completo                         |
| Executável   | `AuroraPlayer.exe`                              |
| Distribuição | `AuroraPlayer-Portable.zip`                     |
| Documentação | README e arquitetura                            |
| Histórico    | CHANGELOG                                       |
| Testes       | Relatório de validação                          |
| Licenças     | Relação das dependências e respectivas licenças |

# **12. Instrução principal para a IA**

O texto abaixo é a instrução que deve acompanhar o documento quando for entregue a uma IA de programação.

# INSTRUÇÃO DE EXECUÇÃO — AURORA PLAYER

Você será o engenheiro de software responsável pelo desenvolvimento do Aurora Player.

Seu trabalho é transformar esta especificação em um aplicativo desktop real, funcional e completo para Windows 11.

## Diretrizes de execução

1. Leia toda a especificação antes de iniciar.
2. Analise o ambiente e os arquivos existentes.
3. Planeje a implementação antes de modificar o projeto.
4. Desenvolva seguindo as fases estabelecidas.
5. Priorize código organizado, modular e sustentável.
6. Teste cada funcionalidade implementada.
7. Corrija erros antes de avançar.
8. Preserve funcionalidades já concluídas.
9. Documente decisões técnicas importantes.
10. Gere versões executáveis para testes ao longo do desenvolvimento.

## Requisito de distribuição inegociável

O produto final deverá funcionar em um Windows 11 x64 sem exigir instalação de Java, VLC, MPV, Visual Studio, codecs adicionais ou ferramentas de desenvolvimento.

O usuário deverá extrair o pacote portátil e executar AuroraPlayer.exe.

Todas as dependências necessárias deverão estar incluídas na distribuição.

## Forma de trabalho

Não tente implementar todas as funcionalidades simultaneamente.

Comece pela Fase 1, apresente a estrutura criada, execute a compilação e valide a primeira janela.

Ao concluir cada fase, informe:

- Arquivos criados.
- Arquivos modificados.
- Funcionalidades implementadas.
- Tecnologias utilizadas.
- Testes realizados.
- Resultado da compilação.
- Problemas encontrados.
- Próximos passos.

Não declare uma funcionalidade concluída sem verificar sua execução.

## Objetivo final

Entregar o Aurora Player como um aplicativo multimídia completo, moderno, estável e portátil, com identidade visual Windows 11 Fluent Design, reprodução local de áudio e vídeo e experiência de utilização profissional.

Comece pela análise do ambiente e implementação da Fase 1. Não avance automaticamente para as demais fases sem validar a entrega atual.

## **13. Como utilizar essa especificação**

Minha recomendação é salvar o documento como `PROJECT_SPECIFICATION.md` na raiz do repositório AuroraPlayer.

A IA desenvolvedora deverá receber esse arquivo como referência permanente. Assim, mesmo que a conversa seja encerrada ou que outra IA assuma o projeto, ela terá acesso às decisões e aos objetivos estabelecidos.

**Uma recomendação adicional:** mantenha também um `PROJECT_STATUS.md` atualizado com a fase atual, o que já funciona, os problemas conhecidos e a próxima tarefa. Isso evita que uma IA recomece o projeto ou implemente novamente algo que já foi concluído.

O documento estabelece a direção do projeto; as versões e APIs específicas das dependências ainda deverão ser validadas durante a implementação.