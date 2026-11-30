package turmalina.pweb3.exception;

public class ParametroInvalidoException extends RuntimeException {

    private final String parametro;

    public ParametroInvalidoException(String parametro, String mensagem) {
        super(mensagem);
        this.parametro = parametro;
    }

    public String getParametro() {
        return parametro;
    }
}
