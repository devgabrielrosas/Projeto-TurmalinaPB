package turmalina.pweb3.exception;

public class MapaNaoEncontradoException extends RuntimeException {

    public MapaNaoEncontradoException(Long id) {
        super("Mapa não encontrado para a expedição " + id + ".");
    }
}