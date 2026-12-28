package spring.internship.exception;

// règle métier non respectée (409), par exemple valider une étape non soumise
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
