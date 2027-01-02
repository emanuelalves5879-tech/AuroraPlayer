# Licenças e atribuições de terceiros

Esta lista é um inventário inicial baseado nas dependências e integrações identificadas no projeto. Ela não substitui a revisão das licenças das versões exatas e das dependências transitivas incluídas no pacote.

## Bibliotecas e ferramentas

| Componente | Uso | Licença indicada no projeto | Observações |
|---|---|---|---|
| Kotlin | Linguagem | Apache 2.0 | Conferir dependências Kotlin distribuídas. |
| Compose Multiplatform / Material 3 | Interface | Apache 2.0 | Conferir componentes e artefatos exatos. |
| Skia / Skiko | Renderização | BSD 3 cláusulas | Incluir avisos aplicáveis. |
| OpenJDK runtime | Runtime incluído | GPL 2.0 com Classpath Exception | Preservar avisos e termos da distribuição. |
| libmpv e FFmpeg (build LGPL) | Reprodução | LGPL, conforme build | Incluir licença, avisos e fonte correspondente exigida. |
| JNA | Ponte JVM/nativa | LGPL 2.1 ou Apache 2.0 | Confirmar a licença escolhida e avisos da versão. |
| SQLite / sqlite-jdbc | Banco local | Domínio público / Apache 2.0, conforme componente | Verificar componentes empacotados. |
| kotlinx.serialization | JSON | Apache 2.0 | Incluir aviso se exigido. |
| Chromaprint / fpcalc 1.6.0 | Impressão digital acústica | Verificar componentes e licenças incluídas | O pacote fpcalc inclui bibliotecas FFmpeg; revisar a distribuição. |
| 7zr | Ferramenta de build | LGPL | Usada durante o build; não deve ser distribuída como parte do aplicativo. |
| Inno Setup 6 | Geração do instalador | Termos próprios | Ferramenta de build; revisar termos de uso. |

## Serviços e dados externos

- **TMDb:** o aplicativo usa a API para metadados de filmes e séries. O projeto registra uso não comercial e atribuição; incluir o logotipo/aviso exigido pelo TMDb e conferir os termos atuais antes da publicação.
- **Fanart.tv:** integração opcional com chave do usuário. Rever os termos e permissões de uso/redistribuição de imagens.
- **AcoustID:** identificação musical opcional; a documentação recebida indica uso gratuito apenas não comercial. Rever os termos e condições atuais.
- **MusicBrainz / Cover Art Archive:** dados e capas podem estar sujeitos a condições próprias; as imagens permanecem de seus autores.

## Materiais incluídos

O projeto contém avisos de libmpv/FFmpeg em `composeApp/resources/windows-x64/` e os scripts de build inserem `LEIA-ME.txt` e `LICENCAS.txt` na distribuição. A build de libmpv é obtida pelo script `packaging/windows/fetch-mpv.ps1`; a versão baixada é registrada em `mpv-version.txt`.

## Antes da distribuição pública

1. Fixar a versão exata de cada dependência distribuída.
2. Revisar licenças diretas e transitivas do runtime e bibliotecas nativas.
3. Disponibilizar o código-fonte correspondente e cumprir as obrigações LGPL aplicáveis à build de libmpv/FFmpeg.
4. Confirmar os termos de Chromaprint/fpcalc, AcoustID, TMDb, Fanart.tv e fontes de arte.
5. Incluir avisos e atribuições dentro do aplicativo/pacote conforme exigido.
6. Definir uma licença para o código original do Aurora Player.

Não interpretar este arquivo como aconselhamento jurídico.
