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
import spring.internship.model.Student;
import spring.internship.service.StudentService;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Liste paginée avec recherche
    @GetMapping("/index")
    public String index(Model model, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String keyword) {
        model.addAttribute("students", studentService.search(keyword, page));
        model.addAttribute("keyword", keyword);
        return "students";
    }

    // Formulaire d'ajout
    @GetMapping("/form")
    public String form(Model model) {
        model.addAttribute("student", new Student());
        return "studentForm";
    }

    // Ajouter l'étudiant et son compte de connexion
    @PostMapping("/save")
    public String save(Model model, @Valid Student student, BindingResult bindingResult,
            @RequestParam(defaultValue = "") String username, @RequestParam(defaultValue = "") String password,
            RedirectAttributes redirect) {
        model.addAttribute("username", username);
        if (bindingResult.hasErrors()) {
            return "studentForm";
        }
        try {
            studentService.create(student, username, password);
        } catch (BusinessException e) {
            // règle métier non respectée : rester sur le formulaire
            model.addAttribute("error", e.getMessage());
            return "studentForm";
        }
        redirect.addFlashAttribute("message", "Student added");
        return "redirect:/student/index";
    }

    // Formulaire de modification
    @GetMapping("/edit")
    public String edit(Model model, @RequestParam Long id) {
        model.addAttribute("student", studentService.findById(id));
        return "studentForm";
    }

    @PostMapping("/update")
    public String update(Model model, @Valid Student student, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "studentForm";
        }
        try {
            studentService.update(student);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "studentForm";
        }
        redirect.addFlashAttribute("message", "Student updated");
        return "redirect:/student/index";
    }

    // POST et non GET : un simple lien ne doit pas pouvoir supprimer
    @PostMapping("/delete")
    public String delete(@RequestParam Long id, RedirectAttributes redirect) {
        try {
            studentService.delete(id);
            redirect.addFlashAttribute("message", "Student deleted");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/index";
    }
}
