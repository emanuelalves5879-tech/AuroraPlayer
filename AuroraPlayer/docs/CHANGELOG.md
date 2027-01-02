# Changelog

Este arquivo registra as versões de desenvolvimento do Aurora Player. Uma versão listada aqui não é automaticamente uma release pública ou validada.

## 1.7.0 — não validada
- Identificação opcional de músicas pelo som (AcoustID + fpcalc/Chromaprint), para arquivos sem artista identificado.
- Memória de capas limitada a 96 MB.
- Miniaturas que falham não são solicitadas repetidamente.
- Banco de dados SQLite em modo WAL.
- Índice da biblioteca exibido na interface.

## 1.6.0
- Instalador refeito com Inno Setup: logotipo, atalho opcional, abertura ao concluir e escolha sobre os dados ao desinstalar.
- Remoção de código de outros sistemas das bibliotecas incluídas no instalador.
- Rotação do arquivo `erros.log`.
- Diagnóstico de armazenamento em `docs/STORAGE.md` e script de medição.
- Instalador Windows gerado por `Gerar-Instalador.bat`.
- Ajustes visuais nas configurações do player.
- Tela inicial com apresentação dos recursos.
- Nomes de artistas a partir dos arquivos; capas pelo Cover Art Archive e fotos pelo Fanart.tv (opcional).
- Tutorial para configurar chaves de API.

## 1.5.0
- Numeração absoluta de anime pelo TMDb, com alternância por série.
- Troca de capa por imagem local ou pôsteres do Fanart.tv (chave do usuário).
- TVDb não incluído: exige chave de projeto e assinatura (PIN) ou contrato.

## 1.4.0
- Integração TMDb para pôsteres, sinopses, episódios e IMDb ID.
- Correspondência manual de obras.
- Dados previamente obtidos podem ser utilizados sem conexão.

## 1.3.0 — não validada
- Página Streaming para organizar arquivos locais de séries, filmes e outros conteúdos.
- Temporadas, correção manual, unidades desconectadas e busca automática de arquivos novos.

## 1.2.0 — não validada
- Link do projeto no GitHub nas configurações.
- Limpeza do cache de capas e miniaturas, com confirmação.

## 1.1.2 — não validada
- F11 alterna a tela cheia; Esc sai dela e retorna à janela normal.

## 1.1.1 — não validada
- Correção do comportamento da barra lateral em janela maximizada ou em tela cheia.

## 1.1.0 — não validada
- Refinamento visual: logotipo, tela de inicialização, configurações por categorias e transições nos players e mini player.

## 1.0.0 — candidata, não validada
- Retomada individual da posição de reprodução.
- Ícone próprio, instruções, licenças e SHA-256 no pacote.

## 0.11.0 — não validada
- Persistência da fila e da posição; ao abrir, o aplicativo pergunta se deve continuar.

## 0.10.0 — não validada
- Miniaturas de vídeo, favoritos e playlists na tela inicial, cache de capas, registro de erros e gravação transacional de playlists.

## 0.9.0 — não validada
- Preferências salvas (tema, volume, repetição e aleatório) e notificações do Windows.

## 0.8.0 — não validada
- Criação, renomeação, exclusão, organização e reprodução de playlists.

## 0.7.0 — não validada
- Player de vídeo sem barra lateral, ocultação automática dos controles, atalhos e acabamento visual.

## 0.6.0
- Tema azul-noite, busca, destaque, seção “Continue ouvindo”, histórico e players com barra lateral.

## 0.5.0 — não validada
- Atualização visual dos players, fila, favoritos e barra lateral.

## 0.4.0 — não validada
- Biblioteca com pastas, metadados, capas, álbuns, artistas, vídeos, pesquisa e SQLite.

## 0.3.1
- Controles do vídeo somem após sete segundos e voltam com mouse ou teclado.
- Ajuste do destaque do menu lateral.

## 0.3.0 — validada em Windows 11, conforme histórico do projeto
- Reprodução de áudio e vídeo com libmpv, fila, mini player, player expandido e legendas.

## 0.2.0 — validada em Windows 11, conforme histórico do projeto
- Menu lateral, cabeçalho, navegação, telas vazias, temas e fontes do Windows.

## 0.1.0 — validada em Windows 11, conforme histórico do projeto
- Estrutura inicial, janela principal e empacotamento portátil.
