package br.com.simulador.erro;

import java.util.Map;
import java.util.TreeMap;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Todo erro sai no mesmo formato: um texto geral e a mensagem de cada campo. */
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> campos = new TreeMap<>();
        ex.getFieldErrors().forEach(erro -> campos.putIfAbsent(erro.getField(), erro.getDefaultMessage()));
        return ResponseEntity.badRequest().body(problema(HttpStatus.BAD_REQUEST, "Confira os campos informados.", campos));
    }

    @ExceptionHandler
    ResponseEntity<ProblemDetail> regraDeNegocio(RegraDeNegocioException ex) {
        return ResponseEntity.unprocessableEntity().body(problema(
                HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), Map.of(ex.getCampo(), ex.getMessage())));
    }

    @ExceptionHandler
    ResponseEntity<ProblemDetail> registroDuplicado(DataIntegrityViolationException ex) {
        logger.warn("Gravação recusada pelo banco", ex);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(problema(HttpStatus.CONFLICT, "Já existe um registro com esses dados.", Map.of()));
    }

    private static ProblemDetail problema(HttpStatus status, String mensagem, Map<String, String> campos) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, mensagem);
        problema.setProperty("campos", campos);
        return problema;
    }
}
