# Direção visual

Inspiração: Metrolist (capas, minimalismo, experiência de reprodução) com Fluent Design do Windows 11.

- Sidebar vertical fixa, inclusive nos players; o vídeo e a tela cheia a ocultam.
- Controles e barras finos; fundo do player de música derivado da capa.
- Segoe UI Variable no texto normal; Segoe UI Semibold nos títulos.
- Nenhum controle sem função.

## Limitações atuais
- Mica real exige chamadas nativas; há apenas transparência sutil entre camadas do aplicativo.
- O vídeo é uma janela nativa: a barra fica abaixo dele, não translúcida por cima.

## Refinamento 1.1.0
- Um só símbolo (`LogoPainter`) no app, janela, bandeja e executável.
- Controles do vídeo ficam acima e abaixo da imagem: a janela nativa não permite sobreposição em Compose.
