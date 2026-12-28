package spring.internship.exception;

// objet introuvable (404)
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
