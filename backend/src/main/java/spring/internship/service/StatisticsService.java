package spring.internship.service;

import java.util.Map;

import spring.internship.model.InternshipStatus;

public interface StatisticsService {

    Map<InternshipStatus, Long> countByStatus();

    Map<String, Long> countByCompany();

    Map<String, Long> countByTeacher();

    // moyenne de l'avancement de tous les stages, en %
    int averageProgress();
}
