# Estado atual do projeto

**Versão no código:** 1.7.0  
**Plataforma-alvo:** Windows 11 x64  
**Linguagem e interface:** Kotlin + Compose Multiplatform  
**Situação:** desenvolvimento avançado; versão 1.7.0 ainda não validada para release.

## Resumo

O Aurora Player já possui a base de reprodução local, biblioteca, persistência, organização de filmes e séries, integrações opcionais de metadados e dois caminhos de distribuição para Windows: ZIP portátil e instalador.

A versão 1.7.0 acrescenta identificação musical por impressão digital acústica e otimizações de memória, miniaturas e SQLite. O changelog original marca a versão 1.7.0 como **não validada**; por isso, este repositório não deve apresentá-la como release estável.

## Funcionalidades presentes no código

### Aplicativo e interface
- Interface desktop em Compose Multiplatform.
- Navegação entre Início, biblioteca, coleções, playlists, player, Streaming e configurações.
- Tema e componentes visuais próprios.
- Tela inicial/splash e transições.
- Barra lateral, cabeçalho, mini player e player expandido.
- Atalhos de teclado, modo de tela cheia e notificações do Windows.

### Reprodução
- Integração com libmpv por JNA.
- Player de áudio e vídeo, fila e sessão de reprodução.
- Controles de reprodução e configurações do player.
- Legendas e recursos de faixa conforme o suporte de libmpv e do arquivo.

### Biblioteca e dados
- Varredura de pastas e arquivos locais.
- Banco SQLite e persistência de biblioteca, playlists e preferências.
- Organização de músicas por artista e álbum.
- Capas e miniaturas com cache local.
- Favoritos, histórico e playlists.
- Salvamento de fila e posição para retomada.

### Página Streaming e metadados
- Organização de arquivos locais de filmes, séries, temporadas e episódios.
- Identificação inicial a partir de nomes de arquivos e correção manual.
- Integração com TMDb para metadados, sinopses, pôsteres, episódios e IMDb ID.
- Numeração absoluta de episódios para animes.
- Troca de capa por arquivo local ou imagens do Fanart.tv, quando configurado.
- Recursos de metadados disponíveis offline para informações previamente salvas.

**Nota:** a página Streaming é um organizador/catálogo de mídia local com enriquecimento de metadados; não é reprodução de conteúdo hospedado em plataformas de streaming.

### Música e identificação
- Consulta de metadados e capas por provedores integrados.
- Identificação opcional de músicas sem artista por impressão digital acústica local com fpcalc/Chromaprint e consulta ao AcoustID.
- O código calcula a impressão digital no computador e envia a impressão digital e a duração à API AcoustID; não envia o arquivo de áudio por esse fluxo.

### Desempenho e armazenamento (1.7.0)
- Limite de 96 MB para memória de capas.
- Miniaturas que falham não são repetidas continuamente.
- SQLite em modo WAL.
- Índice da biblioteca apresentado na interface.
- Rotação de `erros.log` introduzida na versão 1.6.0.

## Distribuição

### Pacote portátil
O script `packaging/windows/build-portable.ps1` executa testes, gera a distribuição com runtime Java, cria um ZIP, extrai o pacote e realiza um smoke test com `AuroraPlayer.exe --smoke-test`. Também gera SHA-256.

### Instalador
`Gerar-Instalador.bat` chama `packaging/windows/build-installer.ps1`, que utiliza Inno Setup 6 para produzir `Instalador/AuroraPlayer-Setup.exe`. O instalador é configurado para instalação por usuário, sem exigir privilégios administrativos, e permite ao usuário decidir se os dados locais devem ser removidos durante a desinstalação.

## Validação conhecida

O projeto contém testes em `commonTest` e `desktopTest`, e scripts de build com smoke test. Entretanto, a documentação recebida não comprova uma execução bem-sucedida da versão 1.7.0 em um ambiente limpo do Windows 11.

Não declarar a versão como validada até concluir:
- [ ] Build e `desktopTest` em runner Windows.
- [ ] Smoke test do pacote portátil extraído.
- [ ] Teste manual em Windows 11 x64 sem JDK.
- [ ] Teste real de áudio, vídeo, legendas e formatos representativos.
- [ ] Teste da biblioteca, banco, playlists, histórico e retomada.
- [ ] Teste das integrações externas com e sem credenciais/rede.
- [ ] Revisão de licenças, atribuições e redistribuição de dependências.

## Pendências e riscos

1. **Validação:** falta registrar evidência de build e teste manual de 1.7.0.
2. **Licenças:** revisar libmpv/FFmpeg, Chromaprint/fpcalc, runtime, dependências transitivas e termos de APIs externas.
3. **Atribuição TMDb:** o changelog anterior registra que falta incluir o logotipo TMDb na atribuição.
4. **Fanart.tv e AcoustID:** revisar os termos atuais, especialmente as restrições de uso não comercial indicadas na documentação recebida.
5. **TVDb:** não integrado; o projeto registra que depende de chave, assinatura ou contrato.
6. **Assinatura digital:** o executável/instalador ainda não está documentado como assinado.
7. **Capturas de tela:** adicionar imagens reais da versão atual ao README.
8. **Versão da libmpv:** o script baixa a última build LGPL disponível no repositório mpv-winbuild no momento da compilação e verifica o digest publicado pelo GitHub. Isso significa que builds em datas diferentes podem incorporar versões diferentes; `mpv-version.txt` registra a build obtida.

## Arquivos importantes

- `composeApp/src/commonMain/kotlin/com/aurora/player/AppInfo.kt`: nome, URL do repositório e versão do aplicativo.
- `composeApp/build.gradle.kts`: versão do pacote desktop e dependências.
- `docs/CHANGELOG.md`: histórico das versões internas.
- `packaging/windows/build-portable.ps1`: pacote portátil e smoke test.
- `packaging/windows/build-installer.ps1`: instalador Windows.
- `.github/workflows/build.yml`: build automatizado.
