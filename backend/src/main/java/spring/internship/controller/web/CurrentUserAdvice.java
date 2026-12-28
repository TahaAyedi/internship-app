package spring.internship.controller.web;

import java.security.Principal;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// nom affiché dans la barre du haut de toutes les pages
@ControllerAdvice(basePackages = "spring.internship.controller.web")
public class CurrentUserAdvice {

    // null sur la page de connexion
    @ModelAttribute("currentUser")
    public String currentUser(Principal principal) {
        return principal == null ? null : principal.getName();
    }
}
