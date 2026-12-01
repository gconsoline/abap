package br.com.empresa.alv;

import br.com.empresa.alv.config.AlvDisplayConfig;
import br.com.empresa.alv.service.AlvReportService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe de demonstração — equivalente a um programa ABAP de relatório
 * que chama o Function Module ZF_ALV_SIMPLE.
 *
 * <p>Exemplo de chamada ABAP original:
 * <pre>
 * CALL FUNCTION 'ZF_ALV_SIMPLE'
 *   EXPORTING
 *     i_colstart  = 20
 *     i_colend    = 120
 *     i_linestart = 5
 *     i_lineend   = 25
 *     i_popup     = 'X'
 *   TABLES
 *     it_data     = lt_minha_tabela.
 * </pre>
 */
public class AlvDemoApp {

    public static void main(String[] args) {

        // -----------------------------------------------------------------------
        // Simulação de dados — equivalente ao preenchimento de IT_DATA no ABAP
        // Cada Map representa uma linha da STANDARD TABLE
        // -----------------------------------------------------------------------
        List<Map<String, Object>> dados = List.of(
            criarLinha("MATNR", "000000001234", "MAKTX", "Parafuso M8",    "MEINS", "UN",  "LBKUM", 500),
            criarLinha("MATNR", "000000005678", "MAKTX", "Porca M8",       "MEINS", "UN",  "LBKUM", 300),
            criarLinha("MATNR", "000000009012", "MAKTX", "Arruela M8",     "MEINS", "UN",  "LBKUM", 1200),
            criarLinha("MATNR", "000000003456", "MAKTX", "Chave de Fenda", "MEINS", "PC",  "LBKUM", 50),
            criarLinha("MATNR", "000000007890", "MAKTX", "Martelo 500g",   "MEINS", "PC",  "LBKUM", 25)
        );

        // -----------------------------------------------------------------------
        // Exemplo 1: Exibição em popup (i_popup = 'X') com coordenadas customizadas
        // Equivale a: CALL FUNCTION 'ZF_ALV_SIMPLE' EXPORTING i_popup = 'X' ...
        // -----------------------------------------------------------------------
        AlvDisplayConfig configPopup = AlvDisplayConfig.builder()
            .colStart(20)
            .colEnd(120)
            .lineStart(5)
            .lineEnd(25)
            .popup(true)   // equivalente a i_popup = 'X'
            .build();

        AlvReportService service = new AlvReportService();
        service.display(dados, configPopup);

        // -----------------------------------------------------------------------
        // Exemplo 2: Exibição em tela cheia (i_popup = ' ' — DEFAULT)
        // Equivale a: CALL FUNCTION 'ZF_ALV_SIMPLE' TABLES it_data = lt_tabela.
        // -----------------------------------------------------------------------
        // service.display(dados); // usa config padrão, sem popup
    }

    /** Utilitário para criar uma linha da tabela como mapa coluna→valor. */
    private static Map<String, Object> criarLinha(Object... pares) {
        Map<String, Object> linha = new LinkedHashMap<>();
        for (int i = 0; i < pares.length - 1; i += 2) {
            linha.put(pares[i].toString(), pares[i + 1]);
        }
        return linha;
    }
}
