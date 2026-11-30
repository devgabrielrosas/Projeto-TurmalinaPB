package turmalina.pweb3.exception;

public class CodigoAmbientalEmUsoException extends RuntimeException {

    public CodigoAmbientalEmUsoException(String codigoAmbiental) {
        super("Já existe uma caverna com o código ambiental " + codigoAmbiental + ".");
    }
}
