package com.techlab.excepciones;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

  @ExceptionHandler(RecursoNoEncontradoException.class)
  public ResponseEntity<Map<String, Object>> manejarNoEncontrado(RecursoNoEncontradoException ex) {
    Map<String, Object> cuerpo = new HashMap<>();
    cuerpo.put("mensaje", ex.getMessage());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(cuerpo);
  }

  @ExceptionHandler({ValidacionException.class, StockInsuficienteException.class})
  public ResponseEntity<Map<String, Object>> manejarErroresNegocio(RuntimeException ex) {
    Map<String, Object> cuerpo = new HashMap<>();
    cuerpo.put("mensaje", ex.getMessage());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cuerpo);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> manejarValidacion(MethodArgumentNotValidException ex) {
    Map<String, String> errores = new HashMap<>();
    ex.getBindingResult().getFieldErrors().forEach(error -> errores.put(error.getField(), error.getDefaultMessage()));

    Map<String, Object> cuerpo = new HashMap<>();
    cuerpo.put("mensaje", "Datos invalidos");
    cuerpo.put("errores", errores);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cuerpo);
  }
}
