package turmalina.pweb3.exception;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;

import turmalina.pweb3.dto.ErroResposta;
import turmalina.pweb3.dto.ErroResposta.ErroCampo;


@RestControllerAdvice
public class TratadorGlobalExcecoes extends ResponseEntityExceptionHandler {

    @ExceptionHandler({
        CavernaNaoEncontradaException.class,
        ExpedicaoNaoEncontradaException.class,
        MapaNaoEncontradoException.class
    })
    public ResponseEntity<Object> tratarNaoEncontrada(
            RuntimeException exception,
            WebRequest request) {

        return responder(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler({
        CodigoAmbientalEmUsoException.class,
        CavernaEmUsoException.class,
        CodigoExpedicaoEmUsoException.class
    })
    public ResponseEntity<Object> tratarConflito(
            RuntimeException exception,
            WebRequest request) {

        return responder(HttpStatus.CONFLICT, exception.getMessage(), request);
    }

    @ExceptionHandler(ParametroInvalidoException.class)
    public ResponseEntity<Object> tratarParametroInvalido(ParametroInvalidoException exception, WebRequest request) {
        var erro = new ErroCampo(exception.getParametro(), exception.getMessage());
        return createResponseEntity(montarErro(HttpStatus.BAD_REQUEST, "Parâmetro inválido.", request, List.of(erro)),
                HttpHeaders.EMPTY, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> tratarConflitoIntegridade(
            DataIntegrityViolationException exception,
            WebRequest request) {

        return responder(
            HttpStatus.CONFLICT,
            "A operação viola uma restrição de integridade dos dados.",
            request
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> tratarNaoAutenticado(
            AuthenticationException exception,
            WebRequest request) {

        return responder(
            HttpStatus.UNAUTHORIZED,
            "Credenciais inválidas ou autenticação necessária.",
            request
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> tratarAcessoNegado(
            AccessDeniedException exception,
            WebRequest request) {

        return responder(
            HttpStatus.FORBIDDEN,
            "Você não possui permissão para realizar esta operação.",
            request
        );
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<ErroCampo> erros = exception.getBindingResult().getAllErrors().stream()
                .map(erro -> new ErroCampo(erro instanceof FieldError campo ? campo.getField() : erro.getObjectName(),
                        Objects.requireNonNullElse(erro.getDefaultMessage(), "Valor inválido.")))
                .toList();
        return handleExceptionInternal(exception, montarErro(status, "Dados inválidos.", request, erros),
                headers, status, request);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return handleExceptionInternal(exception, montarErro(status, "Corpo da requisição inválido ou ausente.",
                request, List.of()), headers, status, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> tratarErroInesperado(Exception exception, WebRequest request) {
        logger.error("Falha inesperada ao processar " + caminho(request), exception);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor.", request);
    }

    @Override
    protected ResponseEntity<Object> createResponseEntity(@Nullable Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        if (body instanceof ErroResposta) {
            return super.createResponseEntity(body, headers, status, request);
        }

        String mensagem = switch (status.value()) {
            case 400 -> "Parâmetros da requisição inválidos.";
            case 404 -> "Recurso não encontrado.";
            case 405 -> "Método HTTP não permitido.";
            case 406 -> "Formato de resposta não disponível.";
            case 415 -> "Tipo de conteúdo não suportado.";
            default -> "Não foi possível processar a requisição.";
        };
        return super.createResponseEntity(montarErro(status, mensagem, request, List.of()), headers, status, request);
    }

    private ResponseEntity<Object> responder(HttpStatus status, String mensagem, WebRequest request) {
        return ResponseEntity.status(status).body(montarErro(status, mensagem, request, List.of()));
    }

    private ErroResposta montarErro(HttpStatusCode status, String mensagem, WebRequest request, List<ErroCampo> erros) {
        return new ErroResposta(Instant.now(), status.value(), mensagem, caminho(request), erros);
    }

    private String caminho(WebRequest request) {
        return ((ServletWebRequest) request).getRequest().getRequestURI();
    }
}
