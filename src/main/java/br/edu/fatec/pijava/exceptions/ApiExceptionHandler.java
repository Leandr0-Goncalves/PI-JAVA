package br.edu.fatec.pijava.exceptions;

import java.util.Map;
import org.springframework.dao.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.*;
import org.springframework.web.servlet.resource.NoResourceFoundException;

// Converte erros e validações em respostas JSON.
@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(ApiException.class)
  ResponseEntity<?> api(ApiException e) {
    return ResponseEntity.status(e.getStatus()).body(Map.of("message", e.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<?> validation(MethodArgumentNotValidException e) {
    var errors =
        e.getBindingResult().getFieldErrors().stream()
            .map(f -> f.getField() + ": " + f.getDefaultMessage())
            .toList();
    return ResponseEntity.badRequest()
        .body(Map.of("message", "Dados inválidos. " + String.join("; ", errors), "errors", errors));
  }

  @ExceptionHandler({
    HttpMessageNotReadableException.class,
    MethodArgumentTypeMismatchException.class,
    org.springframework.web.bind.MissingServletRequestParameterException.class,
    HandlerMethodValidationException.class
  })
  ResponseEntity<?> malformed(Exception e) {
    return ResponseEntity.badRequest()
        .body(
            Map.of("message", "Requisição inválida. Confira os campos, datas e identificadores."));
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  ResponseEntity<?> integrity(Exception e) {
    return ResponseEntity.status(409)
        .body(
            Map.of(
                "message",
                "Já existe um registro com esses dados ou há vínculos que impedem a operação."));
  }

  @ExceptionHandler({CannotAcquireLockException.class, PessimisticLockingFailureException.class})
  ResponseEntity<?> concurrent(Exception e) {
    return ResponseEntity.status(409)
        .body(
            Map.of(
                "message",
                "Outro usuário está atualizando este registro. Atualize e tente novamente."));
  }

  @ExceptionHandler(NoResourceFoundException.class)
  ResponseEntity<?> missing(Exception e) {
    return ResponseEntity.status(404).body(Map.of("message", "Rota não encontrada."));
  }

  @ExceptionHandler(tools.jackson.core.JacksonException.class)
  ResponseEntity<?> json(Exception e) {
    return ResponseEntity.badRequest()
        .body(Map.of("message", "Dados inválidos para esta operação."));
  }
}
