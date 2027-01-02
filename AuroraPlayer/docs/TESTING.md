# Testes e validação

## Testes automatizados

O projeto possui testes em `commonTest` e `desktopTest`. No Windows com JDK 21, execute:

```powershell
.\gradlew.bat desktopTest
```

O script de distribuição executa `desktopTest` antes de gerar o pacote.

## Build portátil e smoke test

```powershell
powershell -ExecutionPolicy Bypass -File packaging\windows\build-portable.ps1
```

O script:
1. Obtém libmpv e fpcalc necessários para Windows x64.
2. Executa `desktopTest` e `createDistributable`.
3. Prepara instruções e avisos de licença no pacote.
4. Cria `build\AuroraPlayer-Portable.zip` e seu SHA-256.
5. Extrai o ZIP em `build\portable-check`.
6. Remove o JDK e caminhos de Java do ambiente de teste.
7. Executa `AuroraPlayer.exe --smoke-test` e falha se o processo não encerrar com sucesso.

O smoke test valida inicialização e abertura do backend em modo de teste; não substitui validação funcional completa de todos os formatos de mídia.

## Checklist manual em Windows 11 x64 sem JDK

- [ ] Extrair a pasta completa do ZIP e abrir `AuroraPlayer.exe`.
- [ ] Confirmar que o aplicativo inicia sem Java instalado.
- [ ] Redimensionar, maximizar, minimizar e fechar a janela.
- [ ] Testar navegação e persistência das configurações.
- [ ] Adicionar, remover e atualizar pastas da biblioteca.
- [ ] Confirmar leitura de metadados, capas e miniaturas.
- [ ] Testar áudio e vídeo em formatos representativos.
- [ ] Testar play, pause, seek, volume, fila e retomada.
- [ ] Testar legendas internas/externas e faixas disponíveis.
- [ ] Testar playlists, favoritos e histórico após reiniciar.
- [ ] Testar página Streaming, correção manual e metadados TMDb.
- [ ] Testar app sem internet e com chave inválida/ausente.
- [ ] Testar identificação AcoustID com arquivo sem artista e credenciais válidas.
- [ ] Testar cache, miniaturas, banco WAL e logs com uma biblioteca maior.
- [ ] Testar instalador, atalho, atualização e desinstalação mantendo/apagando dados.
- [ ] Verificar que arquivos originais de mídia nunca são apagados pelo aplicativo.

## Ambiente de CI

O workflow usa um runner Windows Server. Uma execução bem-sucedida é evidência útil de build e smoke test, mas não substitui a validação manual em Windows 11 de usuário final.
