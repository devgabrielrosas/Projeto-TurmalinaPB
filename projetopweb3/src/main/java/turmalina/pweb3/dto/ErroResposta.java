package turmalina.pweb3.dto;

import java.time.Instant;
import java.util.List;

public record ErroResposta(Instant instante, int status, String mensagem, String caminho, List<ErroCampo> erros) {

    public record ErroCampo(String campo, String mensagem) {}
}
