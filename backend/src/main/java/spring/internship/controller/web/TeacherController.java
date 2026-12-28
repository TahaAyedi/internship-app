package spring.internship.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.internship.exception.BusinessException;
import spring.internship.model.Teacher;
import spring.internship.service.TeacherService;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    // Liste paginée avec recherche
    @GetMapping("/index")
    public String index(Model model, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String keyword) {
        model.addAttribute("teachers", teacherService.search(keyword, page));
        model.addAttribute("keyword", keyword);
        return "teachers";
    }

    // Formulaire d'ajout
    @GetMapping("/form")
    public String form(Model model) {
        model.addAttribute("teacher", new Teacher());
        return "teacherForm";
    }

    // Ajouter l'enseignant et son compte de connexion
    @PostMapping("/save")
    public String save(Model model, @Valid Teacher teacher, BindingResult bindingResult,
            @RequestParam(defaultValue = "") String username, @RequestParam(defaultValue = "") String password,
            RedirectAttributes redirect) {
        model.addAttribute("username", username);
        if (bindingResult.hasErrors()) {
            return "teacherForm";
        }
        try {
            teacherService.create(teacher, username, password);
        } catch (BusinessException e) {
            // règle métier non respectée : rester sur le formulaire
            model.addAttribute("error", e.getMessage());
            return "teacherForm";
        }
        redirect.addFlashAttribute("message", "Teacher added");
        return "redirect:/teacher/index";
    }

    // Formulaire de modification
    @GetMapping("/edit")
    public String edit(Model model, @RequestParam Long id) {
        model.addAttribute("teacher", teacherService.findById(id));
        return "teacherForm";
    }

    @PostMapping("/update")
    public String update(Model model, @Valid Teacher teacher, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "teacherForm";
        }
        try {
            teacherService.update(teacher);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "teacherForm";
        }
        redirect.addFlashAttribute("message", "Teacher updated");
        return "redirect:/teacher/index";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, RedirectAttributes redirect) {
        try {
            teacherService.delete(id);
            redirect.addFlashAttribute("message", "Teacher deleted");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/index";
    }
}
