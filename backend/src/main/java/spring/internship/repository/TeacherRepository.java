package spring.internship.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import spring.internship.model.Teacher;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    // recherche paginée par nom ou prénom
    @Query("select t from Teacher t where lower(concat(t.firstName, ' ', t.lastName)) like lower(concat('%', :keyword, '%'))")
    Page<Teacher> search(@Param("keyword") String keyword, Pageable pageable);

    Optional<Teacher> findByEmailIgnoreCase(String email);
}
