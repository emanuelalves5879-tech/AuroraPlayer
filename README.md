# Aurora Player

**Reprodutor de áudio e vídeo para Windows 11.**

O Aurora Player é um aplicativo desktop desenvolvido em **Kotlin** e **Compose Multiplatform**, com interface inspirada no Fluent Design do Windows 11. Ele reúne reprodução de mídia local, biblioteca, playlists, favoritos, histórico e organização de filmes e séries em um único aplicativo.

<img width="256" height="256" alt="image" 
  src="https://github.com/user-attachments/assets/ad5f8956-0c4b-4b86-ac4d-5c7f36ff6d7f" />


<p align="center">
  <strong>Versão do código:</strong> 1.7.0 · <strong>Plataforma:</strong> Windows 11 x64 · <strong>Idioma:</strong> Português (Brasil)
</p>

> **Estado atual:** versão 1.7.0 em desenvolvimento. O próprio changelog marca esta versão como não validada. A compilação e os testes de release precisam ser concluídos antes de anunciar um lançamento estável.

## Visão geral

O Aurora Player foi criado para organizar e reproduzir arquivos locais de música e vídeo em uma interface moderna. A biblioteca é armazenada no computador e pode ser complementada com metadados obtidos de serviços externos configurados pelo usuário.

A página **Streaming** organiza arquivos locais de filmes e séries, identifica títulos, temporadas e episódios e permite complementar os dados com o TMDb. Ela **não é um serviço de streaming de vídeo** e não fornece acesso a catálogos de plataformas comerciais.

## Recursos do projeto

### Reprodução
- Reprodução de áudio e vídeo por meio de **libmpv**.
- Fila de reprodução, mini player e player expandido.
- Controles de reprodução, volume e navegação na linha do tempo.
- Modo de tela cheia e atalhos de teclado.
- Legendas e seleção de faixas, conforme o suporte do arquivo e do motor de mídia.
- Retomada da sessão e da posição de reprodução.

### Biblioteca de música
- Leitura de pastas e arquivos locais.
- Organização por artistas, álbuns e faixas.
- Capas obtidas por fontes de metadados suportadas pelo projeto.
- Favoritos, histórico e playlists.
- Identificação opcional de músicas pelo som usando **Chromaprint/fpcalc** e **AcoustID**, para arquivos sem artista identificado.

### Vídeos, filmes e séries
- Biblioteca local de vídeos e miniaturas.
- Página Streaming para organizar filmes, séries, temporadas e episódios a partir dos arquivos locais.
- Correção manual da identificação de obras.
- Metadados, sinopses, pôsteres e informações de episódios por meio da API do **TMDb**.
- Numeração absoluta de episódios para animes, com alternância por série.
- Troca de capas por imagem local ou imagens disponíveis no Fanart.tv, quando configurado.

### Configurações e desempenho
- Preferências persistentes do player.
- Tema e configurações da aplicação.
- Notificações do Windows.
- Limpeza do cache de capas e miniaturas.
- Cache de capas limitado a 96 MB.
- Miniaturas que falham não são solicitadas repetidamente.
- Banco SQLite em modo WAL e índice da biblioteca exibido na interface.
- Registro de erros com rotação.

> A disponibilidade de metadados e imagens externos depende de conexão, credenciais, limites e termos dos respectivos serviços. A identificação musical é opcional e exige as credenciais configuradas para AcoustID.

## Interface

A interface utiliza Compose Multiplatform e adota uma identidade visual própria com referências ao Windows 11 Fluent Design: navegação lateral, superfícies escuras, tipografia, ícones e transições consistentes.

As capturas de tela oficiais ainda precisam ser adicionadas ao diretório `assets/screenshots/` antes da publicação de uma Release.

## Estado da versão 1.7.0

A versão atual consolida as funcionalidades descritas neste README e as alterações registradas em [`docs/CHANGELOG.md`](docs/CHANGELOG.md).

**A versão 1.7.0 ainda não está validada.** Antes de publicar um instalador ou pacote portátil como release estável, é necessário:
- executar o workflow de build no Windows;
- conferir os testes automatizados e o smoke test do executável;
- testar manualmente em Windows 11 x64, sem JDK instalado;
- validar reprodução de áudio, vídeo, legendas, biblioteca e metadados;
- revisar as licenças e atribuições de serviços e bibliotecas de terceiros.

Consulte [`PROJECT_STATUS.md`](PROJECT_STATUS.md) e [`docs/RELEASE_CHECKLIST.md`](docs/RELEASE_CHECKLIST.md).

## Download e distribuição

Quando houver uma versão aprovada, os pacotes deverão ser publicados na seção **Releases** do GitHub. Até lá, o workflow de CI gera um artefato de validação na aba **Actions**.

O projeto possui dois formatos de distribuição:

1. **Portátil:** ZIP contendo a pasta completa da aplicação, incluindo o runtime Java e as dependências nativas necessárias. Extraia a pasta inteira e execute `AuroraPlayer.exe`; não execute o programa diretamente de dentro do ZIP.
2. **Instalador:** `AuroraPlayer-Setup.exe`, gerado com Inno Setup. A instalação é por usuário, não exige privilégios de administrador e oferece opção de criar atalho na área de trabalho. Na desinstalação, o usuário pode escolher se deseja apagar os dados locais do Aurora Player.

O executável ainda não possui assinatura digital. O Windows SmartScreen poderá exibir um aviso. Confira sempre o checksum SHA-256 publicado junto ao pacote.

## Compilar no Windows

### Requisitos de desenvolvimento
- Windows 11 x64.
- JDK 21.
- PowerShell.
- Conexão com a internet para baixar dependências Gradle, libmpv e fpcalc.

