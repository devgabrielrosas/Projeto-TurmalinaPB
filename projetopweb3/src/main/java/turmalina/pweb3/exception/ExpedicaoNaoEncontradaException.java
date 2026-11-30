package turmalina.pweb3.exception;

public class ExpedicaoNaoEncontradaException extends RuntimeException {

    public ExpedicaoNaoEncontradaException(Long id) {
        super("Expedição com ID " + id + " não encontrada.");
    }
}