# Contribuindo

## Diretrizes

- Mantenha a separação entre apresentação, aplicação, domínio, dados e mídia.
- Não introduza dependência de um backend de mídia diretamente na UI.
- Atualize a documentação quando alterar arquitetura, build ou empacotamento.
- Inclua testes para regras de negócio.
- Não marque funcionalidades planejadas como implementadas sem validação.

## Fluxo sugerido

1. Crie uma branch com nome descritivo.
2. Faça uma alteração pequena e focada.
3. Execute `.\gradlew.bat test`.
4. Teste a aplicação quando houver alteração visual ou de integração.
5. Descreva no pull request o que mudou e como foi validado.

## Relato de problemas

Inclua versão do Windows, passos para reproduzir, resultado esperado, resultado observado e logs relevantes. Não envie arquivos pessoais de mídia ou dados privados.
