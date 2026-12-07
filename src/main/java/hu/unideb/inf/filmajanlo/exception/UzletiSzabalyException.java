package hu.unideb.inf.filmajanlo.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class UzletiSzabalyException extends RuntimeException {
    private final HttpStatus status;

    public UzletiSzabalyException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}