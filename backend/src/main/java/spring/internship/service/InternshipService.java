package spring.internship.service;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.internship.model.Internship;

public interface InternshipService {

    // --- administrateur ---

    Page<Internship> search(String keyword, int page);

    Internship findById(Long id);

    // la date de fin doit suivre la date de début ; modifier l'enseignant = réaffectation
    Internship save(Internship internship);

    void delete(Long id);

    // --- enseignant et étudiant ---

    List<Internship> findForTeacher(String username);

    Internship findForStudent(String username);

    // refuse l'accès si l'utilisateur n'est ni l'encadrant ni l'étudiant du stage
    Internship findAccessible(Long id, String username);

    // étapes validées / toutes les étapes, en % (0 s'il n'y a aucune étape)
    int calculateProgress(Internship internship);
}
