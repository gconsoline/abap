package br.com.empresa.alv.service;

import br.com.empresa.alv.config.AlvDisplayConfig;
import br.com.empresa.alv.exception.AlvReportException;
import br.com.empresa.alv.ui.AlvTableRenderer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários do AlvReportService.
 * Cobrem os mesmos cenários de fluxo do Function Module ABAP ZF_ALV_SIMPLE.
 */
@DisplayName("AlvReportService — equivalente ao FUNCTION ZF_ALV_SIMPLE")
class AlvReportServiceTest {

    private AlvTableRenderer rendererMock;
    private AlvReportService service;

    @BeforeEach
    void setUp() {
        rendererMock = Mockito.mock(AlvTableRenderer.class);
        service = new AlvReportService(rendererMock);
    }

    // =========================================================================
    // Cenário 1: Exibição normal sem popup (i_popup = ' ')
    // =========================================================================

    @Test
    @DisplayName("Deve exibir relatório sem popup quando i_popup = ' ' (DEFAULT)")
    void deveExibirSemPopup() {
        // Arrange
        List<Map<String, Object>> dados = criarDadosFicticios(3);
        AlvDisplayConfig config = AlvDisplayConfig.builder().popup(false).build();
        when(rendererMock.isInitialized()).thenReturn(true);

        // Act
        service.display(dados, config);

        // Assert
        verify(rendererMock, times(1)).initialize(dados);
        verify(rendererMock, times(1)).enableAllFunctions();
        verify(rendererMock, never()).configurePopup(anyInt(), anyInt(), anyInt(), anyInt());
        verify(rendererMock, times(1)).render();
    }

    // =========================================================================
    // Cenário 2: Exibição com popup (i_popup = 'X')
    // =========================================================================

    @Test
    @DisplayName("Deve configurar popup quando i_popup = 'X'")
    void deveConfigurarPopupQuandoHabilitado() {
        // Arrange
        List<Map<String, Object>> dados = criarDadosFicticios(2);
        AlvDisplayConfig config = AlvDisplayConfig.builder()
            .colStart(20).colEnd(80).lineStart(5).lineEnd(20).popup(true).build();
        when(rendererMock.isInitialized()).thenReturn(true);

        // Act
        service.display(dados, config);

        // Assert — equivalente ao bloco IF i_popup = 'X' no ABAP
        verify(rendererMock, times(1)).configurePopup(20, 80, 5, 20);
        verify(rendererMock, times(1)).render();
    }

    // =========================================================================
    // Cenário 3: Renderer não inicializado (equivalente a o_alv IS NOT BOUND)
    // =========================================================================

    @Test
    @DisplayName("Não deve renderizar quando o renderer não está inicializado (IS NOT BOUND)")
    void naoDeveRenderizarSeRendererNaoInicializado() {
        // Arrange
        List<Map<String, Object>> dados = criarDadosFicticios(2);
        AlvDisplayConfig config = AlvDisplayConfig.builder().build();
        when(rendererMock.isInitialized()).thenReturn(false); // simula falha de inicialização

        // Act
        service.display(dados, config);

        // Assert — render() NÃO deve ser chamado
        verify(rendererMock, never()).render();
    }

    // =========================================================================
    // Cenário 4: Exceção na inicialização (equivalente ao cx_salv_msg no ABAP)
    // =========================================================================

    @Test
    @DisplayName("Deve lançar AlvReportException quando o renderer falha (equiv. cx_salv_msg)")
    void deveLancarExcecaoQuandoRendererFalha() {
        // Arrange
        List<Map<String, Object>> dados = criarDadosFicticios(1);
        AlvDisplayConfig config = AlvDisplayConfig.builder().build();
        doThrow(new RuntimeException("Erro de inicialização simulado"))
            .when(rendererMock).initialize(any());

        // Act & Assert
        assertThrows(AlvReportException.class, () -> service.display(dados, config));
        verify(rendererMock, never()).render();
    }

    // =========================================================================
    // Cenário 5: Configuração padrão (todos os valores DEFAULT do ABAP)
    // =========================================================================

    @Test
    @DisplayName("Deve usar valores padrão idênticos ao ABAP (DEFAULT 25/100/6/10/' ')")
    void deveUsarValoresPadrao() {
        AlvDisplayConfig config = AlvDisplayConfig.builder().build();

        assertEquals(25,    config.getColStart(),  "DEFAULT I_COLSTART = 25");
        assertEquals(100,   config.getColEnd(),    "DEFAULT I_COLEND = 100");
        assertEquals(6,     config.getLineStart(), "DEFAULT I_LINESTART = 6");
        assertEquals(10,    config.getLineEnd(),   "DEFAULT I_LINEEND = 10");
        assertFalse(config.isPopup(),              "DEFAULT I_POPUP = ' ' (false)");
    }

    // =========================================================================
    // Cenário 6: Validação de configuração inválida
    // =========================================================================

    @Test
    @DisplayName("Deve rejeitar configuração com colStart >= colEnd")
    void deveRejeitarConfigInvalida() {
        assertThrows(IllegalArgumentException.class, () ->
            AlvDisplayConfig.builder().colStart(100).colEnd(50).build()
        );
    }

    // =========================================================================
    // Utilitário de dados de teste
    // =========================================================================

    private List<Map<String, Object>> criarDadosFicticios(int quantidade) {
        List<Map<String, Object>> lista = new ArrayList<>();
        for (int i = 1; i <= quantidade; i++) {
            Map<String, Object> linha = new LinkedHashMap<>();
            linha.put("CAMPO1", "Valor_" + i);
            linha.put("CAMPO2", i * 10);
            lista.add(linha);
        }
        return lista;
    }
}
