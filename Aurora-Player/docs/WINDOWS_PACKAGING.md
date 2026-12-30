# Distribuição portátil para Windows 11

## Objetivo

Entregar uma pasta ou ZIP que possa ser copiada para outro computador Windows 11 e executada sem instalar Java, VLC, MPV, codecs externos ou ferramentas de desenvolvimento.

## Estratégia

1. Gerar a distribuição de aplicação com `createDistributable`.
2. Verificar a pasta de saída e localizar o launcher `Aurora Player.exe`.
3. Manter todos os arquivos da distribuição juntos.
4. Compactar a pasta inteira em ZIP.
5. Extrair em um Windows 11 limpo e executar o launcher.
6. Testar áudio, vídeo, codecs, legendas e dispositivos de saída depois da integração do motor de mídia.

## Comandos

```powershell
.\gradlew.bat clean
.\gradlew.bat createDistributable
```

Para criar o instalador tradicional:

```powershell
.\gradlew.bat packageExe
```

## Teste de aceitação portátil

- [ ] Windows 11 64-bit sem JDK instalado.
- [ ] Nenhuma instalação de VLC ou MPV.
- [ ] Aplicativo inicia a partir da pasta extraída.
- [ ] Runtime Java está incluído.
- [ ] Bibliotecas nativas do motor de mídia estão incluídas quando o backend for escolhido.
- [ ] Reprodução validada com formatos definidos na matriz de compatibilidade.
- [ ] Caminhos com espaços e caracteres acentuados funcionam.
- [ ] O aplicativo fecha sem deixar processos nativos ativos.

## Importante

O `createDistributable` cria uma distribuição de aplicação; o `packageExe` cria um instalador EXE. Para o requisito portátil, compartilhe a pasta completa gerada por `createDistributable`, compactada em ZIP. Não distribua apenas o executável isolado.

O motor de mídia ainda não está integrado, portanto a distribuição atual não deve ser anunciada como reprodutor de áudio/vídeo pronto.
