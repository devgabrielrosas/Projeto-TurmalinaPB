package turmalina.pweb3.exception;

public class CavernaNaoEncontradaException extends RuntimeException {

    public CavernaNaoEncontradaException(Long id) {
        super("Caverna com ID " + id + " não encontrada.");
    }
}
