package spring.internship.service;

import java.time.LocalDate;
import java.util.List;

import spring.internship.model.Step;

// username = utilisateur connecté : chaque méthode vérifie qu'il a accès au stage
public interface StepService {

    List<Step> findByInternship(Long internshipId, String username);

    // --- enseignant ---

    Step create(Long internshipId, String title, LocalDate dueDate, String username);

    Step update(Long stepId, String title, LocalDate dueDate, String username);

    void delete(Long stepId, String username);

    // SUBMITTED -> VALIDATED
    Step validate(Long stepId, String comment, String username);

    // SUBMITTED -> RETURNED
    Step returnToStudent(Long stepId, String comment, String username);

    // --- étudiant ---

    // TODO ou RETURNED -> SUBMITTED
    Step submit(Long stepId, String comment, String username);
}
