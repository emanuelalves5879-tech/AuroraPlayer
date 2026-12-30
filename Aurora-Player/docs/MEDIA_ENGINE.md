# Avaliação do motor de mídia

## Estado

Nenhum backend foi escolhido. A decisão será tomada após uma prova de conceito real em Windows 11.

## Candidatos

### LibVLC
Avaliar:
- Cobertura de formatos e codecs.
- Integração com Kotlin/JVM.
- Licença do VLC e condições de redistribuição.
- Distribuição de DLLs e plugins.
- Tamanho final e atualização das dependências.

### MPV
Avaliar:
- Cobertura de formatos e codecs.
- Integração por libmpv/JNA/JNI ou outra ponte.
- Licença do MPV e das bibliotecas empacotadas.
- Distribuição de DLLs e dependências.
- Estabilidade e controle de reprodução.

## Matriz de decisão

| Critério | Peso | LibVLC | MPV |
|---|---:|---:|---:|
| Compatibilidade de mídia | Alto | A medir | A medir |
| Integração com JVM | Alto | A medir | A medir |
| Distribuição portátil | Alto | A medir | A medir |
| Licenciamento e redistribuição | Alto | A revisar | A revisar |
| Desempenho e estabilidade | Alto | A medir | A medir |
| Tamanho do pacote | Médio | A medir | A medir |

Não preencher notas antes de executar testes. A decisão deve considerar as versões exatas das bibliotecas e suas licenças.
