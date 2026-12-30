# Roadmap

Este roadmap descreve a evolução pretendida. Os itens não marcados como concluídos ainda não fazem parte de uma versão funcional.

## Fase 1 — Fundação
- [x] Criar projeto Kotlin + Compose Desktop.
- [x] Definir estrutura inicial de pacotes.
- [x] Criar janela e navegação visual inicial.
- [x] Criar contrato abstrato para o motor de mídia.
- [ ] Gerar e versionar Gradle Wrapper.
- [ ] Validar compilação em Windows 11.

## Fase 2 — Identidade visual e experiência
- [ ] Refinar interface com referências ao Fluent Design.
- [ ] Criar tema claro/escuro e preferências.
- [ ] Implementar estados vazios, carregamento e erro.
- [ ] Melhorar navegação por teclado e acessibilidade.

## Fase 3 — Motor de mídia
- [ ] Criar provas de conceito com LibVLC e MPV.
- [ ] Comparar codecs, estabilidade, licenças e tamanho do pacote.
- [ ] Escolher o backend.
- [ ] Integrar reprodução, pausa, parada, seek e volume.
- [ ] Implementar seleção de faixa de áudio e legendas quando suportado.

## Fase 4 — Biblioteca e persistência
- [ ] Adicionar pastas e arquivos à biblioteca.
- [ ] Implementar leitura de metadados e duração.
- [ ] Integrar SQLite.
- [ ] Implementar busca, playlists, favoritos e histórico.

## Fase 5 — Recursos avançados
- [ ] Atalhos de teclado configuráveis.
- [ ] Notificações e controles de reprodução.
- [ ] Preferências de reprodução e biblioteca.
- [ ] Tratamento de arquivos ausentes e formatos não suportados.

## Fase 6 — Qualidade e distribuição
- [ ] Testes unitários e de integração.
- [ ] Testar em Windows 11 limpo, sem JDK.
- [ ] Incluir runtime e dependências nativas no pacote.
- [ ] Criar ZIP portátil.
- [ ] Verificar assinatura, antivírus e instruções de atualização.
- [ ] Publicar release e notas de versão.

## Critério de conclusão

Uma fase só deve ser marcada como concluída depois que sua implementação e validação estiverem presentes no repositório.
