# Contribuindo

Antes de propor alterações, leia `README.md`, `PROJECT_STATUS.md`, `docs/ARCHITECTURE.md` e `docs/LICENSES.md`.

## Diretrizes
- Preserve a separação entre `commonMain` e `desktopMain`.
- Não acople a interface diretamente à API nativa de libmpv.
- Atualize testes, changelog e documentação quando alterar o comportamento.
- Não inclua DLLs, executáveis gerados, caches Gradle ou dados pessoais no Git.
- Não inclua chaves de API, tokens ou arquivos privados.
- Revise a licença de novas dependências antes de adicioná-las.

## Verificação local

```powershell
.\gradlew.bat desktopTest
```

Para alterações na distribuição, execute também `packaging/windows/build-portable.ps1` e teste o pacote em Windows 11.

## Pull requests

Descreva o problema, a solução, os testes executados e as limitações conhecidas. Não marque recursos como concluídos sem evidência de implementação e validação.
