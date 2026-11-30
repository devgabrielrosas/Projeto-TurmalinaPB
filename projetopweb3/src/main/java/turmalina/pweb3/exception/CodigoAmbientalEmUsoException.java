package turmalina.pweb3.exception;

public class CodigoAmbientalEmUsoException extends RuntimeException {

    public CodigoAmbientalEmUsoException(String codigoAmbiental) {
        this(codigoAmbiental, null);
    }

    public CodigoAmbientalEmUsoException(String codigoAmbiental, Throwable causa) {
        super("Já existe uma caverna com o código ambiental " + codigoAmbiental + ".", causa);
    }
}
