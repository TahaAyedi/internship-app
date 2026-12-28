package spring.internship.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import spring.internship.model.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

    // recherche paginée par nom, prénom ou numéro
    @Query("select s from Student s where lower(concat(s.firstName, ' ', s.lastName)) like lower(concat('%', :keyword, '%'))"
            + " or lower(s.studentNumber) like lower(concat('%', :keyword, '%'))")
    Page<Student> search(@Param("keyword") String keyword, Pageable pageable);

    // étudiants à qui on peut encore attribuer un stage
    @Query("select s from Student s where not exists (select i from Internship i where i.student = s)"
            + " order by s.lastName, s.firstName")
    List<Student> findWithoutInternship();

    Optional<Student> findByEmailIgnoreCase(String email);

    Optional<Student> findByStudentNumberIgnoreCase(String studentNumber);
}
