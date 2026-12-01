package br.com.empresa.alv.ui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Renderizador de tabela ALV usando Java Swing.
 *
 * <p>Esta classe é o equivalente Java da classe ABAP {@code cl_salv_table},
 * responsável por:
 * <ul>
 *   <li>Criar a tabela visual ({@code cl_salv_table=>factory})</li>
 *   <li>Habilitar funções de ordenação, filtro e exportação ({@code set_all('X')})</li>
 *   <li>Configurar exibição em janela popup ({@code set_screen_popup})</li>
 *   <li>Renderizar o relatório ({@code display()})</li>
 * </ul>
 *
 * <p>Em um projeto Spring Boot ou ambiente web, este renderer seria substituído
 * por uma resposta REST (JSON) consumida por um frontend React/Angular,
 * mantendo a mesma interface de serviço ({@link br.com.empresa.alv.service.AlvReportService}).
 */
public class AlvTableRenderer {

    private static final Logger log = LoggerFactory.getLogger(AlvTableRenderer.class);

    // Configurações de popup — equivalente aos parâmetros I_COLSTART/I_COLEND/I_LINESTART/I_LINEEND
    private int popupColStart;
    private int popupColEnd;
    private int popupLineStart;
    private int popupLineEnd;
    private boolean popupMode = false;

    // Flag de inicialização — equivalente ao check "o_alv IS BOUND" no ABAP
    private boolean initialized = false;

    // Componente da tabela — equivalente ao objeto cl_salv_table
    private JTable table;
    private DefaultTableModel tableModel;

    // Funcionalidades habilitadas — equivalente ao cl_salv_functions_list->set_all('X')
    private boolean sortEnabled   = false;
    private boolean filterEnabled = false;
    private boolean exportEnabled = false;

    // =========================================================================
    // Equivalente a: cl_salv_table=>factory(IMPORTING r_salv_table CHANGING t_table)
    // =========================================================================

