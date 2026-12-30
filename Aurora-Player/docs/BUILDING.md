# Compilação e execução

## Ambiente

- Windows 11 64-bit.
- JDK 17 ou superior.
- Gradle Wrapper recomendado.
- Acesso à internet na primeira compilação.

## Executar

```powershell
.\gradlew.bat run
```

Caso o wrapper ainda não tenha sido criado:

```powershell
gradle wrapper
.\gradlew.bat run
```

## Testar

```powershell
.\gradlew.bat test
```

## Limpar

```powershell
.\gradlew.bat clean
```

## Observações

A primeira compilação baixa plugins e dependências. O ambiente de desenvolvimento precisa de JDK; o usuário final não. A distribuição empacotada deve incluir um runtime próprio.
