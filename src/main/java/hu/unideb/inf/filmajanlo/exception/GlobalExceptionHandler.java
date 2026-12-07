package hu.unideb.inf.filmajanlo.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(UzletiSzabalyException.class)
    public ResponseEntity<?> handleUzletiSzabaly(UzletiSzabalyException ex) {
        return ResponseEntity.status(ex.getStatus()).body(Map.of("hiba", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneral(Exception ex) {
        log.error("Varatlan szerveroldali hiba tortent: {}", ex.getMessage(), ex);
        return ResponseEntity.internalServerError().body(Map.of("hiba", "Váratlan szerverhiba történt."));
    }
}