    /**
     * Inicializa o componente de tabela com os dados fornecidos.
     *
     * <p>Equivalente ABAP:
     * <pre>
     * cl_salv_table=>factory(
     *   IMPORTING r_salv_table = o_alv
     *   CHANGING  t_table      = it_data[] ).
     * </pre>
     *
     * @param data Dados da tabela como lista de mapas coluna→valor
     * @throws IllegalArgumentException se os dados forem nulos
     */
    public void initialize(List<Map<String, Object>> data) {
        if (data == null) {
            throw new IllegalArgumentException("Os dados do relatório (IT_DATA) não podem ser nulos.");
        }

        log.debug("Inicializando renderer ALV com {} linha(s).", data.size());

        // Extrai os nomes das colunas da primeira linha (como os campos de uma estrutura ABAP)
        String[] colunas = extrairColunas(data);

        // Cria o modelo de dados da tabela
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabela somente leitura — equivalente ao ALV padrão SAP
            }
        };

        // Popula as linhas — equivalente ao ABAP iterando sobre IT_DATA
        for (Map<String, Object> linha : data) {
            Object[] rowData = new Object[colunas.length];
            for (int i = 0; i < colunas.length; i++) {
                rowData[i] = linha.getOrDefault(colunas[i], "");
            }
            tableModel.addRow(rowData);
        }

        // Cria o componente JTable
        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        initialized = true;
        log.debug("Renderer inicializado com sucesso. Colunas: {}", List.of(colunas));
    }

    // =========================================================================
    // Equivalente a: o_functions->set_all('X')
    // =========================================================================

    /**
     * Habilita todas as funções do relatório (ordenar, filtrar, exportar).
     *
     * <p>Equivalente ABAP:
     * <pre>
     * o_functions = go_alv->get_functions( ).
     * o_functions->set_all( 'X' ).
     * </pre>
     */
    public void enableAllFunctions() {
        sortEnabled   = true;
        filterEnabled = true;
        exportEnabled = true;
        log.debug("Funções habilitadas: sort={}, filter={}, export={}", sortEnabled, filterEnabled, exportEnabled);
    }

    // =========================================================================
    // Equivalente a: o_alv->set_screen_popup(start_column, end_column, start_line, end_line)
    // =========================================================================

    /**
     * Configura as dimensões da janela popup.
     *
     * <p>Equivalente ABAP:
     * <pre>
     * o_alv->set_screen_popup(
     *   start_column = i_colstart
     *   end_column   = i_colend
     *   start_line   = i_linestart
     *   end_line     = i_lineend ).
     * </pre>
     *
     * <p>No SAP, as coordenadas são em "caracteres de tela". Em Java/Swing,
     * convertemos para pixels multiplicando por um fator de escala (8px por coluna,
     * 16px por linha) — ajuste conforme a resolução alvo.
     */
    public void configurePopup(int colStart, int colEnd, int lineStart, int lineEnd) {
        this.popupColStart  = colStart;
        this.popupColEnd    = colEnd;
        this.popupLineStart = lineStart;
        this.popupLineEnd   = lineEnd;
        this.popupMode      = true;
        log.debug("Popup configurado: col [{}-{}], linha [{}-{}]", colStart, colEnd, lineStart, lineEnd);
    }

    // =========================================================================
    // Equivalente a: o_alv->display()
    // =========================================================================

    /**
     * Renderiza e exibe o relatório na tela.
     *
     * <p>Equivalente ABAP: {@code o_alv->display()}.
     */
    public void render() {
        if (!initialized || table == null) {
            log.warn("render() chamado sem inicialização prévia. Nenhuma ação tomada.");
            return;
        }

        // Aplica ordenação se habilitada (equivalente ao sort do ALV)
        if (sortEnabled) {
            TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
            table.setRowSorter(sorter);
            log.debug("Ordenação habilitada na JTable.");
        }

        SwingUtilities.invokeLater(() -> exibirJanela());
    }

    // =========================================================================
    // Verificação de estado — equivalente a "IF o_alv IS BOUND"
    // =========================================================================

    /**
     * Verifica se o renderer foi inicializado com sucesso.
     *
     * <p>Equivalente ABAP: {@code IF o_alv IS BOUND.}
     */
    public boolean isInitialized() {
        return initialized;
    }

    // =========================================================================
    // Métodos privados auxiliares
    // =========================================================================

    private void exibirJanela() {
        JFrame frame = criarFrame();
        JScrollPane scrollPane = new JScrollPane(table);

        // Painel principal com barra de ferramentas (equivalente à toolbar do ALV)
        JPanel painelPrincipal = new JPanel(new BorderLayout());
        painelPrincipal.add(criarToolbar(), BorderLayout.NORTH);
        painelPrincipal.add(scrollPane, BorderLayout.CENTER);
        painelPrincipal.add(criarRodape(), BorderLayout.SOUTH);

        frame.add(painelPrincipal);

        // Configura dimensões — popup usa coordenadas convertidas, janela cheia usa tela inteira
        if (popupMode) {
            int largura = (popupColEnd  - popupColStart)  * 8;  // 8px por coluna SAP
            int altura  = (popupLineEnd - popupLineStart) * 16; // 16px por linha SAP
            int x       = popupColStart * 8;
            int y       = popupLineStart * 16;
            frame.setBounds(x, y, largura, altura);
        } else {
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }

        frame.setVisible(true);
        log.info("Janela do relatório ALV exibida. Modo popup: {}", popupMode);
    }

    private JFrame criarFrame() {
        JFrame frame = new JFrame("Relatório ALV");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setIconImage(null);
        return frame;
    }

    /**
     * Cria toolbar com botões funcionais equivalentes às funções do ALV SAP.
     * Equivalente a: o_functions->set_all('X') — que habilita sort, filter, sum, export.
     */
    private JToolBar criarToolbar() {
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);

        if (sortEnabled) {
            JButton btnSort = new JButton("Ordenar");
            btnSort.setToolTipText("Clique em uma coluna para ordenar (equiv. ALV Sort)");
            btnSort.addActionListener(e ->
                JOptionPane.showMessageDialog(null, "Clique no cabeçalho de uma coluna para ordenar."));
            toolbar.add(btnSort);
        }

        if (filterEnabled) {
            JButton btnFiltrar = new JButton("Filtrar");
            btnFiltrar.setToolTipText("Filtrar dados (equiv. ALV Filter)");
            btnFiltrar.addActionListener(e -> aplicarFiltro());
            toolbar.add(btnFiltrar);
        }

        if (exportEnabled) {
            JButton btnExportar = new JButton("Exportar CSV");
            btnExportar.setToolTipText("Exportar para arquivo (equiv. ALV Download)");
            btnExportar.addActionListener(e -> exportarCsv());
            toolbar.add(btnExportar);
        }

        return toolbar;
    }

    private JLabel criarRodape() {
        JLabel rodape = new JLabel(" Total: " + tableModel.getRowCount() + " registro(s)");
        rodape.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return rodape;
    }

    private void aplicarFiltro() {
        String termo = JOptionPane.showInputDialog("Digite o termo para filtrar:");
        if (termo == null || termo.isBlank()) return;

        if (table.getRowSorter() instanceof TableRowSorter<?> sorter) {
            @SuppressWarnings("unchecked")
            TableRowSorter<DefaultTableModel> trs = (TableRowSorter<DefaultTableModel>) sorter;
            trs.setRowFilter(RowFilter.regexFilter("(?i)" + termo));
            log.debug("Filtro aplicado: '{}'", termo);
        }
    }

    private void exportarCsv() {
        // Implementação simplificada — em produção usar Apache Commons CSV ou OpenCSV
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < tableModel.getColumnCount(); c++) {
            if (c > 0) sb.append(";");
            sb.append(tableModel.getColumnName(c));
        }
        sb.append("\n");
        for (int r = 0; r < tableModel.getRowCount(); r++) {
            for (int c = 0; c < tableModel.getColumnCount(); c++) {
                if (c > 0) sb.append(";");
                Object val = tableModel.getValueAt(r, c);
                sb.append(val != null ? val.toString() : "");
            }
            sb.append("\n");
        }
        log.info("CSV gerado:\n{}", sb);
        JOptionPane.showMessageDialog(null, "CSV gerado no log. Implemente escrita em arquivo para produção.");
    }

    private String[] extrairColunas(List<Map<String, Object>> data) {
        if (data.isEmpty()) {
            return new String[]{"(sem dados)"};
        }
        return data.getFirst().keySet().toArray(new String[0]);
    }
}
