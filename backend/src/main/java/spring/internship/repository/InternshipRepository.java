package spring.internship.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.internship.model.Internship;
import spring.internship.model.InternshipStatus;

public interface InternshipRepository extends JpaRepository<Internship, Long> {

    Page<Internship> findBySubjectContainingIgnoreCase(String keyword, Pageable pageable);

    // stages encadrés par l'enseignant connecté
    List<Internship> findByTeacherUserUsername(String username);

    // stage de l'étudiant connecté
    Optional<Internship> findByStudentUserUsername(String username);

    long countByStatus(InternshipStatus status);

    // à vérifier avant de supprimer une personne ou une entreprise
    boolean existsByStudentId(Long studentId);

    boolean existsByTeacherId(Long teacherId);

    boolean existsByCompanyId(Long companyId);
}
