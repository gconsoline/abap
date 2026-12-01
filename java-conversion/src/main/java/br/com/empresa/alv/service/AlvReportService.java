package br.com.empresa.alv.service;

import br.com.empresa.alv.config.AlvDisplayConfig;
import br.com.empresa.alv.exception.AlvReportException;
import br.com.empresa.alv.ui.AlvTableRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * Serviço principal de exibição de relatório ALV.
 *
 * <p><b>Equivalência com o ABAP original (ZF_ALV_SIMPLE):</b>
 * <pre>
 * ABAP: FUNCTION zf_alv_simple            → Java: AlvReportService.display(...)
 * ABAP: cl_salv_table=>factory(...)       → Java: AlvTableRenderer.create(...)
 * ABAP: o_functions->set_all('X')         → Java: config com allFunctionsEnabled=true
 * ABAP: o_alv IS BOUND                    → Java: verificação de nulo (renderer != null)
 * ABAP: o_alv->set_screen_popup(...)      → Java: AlvTableRenderer.configurePopup(...)
 * ABAP: o_alv->display()                  → Java: AlvTableRenderer.render()
 * ABAP: CATCH cx_salv_msg (silenciado)    → Java: AlvReportException (propagada)
 * </pre>
 *
 * <p>No ABAP, o parâmetro {@code IT_DATA} era uma {@code STANDARD TABLE} genérica.
 * Em Java, foi mapeado para {@code List<Map<String, Object>>} para manter a mesma
 * flexibilidade de aceitar qualquer estrutura de linha sem tipagem estática prévia.
 * Em projetos reais, recomenda-se usar {@code List<T>} com um tipo genérico definido.
 */
public class AlvReportService {

    private static final Logger log = LoggerFactory.getLogger(AlvReportService.class);

    private final AlvTableRenderer renderer;

    /**
     * Construtor com injeção de dependência do renderer.
     * Facilita testes unitários com mocks.
     */
    public AlvReportService(AlvTableRenderer renderer) {
        this.renderer = renderer;
    }

    /**
     * Construtor padrão com renderer Swing (equivale ao comportamento padrão SAP GUI).
     */
    public AlvReportService() {
        this.renderer = new AlvTableRenderer();
    }

    // =========================================================================
    // Método principal — equivalente direto ao FUNCTION zf_alv_simple
    // =========================================================================

    /**
     * Exibe um relatório tabular com os dados fornecidos e as configurações de tela.
     *
     * <p>Fluxo idêntico ao Function Module ABAP:
     * <ol>
     *   <li>Inicializa o componente de tabela com os dados (factory pattern)</li>
     *   <li>Habilita todas as funções (sort, filter, sum, export)</li>
     *   <li>Verifica se a instância foi criada com sucesso (IS BOUND)</li>
     *   <li>Configura popup se solicitado</li>
     *   <li>Exibe o relatório</li>
     * </ol>
     *
     * @param data   Dados a exibir — equivalente ao parâmetro TABLES IT_DATA
     * @param config Configurações de tela — equivalente aos parâmetros IMPORTING
     * @throws AlvReportException se ocorrer erro na criação ou exibição (equivale ao cx_salv_msg)
     */
    public void display(List<Map<String, Object>> data, AlvDisplayConfig config) {

        log.info("Iniciando exibição do relatório ALV. Config: {}", config);

        // -----------------------------------------------------------------------
        // ABAP: TRY. cl_salv_table=>factory(...) CATCH cx_salv_msg. ENDTRY.
        // Java: inicialização do renderer com tratamento de exceção explícito
        // -----------------------------------------------------------------------
        try {
            renderer.initialize(data);
        } catch (Exception e) {
            // No ABAP original o CATCH era vazio (silent fail).
            // Aqui optamos por logar E propagar para tornar o erro diagnosticável.
            log.error("Falha ao inicializar o componente de relatório (equiv. cx_salv_msg): {}", e.getMessage(), e);
            throw new AlvReportException("Erro ao criar o relatório ALV: " + e.getMessage(), e);
        }

        // -----------------------------------------------------------------------
        // ABAP: o_functions = go_alv->get_functions(). o_functions->set_all('X').
        // Java: habilitação de todas as funcionalidades (sort, filter, sum, export)
        // -----------------------------------------------------------------------
        renderer.enableAllFunctions();
        log.debug("Todas as funções do relatório habilitadas (sort, filter, sum, export).");

        // -----------------------------------------------------------------------
        // ABAP: IF o_alv IS BOUND.
        // Java: verificação de que o renderer foi inicializado corretamente
        // -----------------------------------------------------------------------
        if (!renderer.isInitialized()) {
            log.warn("Renderer não foi inicializado. Relatório não será exibido.");
            return;
        }

        // -----------------------------------------------------------------------
        // ABAP: IF i_popup = 'X'. o_alv->set_screen_popup(...). ENDIF.
        // Java: configuração de popup se solicitada
        // -----------------------------------------------------------------------
        if (config.isPopup()) {
            log.debug("Modo popup ativado. Configurando dimensões da janela...");
            renderer.configurePopup(
                config.getColStart(),
                config.getColEnd(),
                config.getLineStart(),
                config.getLineEnd()
            );
        }

        // -----------------------------------------------------------------------
        // ABAP: o_alv->display().
        // Java: renderização e exibição final do relatório
        // -----------------------------------------------------------------------
        log.info("Exibindo relatório com {} linha(s).", data.size());
        renderer.render();
    }

    /**
     * Sobrecarga de conveniência com configuração padrão (sem popup).
     * Equivale a chamar o Function Module com todos os parâmetros no DEFAULT.
     *
     * @param data Dados a exibir
     */
    public void display(List<Map<String, Object>> data) {
        display(data, AlvDisplayConfig.builder().build());
    }
}
