package spring.internship.controller.web;

import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import spring.internship.model.Internship;
import spring.internship.service.CompanyService;
import spring.internship.service.InternshipService;
import spring.internship.service.StatisticsService;
import spring.internship.service.StudentService;
import spring.internship.service.TeacherService;

@Controller
public class HomeController {

    private final StudentService studentService;
    private final TeacherService teacherService;
    private final CompanyService companyService;
    private final InternshipService internshipService;
    private final StatisticsService statisticsService;

    public HomeController(StudentService studentService, TeacherService teacherService, CompanyService companyService,
            InternshipService internshipService, StatisticsService statisticsService) {
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.companyService = companyService;
        this.internshipService = internshipService;
        this.statisticsService = statisticsService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/home")
    public String home(Model model) {
        model.addAttribute("students", studentService.search("", 0).getTotalElements());
        model.addAttribute("teachers", teacherService.search("", 0).getTotalElements());
        model.addAttribute("companies", companyService.search("", 0).getTotalElements());
        Page<Internship> internships = internshipService.search("", 0);
        model.addAttribute("internships", internships);
        model.addAttribute("total", internships.getTotalElements());
        model.addAttribute("progress", internships.stream()
                .collect(Collectors.toMap(Internship::getId, internshipService::calculateProgress)));
        model.addAttribute("averageProgress", statisticsService.averageProgress());
        return "home";
    }

    // toutes les méthodes HTTP : un POST refusé est aussi transmis ici
    @RequestMapping("/access-denied")
    public String accessDenied() {
        return "accessDenied";
    }
}
