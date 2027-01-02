# Armazenamento e desempenho

Este documento reúne o diagnóstico de armazenamento registrado durante a versão 1.6.0 e as otimizações posteriores registradas no changelog 1.7.0. As medições históricas não representam necessariamente o tamanho da versão 1.7.0.

## Diagnóstico histórico (antes das correções da 1.6.0)

Medição registrada no ambiente de desenvolvimento: instalação 237,2 MB, instalador 94,5 MB e dados 4,4 MB. Os números devem ser medidos novamente no pacote atual antes de serem usados como referência pública.

Problemas identificados no diagnóstico:
1. A limpeza de cache e o tamanho mostrado nas Configurações não consideravam a pasta `posters`.
2. A troca de capa podia baixar pôsteres não selecionados.
3. Cenas de episódios podiam ser baixadas além dos episódios presentes na biblioteca.
4. Imagens de obras removidas permaneciam no disco e o cache não tinha limite.
5. O arquivo `erros.log` crescia sem rotação.
6. O teste de compilação deixava pastas temporárias `aurora-*` no computador de build.

## Ajustes e otimizações registrados

- Capas de música reduzidas a 400 px e sem duplicatas idênticas.
- Miniaturas de vídeo com 480 px de largura.
- Imagens armazenadas fora do banco; mídias originais não são copiadas.
- Rotação de `erros.log` (1.6.0).
- Cache de capas em memória limitado a 96 MB (1.7.0).
- Miniaturas que falham não são repetidas continuamente (1.7.0).
- SQLite em modo WAL (1.7.0).
- Índice da biblioteca exibido na interface (1.7.0).

## Armazenamento do usuário

No Windows, os dados da aplicação são armazenados em `%LOCALAPPDATA%\AuroraPlayer`, incluindo banco de dados, capas, pôsteres, configurações e logs. A remoção dessa pasta apaga os dados locais do Aurora Player, mas não os arquivos originais de música e vídeo.

## Medir novamente

Execute `Medir-Armazenamento.bat` no Windows para gerar um relatório local. Compare o tamanho do runtime, bibliotecas nativas, instalador, instalação e dados com o diagnóstico histórico.
