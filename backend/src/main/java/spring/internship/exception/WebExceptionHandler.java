package spring.internship.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

// erreurs des contrôleurs MVC, affichées dans la page error.html
@ControllerAdvice(basePackages = "spring.internship.controller.web")
public class WebExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(NotFoundException e, Model model) {
        return errorPage(model, 404, e.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String business(BusinessException e, Model model) {
        return errorPage(model, 409, e.getMessage());
    }

    private String errorPage(Model model, int status, String detail) {
        model.addAttribute("status", status);
        model.addAttribute("detail", detail);
        return "error";
    }
}
