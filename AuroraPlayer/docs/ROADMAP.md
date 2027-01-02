# Roadmap

O roadmap reflete a estrutura e o histórico documentados no projeto recebido. Os itens abaixo não substituem testes de aceitação.

## 1. Fundação — concluída
- [x] Projeto Kotlin e Compose Multiplatform.
- [x] Estrutura desktop para Windows x64.
- [x] Gradle Wrapper e catálogo de dependências.

## 2. Interface Fluent Design — concluída
- [x] Navegação, cabeçalho, telas e componentes visuais.
- [x] Tema, ícones, tela inicial e transições.
- [x] Mini player e player expandido.

## 3. Motor de mídia — implementado
- [x] Contrato MediaEngine e controlador de reprodução.
- [x] Integração libmpv via JNA.
- [x] Reprodução de áudio e vídeo, fila e recursos de legenda/faixa.
- [ ] Ampliar matriz de testes de formatos, codecs e arquivos problemáticos.

## 4. Biblioteca local — implementada
- [x] Varredura de pastas e arquivos.
- [x] Banco SQLite e persistência.
- [x] Metadados, capas e miniaturas.
- [x] Playlists, favoritos, histórico e retomada.

## 5. Funcionalidades avançadas — em evolução
- [x] Preferências, atalhos, tela cheia e notificações.
- [x] Página Streaming para catálogo de mídia local.
- [x] Integração TMDb e correção manual de correspondência.
- [x] Numeração absoluta para animes.
- [x] Integrações opcionais de arte e identificação musical.
- [ ] Revisar atribuições, credenciais e termos dos serviços externos.
- [ ] Avaliar integração futura com TVDb, se houver credenciais e licença adequadas.

## 6. Testes e otimização — em andamento
- [x] Testes unitários e de integração desktop existentes.
- [x] Smoke test do executável empacotado no script de build.
- [x] Otimizações de cache e SQLite na versão 1.7.0.
- [ ] Executar e registrar o resultado do workflow para a versão 1.7.0.
- [ ] Completar testes manuais em Windows 11 limpo.
- [ ] Cobrir bibliotecas grandes, arquivos corrompidos e cenários sem internet.

## 7. Distribuição — implementada, validação pendente
- [x] Script de distribuição portátil com runtime Java.
- [x] Geração de checksum SHA-256.
- [x] Script de instalador com Inno Setup.
- [x] Workflow de build Windows.
- [ ] Validar os pacotes finais em Windows 11 sem JDK.
- [ ] Revisar licenças e atribuições antes da publicação pública.
- [ ] Assinar digitalmente os binários, se possível.
- [ ] Publicar uma Release somente após aprovação da checklist.
