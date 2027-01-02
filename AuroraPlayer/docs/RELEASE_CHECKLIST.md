# Checklist de publicação — Aurora Player 1.7.0

## Repositório e documentação
- [x] README atualizado para o estado 1.7.0.
- [x] Versão e recursos descritos com base no código e changelog recebidos.
- [x] Histórico de versões preservado.
- [x] Estado de validação explicitado como pendente.
- [x] Instruções de build portátil e instalador documentadas.

## Antes de publicar uma Release
- [ ] Executar o workflow `Build Windows portátil` no commit de release.
- [ ] Confirmar sucesso de `desktopTest`.
- [ ] Confirmar sucesso do smoke test no ZIP extraído.
- [ ] Testar o ZIP em Windows 11 x64 limpo, sem JDK.
- [ ] Testar reprodução real de áudio, vídeo, legendas e faixas.
- [ ] Testar biblioteca, playlists, favoritos, histórico e retomada.
- [ ] Testar página Streaming e correções manuais.
- [ ] Testar TMDb, Fanart.tv e AcoustID com credenciais e sem credenciais.
- [ ] Conferir persistência, cache, logs e comportamento com biblioteca grande.
- [ ] Testar o instalador e a desinstalação, incluindo preservação/remoção de dados.
- [ ] Revisar licenças e atribuições de todas as dependências e serviços.
- [ ] Incluir a atribuição/logotipo do TMDb conforme os termos aplicáveis.
- [ ] Rever os termos de Fanart.tv e AcoustID, incluindo restrições de uso não comercial.
- [ ] Fixar a versão de libmpv para uma release reproduzível e arquivar os materiais LGPL correspondentes.
- [ ] Definir a licença do código original do Aurora Player.
- [ ] Adicionar capturas de tela reais.
- [ ] Verificar o SHA-256 dos pacotes finais.
- [ ] Avaliar assinatura digital do executável e instalador.

## Publicação

Não criar uma tag de release estável até que os itens obrigatórios acima sejam concluídos. O workflow atual gera artefatos de CI; a publicação manual de uma Release deve incluir os pacotes finais, checksum, notas de versão e avisos de terceiros.
