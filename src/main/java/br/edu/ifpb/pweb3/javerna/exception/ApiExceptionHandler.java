package br.edu.ifpb.pweb3.javerna.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            org.springframework.http.HttpHeaders headers, org.springframework.http.HttpStatusCode status,
            org.springframework.web.context.request.WebRequest request) {
        var campos = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> new CampoInvalido(erro.getField(), erro.getDefaultMessage())).toList();
        return ResponseEntity.badRequest().body(new ErroApi(Instant.now(), 400, "Dados inválidos.",
                ((org.springframework.web.context.request.ServletWebRequest) request).getRequest().getRequestURI(),
                campos));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            org.springframework.http.HttpHeaders headers, org.springframework.http.HttpStatusCode status,
            org.springframework.web.context.request.WebRequest request) {
        var servlet = (org.springframework.web.context.request.ServletWebRequest) request;
        return ResponseEntity.status(status).headers(headers).body(new ErroApi(Instant.now(), status.value(),
                "Requisição não pôde ser processada.", servlet.getRequest().getRequestURI(), List.of()));
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroApi> naoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest request) {
        return erro(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroApi> conflito(HttpServletRequest request) {
        return erro(HttpStatus.CONFLICT, "A operação viola uma regra de integridade.", request);
    }

    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
    public ResponseEntity<ErroApi> credenciaisInvalidas(HttpServletRequest request) {
        return erro(HttpStatus.UNAUTHORIZED, "Credenciais inválidas.", request);
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ErroApi> proibido(HttpServletRequest request) {
        return erro(HttpStatus.FORBIDDEN, "Perfil sem permissão.", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroApi> inesperado(Exception ex, HttpServletRequest request) {
        LoggerFactory.getLogger(ApiExceptionHandler.class).error("Erro ao processar a requisição", ex);
        return erro(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno.", request);
    }

    private ResponseEntity<ErroApi> erro(HttpStatus status, String mensagem, HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ErroApi(
                Instant.now(), status.value(), mensagem, request.getRequestURI(), List.of()));
    }

    public record ErroApi(Instant instante, int status, String mensagem, String caminho, List<CampoInvalido> campos) {}
    public record CampoInvalido(String campo, String mensagem) {}
}
