package spring.internship.service.impl;

import java.util.EnumMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.internship.model.Internship;
import spring.internship.model.InternshipStatus;
import spring.internship.repository.InternshipRepository;
import spring.internship.service.InternshipService;
import spring.internship.service.StatisticsService;

@Service
@Transactional(readOnly = true)
public class StatisticsServiceImpl implements StatisticsService {

    private final InternshipRepository internshipRepository;
    private final InternshipService internshipService;

    public StatisticsServiceImpl(InternshipRepository internshipRepository, InternshipService internshipService) {
        this.internshipRepository = internshipRepository;
        this.internshipService = internshipService;
    }

    // tous les statuts sont présents, même avec 0 stage
    @Override
    public Map<InternshipStatus, Long> countByStatus() {
        Map<InternshipStatus, Long> counts = new EnumMap<>(InternshipStatus.class);
        for (InternshipStatus status : InternshipStatus.values()) {
            counts.put(status, internshipRepository.countByStatus(status));
        }
        return counts;
    }

    @Override
    public Map<String, Long> countByCompany() {
        return countBy(internship -> internship.getCompany().getName());
    }

    @Override
    public Map<String, Long> countByTeacher() {
        return countBy(internship -> internship.getTeacher().getFullName());
    }

    @Override
    public int averageProgress() {
        return (int) internshipRepository.findAll().stream()
                .mapToInt(internshipService::calculateProgress).average().orElse(0);
    }

    // shortcut: deux personnes ou entreprises de même nom sont comptées ensemble
    private Map<String, Long> countBy(Function<Internship, String> name) {
        return internshipRepository.findAll().stream()
                .collect(Collectors.groupingBy(name, TreeMap::new, Collectors.counting()));
    }
}