O JDK é necessário para compilar, mas não para executar o pacote distribuído: o runtime Java é incluído na distribuição.

### Executar testes

```powershell
.\gradlew.bat desktopTest
```

### Executar o aplicativo

```powershell
.\gradlew.bat run
```

### Gerar o pacote portátil

```powershell
powershell -ExecutionPolicy Bypass -File packaging\windows\build-portable.ps1
```

O script baixa as dependências nativas necessárias, executa `desktopTest` e `createDistributable`, cria o ZIP, extrai o pacote em uma pasta temporária e inicia `AuroraPlayer.exe --smoke-test` sem depender do Java instalado no ambiente.

Saídas:

```text
build/
├── AuroraPlayer-Portable.zip
└── AuroraPlayer-Portable.zip.sha256
```

### Gerar o instalador

Com JDK 21 e conexão com a internet, execute por duplo clique:

```text
Gerar-Instalador.bat
```

O script `packaging/windows/build-installer.ps1` prepara as dependências, executa os testes e o smoke test e utiliza Inno Setup 6 para criar:

```text
Instalador/AuroraPlayer-Setup.exe
```

O Inno Setup é necessário apenas no computador que gera o instalador. O script tenta instalá-lo pelo `winget` se não o encontrar.

### Medir armazenamento

```text
Medir-Armazenamento.bat
```

O relatório é gerado localmente e não altera os dados do usuário.

## Build automático pelo GitHub Actions

O workflow **Build Windows portátil** é executado em pushes, pull requests e manualmente:

1. Abra a aba **Actions** do repositório.
2. Selecione a execução de **Build Windows portátil**.
3. Aguarde a compilação, os testes e o smoke test.
4. Se a execução terminar com sucesso, baixe o artefato `AuroraPlayer-Portable`.

O artefato contém o ZIP portátil e seu arquivo SHA-256. O workflow roda em Windows Server; isso não substitui o teste manual em uma instalação limpa do Windows 11.

## Dados e privacidade

Os dados da biblioteca, banco SQLite, preferências, capas, pôsteres e logs são armazenados localmente em:

```text
%LOCALAPPDATA%\AuroraPlayer
```

Os arquivos originais de música e vídeo não são copiados para a pasta de dados. O aplicativo mantém referências aos caminhos locais.

Alguns recursos opcionais fazem consultas a serviços externos:
- TMDb: pesquisa e consulta de metadados de filmes e séries.
- Fanart.tv: imagens e artes, quando o usuário configura uma chave.
- AcoustID: envia duração e impressão digital acústica calculada localmente para identificar músicas. O áudio original não é enviado pelo identificador descrito no código.
- MusicBrainz/Cover Art Archive: informações e capas musicais.

Não inclua chaves de API, tokens ou dados pessoais em Issues, commits ou capturas de tela. Consulte os termos de cada serviço antes de habilitar ou redistribuir recursos associados.

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Kotlin 2.4.21 | Linguagem principal |
| Compose Multiplatform 1.13.0 | Interface desktop |
| Gradle 8.14.9 | Build e dependências |
| JDK 21 | Compilação e runtime empacotado |
| libmpv | Reprodução de áudio e vídeo |
| JNA | Integração JVM com libmpv |
| SQLite JDBC | Banco de dados local |
| kotlinx.serialization | Leitura e escrita de JSON |
| Chromaprint / fpcalc 1.6.0 | Impressão digital acústica |
| TMDb, Fanart.tv, AcoustID e MusicBrainz | Metadados e imagens opcionais |
| Inno Setup 6 | Instalador Windows |
| GitHub Actions | Integração contínua e artefatos de build |

## Estrutura do repositório

```text
AuroraPlayer/
├── .github/workflows/       # Build automático para Windows
├── composeApp/
│   ├── src/
│   │   ├── commonMain/      # UI, domínio e casos de uso compartilhados
│   │   ├── commonTest/      # Testes comuns
│   │   ├── desktopMain/     # Banco, arquivos, mídia e integrações Windows
│   │   └── desktopTest/     # Testes desktop
│   ├── resources/windows-x64/ # Avisos e recursos nativos do Windows
│   └── icon.ico
├── docs/                    # Arquitetura, design, testes, licenças e histórico
├── gradle/                  # Catálogo de versões e Gradle Wrapper
├── packaging/windows/       # Scripts de build e instalador
├── PROJECT_SPECIFICATION.md # Especificação mestre do produto
├── PROJECT_STATUS.md        # Situação real da versão atual
└── README.md
```

## Documentação

- [Especificação do projeto](PROJECT_SPECIFICATION.md)
- [Estado atual do projeto](PROJECT_STATUS.md)
- [Arquitetura](docs/ARCHITECTURE.md)
- [Design da interface](docs/DESIGN.md)
- [Armazenamento e desempenho](docs/STORAGE.md)
- [Roadmap](docs/ROADMAP.md)
- [Testes](docs/TESTING.md)
- [Licenças e atribuições](docs/LICENSES.md)
- [Checklist de lançamento](docs/RELEASE_CHECKLIST.md)
- [Changelog](docs/CHANGELOG.md)

## Licença

O repositório ainda não declara uma licença para o código original do Aurora Player. As licenças de bibliotecas e serviços de terceiros estão descritas em [`docs/LICENSES.md`](docs/LICENSES.md), mas essa documentação não substitui uma revisão jurídica nem concede automaticamente direitos de redistribuição. A licença do código original deverá ser definida pelo mantenedor antes de aceitar contribuições ou distribuir publicamente o código.
