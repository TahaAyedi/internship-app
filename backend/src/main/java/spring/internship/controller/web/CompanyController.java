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
import spring.internship.model.Company;
import spring.internship.service.CompanyService;

@Controller
@RequestMapping("/company")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    // Liste paginée avec recherche
    @GetMapping("/index")
    public String index(Model model, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String keyword) {
        model.addAttribute("companies", companyService.search(keyword, page));
        model.addAttribute("keyword", keyword);
        return "companies";
    }

    // Formulaire d'ajout
    @GetMapping("/form")
    public String form(Model model) {
        model.addAttribute("company", new Company());
        return "companyForm";
    }

    // Formulaire de modification
    @GetMapping("/edit")
    public String edit(Model model, @RequestParam Long id) {
        model.addAttribute("company", companyService.findById(id));
        return "companyForm";
    }

    // Ajout (sans id) ou modification (avec id)
    @PostMapping({"/save", "/update"})
    public String save(@Valid Company company, BindingResult bindingResult, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "companyForm";
        }
        companyService.save(company);
        redirect.addFlashAttribute("message", company.getId() == null ? "Company added" : "Company updated");
        return "redirect:/company/index";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, RedirectAttributes redirect) {
        try {
            companyService.delete(id);
            redirect.addFlashAttribute("message", "Company deleted");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/company/index";
    }
}
