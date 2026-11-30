package turmalina.pweb3.exception;

public class CodigoExpedicaoEmUsoException extends RuntimeException {

    public CodigoExpedicaoEmUsoException(String codigo) {
        super("Já existe uma expedição com o código " + codigo + ".");
    }
}