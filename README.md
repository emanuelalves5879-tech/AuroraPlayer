# Aurora Player

**Um reprodutor de mídia moderno para Windows 11.**

O Aurora Player é um projeto de aplicativo desktop desenvolvido em **Kotlin** e **Compose Multiplatform**, com foco em uma experiência visual moderna, navegação simples pela biblioteca local e reprodução de áudio e vídeo.

> **Estado do projeto:** fundação inicial em desenvolvimento. A estrutura, a documentação e a primeira interface estão preparadas; o motor de reprodução ainda será selecionado e integrado.

<img width="256" height="256" alt="image" src="https://github.com/user-attachments/assets/9dd49240-662e-4e27-95ce-06f71a5a2c7e" />



## Objetivos

- Oferecer uma interface nativa e organizada para Windows 11.
- Reunir vídeos e músicas em uma biblioteca local.
- Permitir playlists, favoritos, histórico e busca.
- Oferecer controles de reprodução, legendas e seleção de faixas quando suportados pelo motor de mídia.
- Distribuir uma versão portátil que funcione sem exigir que o usuário instale Java, VLC, MPV ou ferramentas de desenvolvimento.

## Funcionalidades

| Recurso | Estado |
|---|---|
| Estrutura Kotlin + Compose Multiplatform | Preparada |
| Janela inicial e navegação visual | Protótipo inicial |
| Seleção de arquivos locais | Preparada na interface |
| Biblioteca persistente | Planejada |
| Reprodução de áudio e vídeo | Planejada; motor ainda não selecionado |
| Playlists e favoritos | Planejados |
| Histórico e busca | Planejados |
| Legendas e seleção de faixas | Planejadas |
| Atalhos de teclado e notificações | Planejados |
| Pacote portátil com runtime incluído | Planejado; validar em Windows limpo |

Consulte [`docs/ROADMAP.md`](docs/ROADMAP.md) para o planejamento detalhado.

## Tecnologias

- **Kotlin** — linguagem principal.
- **Compose Multiplatform / Compose Desktop** — interface.
- **Gradle Kotlin DSL** — automação de build.
- **JUnit** — testes automatizados.
- **SQLite** — tecnologia prevista para persistência local, ainda não integrada.

O motor de mídia será escolhido após uma prova de conceito entre opções como **LibVLC** e **MPV**. A escolha deverá considerar compatibilidade, licenciamento, codecs, distribuição e capacidade de empacotar as dependências junto ao aplicativo.

## Estrutura do projeto

```text
Aurora-Player/
├── composeApp/
│   └── src/
│       ├── jvmMain/kotlin/com/auroraplayer/
│       │   ├── Main.kt
│       │   ├── application/
│       │   ├── domain/
│       │   ├── media/
│       │   └── presentation/
│       └── jvmTest/kotlin/com/auroraplayer/
├── docs/
│   ├── ARCHITECTURE.md
│   ├── BUILDING.md
│   ├── MEDIA_ENGINE.md
│   ├── ROADMAP.md
│   ├── WINDOWS_PACKAGING.md
│   └── CONTRIBUTING.md
├── packaging/windows/
├── assets/logo/
├── .github/ISSUE_TEMPLATE/
├── .gitignore
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

## Requisitos de desenvolvimento

- Windows 11 64-bit.
- JDK 17 ou superior compatível com a versão do Gradle configurada.
- Git.
- Conexão com a internet na primeira compilação para baixar dependências Gradle.

O usuário final **não deverá precisar instalar o JDK**. O runtime será incluído no pacote de distribuição produzido pelo Gradle/Compose Desktop.

## Compilar e executar

No Windows, abra o PowerShell na pasta do repositório:

```powershell
.\gradlew.bat run
```

Se o repositório ainda não tiver os arquivos do Gradle Wrapper, instale uma versão compatível do Gradle e gere o wrapper:

```powershell
gradle wrapper
```

Depois, execute:

```powershell
.\gradlew.bat run
```

## Gerar a distribuição Windows

Para gerar a distribuição da aplicação com runtime incluído:

```powershell
.\gradlew.bat createDistributable
```

Para gerar o instalador EXE:

```powershell
.\gradlew.bat packageExe
```

A distribuição de aplicação (app image) é a opção indicada para o pacote portátil. O diretório gerado contém o launcher `.exe` e os componentes de runtime necessários. Para compartilhar, compacte **a pasta inteira**, sem separar o executável dos arquivos ao redor.

O script [`packaging/windows/create-portable-zip.ps1`](Aurora-Player/packaging/windows/create-portable-zip.ps1) automatiza a compactação da pasta de distribuição depois do build.

> A portabilidade só será considerada validada depois de testar o ZIP em outra instalação limpa do Windows 11, sem JDK ou dependências de desenvolvimento.

## Documentação

- [Arquitetura](Aurora-Player/docs/ARCHITECTURE.md)
- [Roadmap](Aurora-Player/docs/ROADMAP.md)
- [Compilação](Aurora-Player/docs/BUILDING.md)
- [Distribuição portátil no Windows](Aurora-Player/docs/WINDOWS_PACKAGING.md)
- [Avaliação do motor de mídia](Aurora-Player/docs/MEDIA_ENGINE.md)
- [Como contribuir](Aurora-Player/docs/CONTRIBUTING.md)

## Princípios do projeto

1. **Separação de responsabilidades:** interface, regras de negócio, dados e reprodução não devem ficar acoplados.
2. **Privacidade local:** a biblioteca deve funcionar com arquivos locais, sem exigir conta ou envio de mídia para nuvem.
3. **Distribuição independente:** runtime e dependências nativas devem acompanhar a distribuição.
4. **Transparência:** a documentação deve diferenciar recursos implementados, em desenvolvimento e planejados.
5. **Qualidade:** mudanças importantes devem incluir testes e instruções de validação.

## Licença

A licença ainda não foi definida. Até que uma licença seja escolhida e adicionada ao repositório, não presuma autorização para redistribuir, modificar ou incorporar este código em outros projetos.
