package spring.internship.controller.web;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.internship.exception.BusinessException;
import spring.internship.model.Internship;
import spring.internship.model.InternshipStatus;
import spring.internship.service.CompanyService;
import spring.internship.service.InternshipService;
import spring.internship.service.StudentService;
import spring.internship.service.TeacherService;

@Controller
@RequestMapping("/internship")
public class InternshipController {

    private final InternshipService internshipService;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final CompanyService companyService;

    public InternshipController(InternshipService internshipService, StudentService studentService,
            TeacherService teacherService, CompanyService companyService) {
        this.internshipService = internshipService;
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.companyService = companyService;
    }

    // student, teacher et company sont relus en base à partir de leur id :
    // sans cette liste, "student.email=..." modifierait l'étudiant lui-même
    @InitBinder("internship")
    public void initBinder(WebDataBinder binder) {
        binder.setAllowedFields("id", "subject", "startDate", "endDate", "status", "student", "teacher", "company");
    }

    // Liste paginée avec recherche et avancement de chaque stage
    @GetMapping("/index")
    public String index(Model model, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String keyword) {
        Page<Internship> internships = internshipService.search(keyword, page);
        Map<Long, Integer> progress = internships.stream()
                .collect(Collectors.toMap(Internship::getId, internshipService::calculateProgress));
        model.addAttribute("internships", internships);
        model.addAttribute("progress", progress);
        model.addAttribute("keyword", keyword);
        return "internships";
    }

    // Formulaire d'ajout
    @GetMapping("/form")
    public String form(Model model) {
        model.addAttribute("internship", new Internship());
        return showForm(model);
    }

    // Formulaire de modification, qui permet aussi de changer d'enseignant
    @GetMapping("/edit")
    public String edit(Model model, @RequestParam Long id) {
        model.addAttribute("internship", internshipService.findById(id));
        return showForm(model);
    }

    // Ajout (sans id) ou modification (avec id)
    @PostMapping({"/save", "/update"})
    public String save(Model model, @Valid Internship internship, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return showForm(model);
        }
        try {
            internshipService.save(internship);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return showForm(model);
        }
        redirect.addFlashAttribute("message", internship.getId() == null ? "Internship added" : "Internship updated");
        return "redirect:/internship/index";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, RedirectAttributes redirect) {
        internshipService.delete(id);
        redirect.addFlashAttribute("message", "Internship deleted");
        return "redirect:/internship/index";
    }

    // listes des composants "select"
    private String showForm(Model model) {
        model.addAttribute("students", studentService.findWithoutInternship());
        model.addAttribute("teachers", teacherService.findAll());
        model.addAttribute("companies", companyService.findAll());
        model.addAttribute("statuses", InternshipStatus.values());
        return "internshipForm";
    }
}
