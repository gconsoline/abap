package br.com.empresa.alv.exception;

/**
 * Exceção de runtime lançada quando a criação ou exibição do relatório ALV falha.
 *
 * <p>Equivalente ABAP: {@code cx_salv_msg} — a exceção capturada no bloco
 * {@code TRY...CATCH cx_salv_msg} do Function Module {@code ZF_ALV_SIMPLE}.
 *
 * <p>No ABAP original, a exceção era silenciada (CATCH sem tratamento).
 * Nesta conversão Java, optou-se por propagar a exceção como RuntimeException
 * para tornar falhas visíveis e facilitar o diagnóstico.
 */
public class AlvReportException extends RuntimeException {

    public AlvReportException(String message) {
        super(message);
    }

    public AlvReportException(String message, Throwable cause) {
        super(message, cause);
    }
}
