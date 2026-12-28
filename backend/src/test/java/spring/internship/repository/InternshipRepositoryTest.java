package spring.internship.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.PageRequest;

import spring.internship.model.Company;
import spring.internship.model.Internship;
import spring.internship.model.InternshipStatus;
import spring.internship.model.Role;
import spring.internship.model.Step;
import spring.internship.model.Student;
import spring.internship.model.Teacher;
import spring.internship.model.User;

@DataJpaTest
class InternshipRepositoryTest {

    @Autowired
    private TestEntityManager em;
    @Autowired
    private InternshipRepository internshipRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private StepRepository stepRepository;

    private Internship internship;

    @BeforeEach
    void insertInternship() {
        Role role = em.persist(new Role("ANY", "test"));
        Teacher teacher = em.persist(new Teacher("Ada", "Teacher", "t@example.com",
                new User("ada", "x", true, List.of(role)), "CS"));
        Student student = em.persist(new Student("Bob", "Student", "s@example.com",
                new User("bob", "x", true, List.of(role)), "N42", "CS"));
        Company company = em.persist(new Company("ACME", null, null, null));
        internship = new Internship("Subject", LocalDate.now(), LocalDate.now().plusDays(1),
                InternshipStatus.PLANNED, student, teacher, company);
        internship.getSteps().add(new Step("Second", null, 2, internship));
        internship.getSteps().add(new Step("First", null, 1, internship));
        internshipRepository.save(internship);
        // vider le cache pour relire réellement la base
        em.flush();
        em.clear();
    }

    @Test
    void findsInternshipsOfTheTeacherOnly() {
        assertEquals(1, internshipRepository.findByTeacherUserUsername("ada").size());
        assertTrue(internshipRepository.findByTeacherUserUsername("bob").isEmpty());
    }

    @Test
    void findsInternshipOfTheStudentWithItsRelations() {
        Internship found = internshipRepository.findByStudentUserUsername("bob").orElseThrow();
        assertEquals("ACME", found.getCompany().getName());
        assertEquals("Ada Teacher", found.getTeacher().getFullName());
        assertEquals(List.of("First", "Second"), found.getSteps().stream().map(Step::getTitle).toList());
    }

    @Test
    void searchesStudentsByFullNameOrNumber() {
        assertEquals(1, studentRepository.search("bob stu", PageRequest.of(0, 5)).getTotalElements());
        assertEquals(1, studentRepository.search("n42", PageRequest.of(0, 5)).getTotalElements());
        assertEquals(0, studentRepository.search("nobody", PageRequest.of(0, 5)).getTotalElements());
    }

    @Test
    void deletingAnInternshipDeletesItsSteps() {
        internshipRepository.deleteById(internship.getId());
        em.flush();
        assertEquals(0, stepRepository.count());
        assertEquals(1, studentRepository.count());
    }
}
