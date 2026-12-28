package spring.internship.dto;

import java.util.Map;

// fields : erreurs de validation (champ -> message), vide sinon
public record ErrorDto(int status, String message, Map<String, String> fields) {

    public ErrorDto(int status, String message) {
        this(status, message, Map.of());
    }
}
