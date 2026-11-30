package turmalina.pweb3.exception;

public class CavernaEmUsoException extends RuntimeException {

    public CavernaEmUsoException(Long id, Throwable causa) {
        super("A caverna com ID " + id + " possui registros vinculados que impedem a exclusão.", causa);
    }
}
