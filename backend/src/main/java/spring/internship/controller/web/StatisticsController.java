package spring.internship.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import spring.internship.service.StatisticsService;

@Controller
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/stats")
    public String stats(Model model) {
        model.addAttribute("byStatus", statisticsService.countByStatus());
        model.addAttribute("byCompany", statisticsService.countByCompany());
        model.addAttribute("byTeacher", statisticsService.countByTeacher());
        model.addAttribute("averageProgress", statisticsService.averageProgress());
        return "stats";
    }
}
