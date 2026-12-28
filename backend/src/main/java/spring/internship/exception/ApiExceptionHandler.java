package spring.internship.exception;

import java.util.Map;
import java.util.TreeMap;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import spring.internship.dto.ErrorDto;

// erreurs des contrôleurs REST, au format JSON
@RestControllerAdvice(basePackages = "spring.internship.controller.rest")
public class ApiExceptionHandler {

    private final MessageSource messages;

    public ApiExceptionHandler(MessageSource messages) {
        this.messages = messages;
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorDto> notFound(NotFoundException e) {
        return error(404, e.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorDto> business(BusinessException e) {
        return error(409, e.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDto> accessDenied(AccessDeniedException e) {
        return error(403, e.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorDto> badCredentials(AuthenticationException e) {
        return error(401, "Incorrect username or password");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDto> unreadable(HttpMessageNotReadableException e) {
        return error(400, "Invalid request body");
    }

    // par exemple /api/internships/abc
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorDto> typeMismatch(MethodArgumentTypeMismatchException e) {
        return error(400, "Invalid value for " + e.getName());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> validation(MethodArgumentNotValidException e) {
        Map<String, String> fields = new TreeMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> fields.putIfAbsent(f.getField(), translate(f.getDefaultMessage())));
        return ResponseEntity.badRequest().body(new ErrorDto(400, translate("Validation failed"), fields));
    }

    private ResponseEntity<ErrorDto> error(int status, String message) {
        return ResponseEntity.status(status).body(new ErrorDto(status, translate(message)));
    }

    // la clé est le texte anglais, rendu tel quel s'il n'est pas traduit
    private String translate(String text) {
        return messages.getMessage(text, null, LocaleContextHolder.getLocale());
    }
}
