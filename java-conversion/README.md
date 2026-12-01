# Conversão ABAP → Java 17: ZF_ALV_SIMPLE

## Visão Geral

Este projeto é a conversão do Function Module ABAP `ZF_ALV_SIMPLE` para Java 17 moderno,
preservando toda a lógica de negócio, parâmetros e comportamento do código original.

## Mapeamento ABAP → Java

| Conceito ABAP | Equivalente Java |
|---|---|
| `FUNCTION zf_alv_simple` | `AlvReportService.display()` |
| `IMPORTING` parameters | `AlvDisplayConfig` (Builder pattern) |
| `TABLES IT_DATA` | `List<Map<String, Object>>` |
| `cl_salv_table=>factory(...)` | `AlvTableRenderer.initialize()` |
| `cl_salv_functions_list->set_all('X')` | `AlvTableRenderer.enableAllFunctions()` |
| `IF o_alv IS BOUND` | `renderer.isInitialized()` |
| `o_alv->set_screen_popup(...)` | `AlvTableRenderer.configurePopup()` |
| `o_alv->display()` | `AlvTableRenderer.render()` |
| `CATCH cx_salv_msg` | `AlvReportException` |
| `I_POPUP TYPE FLAG DEFAULT ' '` | `boolean popup = false` |

## Estrutura do Projeto

```
src/main/java/br/com/empresa/alv/
├── AlvDemoApp.java                    ← Programa de demonstração (equiv. programa ABAP)
├── config/
│   └── AlvDisplayConfig.java          ← Parâmetros IMPORTING do Function Module
├── exception/
│   └── AlvReportException.java        ← Equivalente ao cx_salv_msg
├── service/
│   └── AlvReportService.java          ← Lógica principal (equiv. ao FUNCTION)
└── ui/
    └── AlvTableRenderer.java          ← Renderizador de tabela (equiv. cl_salv_table)

src/test/java/br/com/empresa/alv/
└── service/
    └── AlvReportServiceTest.java      ← Testes unitários com JUnit 5 + Mockito
```

## Como Executar

```bash
# Compilar
mvn compile

# Executar testes
mvn test

# Executar a aplicação demo
mvn exec:java -Dexec.mainClass="br.com.empresa.alv.AlvDemoApp"
```

## Equivalência de Chamada

### ABAP original:
```abap
CALL FUNCTION 'ZF_ALV_SIMPLE'
  EXPORTING
    i_colstart  = 20
    i_colend    = 120
    i_linestart = 5
    i_lineend   = 25
    i_popup     = 'X'
  TABLES
    it_data     = lt_minha_tabela.
```

### Java equivalente:
```java
AlvDisplayConfig config = AlvDisplayConfig.builder()
    .colStart(20).colEnd(120)
    .lineStart(5).lineEnd(25)
    .popup(true)
    .build();

new AlvReportService().display(dados, config);
```
