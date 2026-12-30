# Arquitetura do Aurora Player

## Visão geral

O aplicativo será organizado por responsabilidades. A interface não deverá acessar diretamente o motor de mídia ou o banco de dados.

```text
Presentation (Compose UI)
        |
Application (casos de uso e estado)
        |
Domain (entidades e regras)
        |
Interfaces / contratos
   |                 |
Data              Media
(SQLite,          (backend de áudio
filesystem)        e vídeo)
```

## Camadas

### Presentation
Telas, componentes visuais, navegação, temas, acessibilidade e estados de interface.

### Application
Coordena ações do usuário: adicionar mídia, iniciar reprodução, criar playlist, favoritar, pesquisar e atualizar histórico.

### Domain
Entidades e regras independentes da tecnologia visual ou do motor de mídia. Exemplos: `MediaItem`, `Playlist` e `MediaType`.

### Data
Repositórios para biblioteca, playlists, favoritos e histórico. SQLite é a opção prevista para persistência local. O acesso ao sistema de arquivos ficará isolado nesta camada.

### Media
Contrato `MediaEngine` para permitir testar e substituir o backend sem reescrever a interface. A implementação concreta ainda não foi escolhida.

## Organização de pacotes

- `presentation`: telas, componentes, tema e navegação.
- `application`: estado e casos de uso.
- `domain`: entidades e regras de negócio.
- `data`: repositórios e persistência.
- `media`: contrato e integração com o backend.
- `filesystem`: descoberta e leitura de arquivos locais.
- `windows`: integrações específicas do Windows.

## Regras arquiteturais

1. A UI não deve conhecer classes específicas do LibVLC ou MPV.
2. O domínio não deve depender de Compose.
3. Dependências nativas devem ser carregadas por uma implementação isolada.
4. Falhas de leitura, codecs ou reprodução devem virar estados e mensagens compreensíveis.
5. Nenhum arquivo do usuário deve ser enviado para serviços externos sem uma funcionalidade explícita e consentimento.
