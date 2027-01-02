# Arquitetura

## Visão geral

O Aurora Player é um aplicativo desktop Kotlin/Compose Multiplatform. O código está separado entre lógica e interface compartilhadas (`commonMain`) e integrações específicas de desktop (`desktopMain`).

```text
commonMain
├── application/     # Controladores de biblioteca, player, configurações e metadados
├── design/          # Tema, ícones e componentes reutilizáveis
├── domain/          # Modelos, contratos de repositório e regras de mídia
├── navigation/      # Destinos e navegação
└── presentation/    # Telas de início, biblioteca, player, playlists e Streaming

 desktopMain
├── database/        # Persistência SQLite
├── filesystem/      # Diálogos, varredura, capas e miniaturas
├── media/           # Integração libmpv e superfície de vídeo
├── metadata/        # Provedores externos e identificação musical
└── windows/         # Notificações, barra de título e fontes Windows
```

## Tecnologias

- Kotlin 2.4.21.
- Compose Multiplatform 1.13.0.
- Gradle 8.14.9 (Gradle Wrapper).
- JDK 21.
- JNA para integração com a biblioteca nativa.
- SQLite JDBC para persistência local.
- kotlinx.serialization para JSON.
- libmpv (build LGPL) para reprodução de mídia.

## Reprodução

O fluxo de reprodução utiliza o contrato `MediaEngine`, coordenado por `PlayerController`, com `MpvEngine` como implementação concreta. A biblioteca libmpv é carregada via JNA. A interface não precisa manipular diretamente a API C do motor de mídia.

A versão de libmpv é obtida pelo script `packaging/windows/fetch-mpv.ps1`, que procura a última release correspondente no repositório mpv-winbuild e verifica o digest SHA-256 publicado pelo GitHub. O nome do arquivo baixado é registrado em `composeApp/resources/windows-x64/mpv-version.txt`. Como a consulta é feita à última release, builds em datas diferentes podem usar versões diferentes.

## Biblioteca e armazenamento

`SqliteLibraryRepository` implementa persistência local. O banco, preferências, capas, pôsteres e logs ficam sob a pasta de dados do usuário (`%LOCALAPPDATA%\\AuroraPlayer` no Windows). Os arquivos de mídia originais permanecem nas pastas escolhidas pelo usuário; o aplicativo mantém referências aos caminhos e caches derivados.

## Metadados e integrações externas

- TMDb: dados de filmes, séries, temporadas e episódios.
- Fanart.tv: imagens opcionais mediante chave do usuário.
- MusicBrainz e Cover Art Archive: dados e capas de música.
- AcoustID: identificação opcional a partir de impressão digital calculada localmente por fpcalc/Chromaprint.

A página Streaming organiza mídia local e consulta metadados; não é um cliente de reprodução de serviços de streaming.

## Distribuição

`createDistributable` gera a pasta da aplicação com runtime Java. `build-portable.ps1` cria o ZIP, testa o executável extraído com `--smoke-test` e gera SHA-256. `build-installer.ps1` usa Inno Setup 6 para gerar o instalador por usuário.

## Decisões e limitações conhecidas

- libmpv LGPL foi escolhida pela API C e pelo embutimento via `wid`; não há comparação documentada com LibVLC.
- O build nativo é executado em Windows porque o empacotamento gera binários Windows.
- O script de libmpv acompanha a última build disponível no momento da execução; para releases reproduzíveis, a versão deverá ser fixada.
- A documentação de licenças precisa ser revisada com as versões exatas das dependências distribuídas.
