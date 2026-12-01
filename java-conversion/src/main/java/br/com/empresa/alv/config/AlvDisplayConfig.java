package br.com.empresa.alv.config;

/**
 * Configuração de exibição do relatório ALV.
 *
 * <p>Equivalente ABAP aos parâmetros IMPORTING do Function Module ZF_ALV_SIMPLE:
 * <pre>
 *   I_COLSTART  → colStart  (DEFAULT 25)
 *   I_COLEND    → colEnd    (DEFAULT 100)
 *   I_LINESTART → lineStart (DEFAULT 6)
 *   I_LINEEND   → lineEnd   (DEFAULT 10)
 *   I_POPUP     → popup     (DEFAULT ' ')
 * </pre>
 *
 * <p>Utiliza o padrão Builder para garantir imutabilidade e valores padrão
 * consistentes com o código ABAP original.
 */
public final class AlvDisplayConfig {

    /** Coluna inicial da janela popup — equivalente a I_COLSTART (DEFAULT 25). */
    private final int colStart;

    /** Coluna final da janela popup — equivalente a I_COLEND (DEFAULT 100). */
    private final int colEnd;

    /** Linha inicial da janela popup — equivalente a I_LINESTART (DEFAULT 6). */
    private final int lineStart;

    /** Linha final da janela popup — equivalente a I_LINEEND (DEFAULT 10). */
    private final int lineEnd;

    /**
     * Define se o relatório deve ser exibido em uma janela popup.
     * Equivalente ao parâmetro I_POPUP TYPE FLAG (DEFAULT ' ').
     * No ABAP, 'X' = verdadeiro, ' ' = falso.
     */
    private final boolean popup;

    private AlvDisplayConfig(Builder builder) {
        this.colStart  = builder.colStart;
        this.colEnd    = builder.colEnd;
        this.lineStart = builder.lineStart;
        this.lineEnd   = builder.lineEnd;
        this.popup     = builder.popup;
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    public int getColStart()  { return colStart;  }
    public int getColEnd()    { return colEnd;    }
    public int getLineStart() { return lineStart; }
    public int getLineEnd()   { return lineEnd;   }
    public boolean isPopup()  { return popup;     }

    @Override
    public String toString() {
        return "AlvDisplayConfig{colStart=%d, colEnd=%d, lineStart=%d, lineEnd=%d, popup=%b}"
                .formatted(colStart, colEnd, lineStart, lineEnd, popup);
    }

    // -------------------------------------------------------------------------
    // Builder — padrão para construção com valores padrão idênticos ao ABAP
    // -------------------------------------------------------------------------

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        // Valores padrão espelham exatamente os DEFAULT do Function Module ABAP
        private int     colStart  = 25;
        private int     colEnd    = 100;
        private int     lineStart = 6;
        private int     lineEnd   = 10;
        private boolean popup     = false; // DEFAULT ' ' no ABAP = false

        private Builder() {}

        public Builder colStart(int colStart) {
            this.colStart = colStart;
            return this;
        }

        public Builder colEnd(int colEnd) {
            this.colEnd = colEnd;
            return this;
        }

        public Builder lineStart(int lineStart) {
            this.lineStart = lineStart;
            return this;
        }

        public Builder lineEnd(int lineEnd) {
            this.lineEnd = lineEnd;
            return this;
        }

        /** Equivalente a passar I_POPUP = 'X' no ABAP. */
        public Builder popup(boolean popup) {
            this.popup = popup;
            return this;
        }

        public AlvDisplayConfig build() {
            validate();
            return new AlvDisplayConfig(this);
        }

        private void validate() {
            if (colStart < 0 || colEnd <= colStart) {
                throw new IllegalArgumentException(
                    "Colunas inválidas: colStart=%d, colEnd=%d".formatted(colStart, colEnd));
            }
            if (lineStart < 0 || lineEnd <= lineStart) {
                throw new IllegalArgumentException(
                    "Linhas inválidas: lineStart=%d, lineEnd=%d".formatted(lineStart, lineEnd));
            }
        }
    }
}
