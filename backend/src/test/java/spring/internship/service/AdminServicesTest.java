package spring.internship.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import spring.internship.exception.BusinessException;
import spring.internship.model.Company;
import spring.internship.model.Internship;
import spring.internship.model.InternshipStatus;
import spring.internship.model.Student;
import spring.internship.model.Teacher;
import spring.internship.model.User;

// Fonctions de l'administrateur, avec les données de DataInitializer
@SpringBootTest
@Transactional
class AdminServicesTest {

    @Autowired
    private StudentService studentService;
    @Autowired
    private TeacherService teacherService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private InternshipService internshipService;
    @Autowired
    private StatisticsService statisticsService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private EntityManager em;

    private void reload() {
        em.flush();
        em.clear();
    }

    private Student newStudent(String email, String number) {
        return new Student("New", "Person", email, null, number, "CS");
    }

    private Student student(String number) {
        return studentService.search(number, 0).getContent().get(0);
    }

    // objet reçu d'un formulaire : non rattaché à la base
    private Internship form(Long id, Student student, Teacher teacher, Company company) {
        Internship form = new Internship("Subject", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 5, 1),
                InternshipStatus.PLANNED, student, teacher, company);
        form.setId(id);
        return form;
    }

    @Test
    void creatingAStudentCreatesTheAccount() {
        Student created = studentService.create(newStudent("new@example.com", "ST900"), " newbie ", "password1");
        reload();
        User account = studentService.findById(created.getId()).getUser();
        assertEquals("newbie", account.getUsername());
        assertTrue(passwordEncoder.matches("password1", account.getPassword()));
        assertEquals("STUDENT", account.getRoles().iterator().next().getRole());
    }

    @Test
    void duplicatesAndWeakPasswordsAreRefused() {
        assertThrows(BusinessException.class,
                () -> studentService.create(newStudent("new@example.com", "ST900"), "student1", "password1"));
        assertThrows(BusinessException.class,
                () -> studentService.create(newStudent("AMINE.trabelsi@example.com", "ST900"), "newbie", "password1"));
        assertThrows(BusinessException.class,
                () -> studentService.create(newStudent("new@example.com", "st001"), "newbie", "password1"));
        assertThrows(BusinessException.class,
                () -> studentService.create(newStudent("new@example.com", "ST900"), "newbie", "short"));
        assertThrows(BusinessException.class,
                () -> studentService.create(newStudent("new@example.com", "ST900"), "newbie", "x".repeat(73)));
    }

    @Test
    void updatingAStudentKeepsTheAccountAndItsOwnEmail() {
        Student form = newStudent("amine.trabelsi@example.com", "ST001");
        form.setId(student("ST001").getId());
        studentService.update(form);
        reload();
        Student saved = student("ST001");
        assertEquals("New", saved.getFirstName());
        assertEquals("student1", saved.getUser().getUsername());
    }

    @Test
    void peopleAndCompaniesInUseCannotBeDeleted() {
        Internship internship = internshipService.findForStudent("student1");
        assertThrows(BusinessException.class, () -> studentService.delete(internship.getStudent().getId()));
        assertThrows(BusinessException.class, () -> teacherService.delete(internship.getTeacher().getId()));
        assertThrows(BusinessException.class, () -> companyService.delete(internship.getCompany().getId()));
    }

    @Test
    void deletingAStudentDeletesTheAccount() {
        studentService.delete(student("ST003").getId());
        reload();
        assertTrue(studentService.search("ST003", 0).isEmpty());
        assertEquals(null, em.find(User.class, "student3"));
    }

    @Test
    void editingACompanyKeepsItsInternships() {
        Internship internship = internshipService.findForStudent("student1");
        Company form = new Company("Renamed", null, null, null);
        form.setId(internship.getCompany().getId());
        companyService.save(form);
        reload();
        assertEquals("Renamed", internshipService.findForStudent("student1").getCompany().getName());
    }

    @Test
    void createsAnInternshipAndReassignsTheTeacher() {
        Internship existing = internshipService.findForStudent("student1");
        Teacher teacher1 = existing.getTeacher();
        Teacher teacher2 = internshipService.findForStudent("student2").getTeacher();
        Internship created = internshipService.save(form(null, student("ST003"), teacher1, existing.getCompany()));
        assertEquals(2, internshipService.findForTeacher("teacher1").size());

        internshipService.save(form(created.getId(), student("ST003"), teacher2, existing.getCompany()));
        reload();
        assertEquals(1, internshipService.findForTeacher("teacher1").size());
        assertEquals(2, internshipService.findForTeacher("teacher2").size());
    }

    @Test
    void invalidInternshipsAreRefused() {
        Internship existing = internshipService.findForStudent("student1");
        Teacher teacher = existing.getTeacher();
        Company company = existing.getCompany();
        // un seul stage par étudiant
        assertThrows(BusinessException.class,
                () -> internshipService.save(form(null, existing.getStudent(), teacher, company)));
        // l'étudiant d'un stage ne change pas
        assertThrows(BusinessException.class,
                () -> internshipService.save(form(existing.getId(), student("ST003"), teacher, company)));
        // date de fin égale à la date de début
        Internship sameDay = form(null, student("ST003"), teacher, company);
        sameDay.setEndDate(sameDay.getStartDate());
        assertThrows(BusinessException.class, () -> internshipService.save(sameDay));
    }

    @Test
    void searchIsPagedAndToleratesOddInput() {
        for (int i = 0; i < 5; i++) {
            studentService.create(newStudent("p" + i + "@example.com", "P" + i), "p" + i, "password1");
        }
        assertEquals(6, studentService.search("", 0).getNumberOfElements());
        assertEquals(2, studentService.search(null, 1).getNumberOfElements());
        assertEquals(6, studentService.search("", -1).getNumberOfElements());
        assertFalse(teacherService.search("leila", 0).isEmpty());
        assertFalse(companyService.search("demo", 0).isEmpty());
        assertFalse(internshipService.search("INVENTORY", 0).isEmpty());
    }

    @Test
    void statisticsMatchTheDemoData() {
        assertEquals(Map.of(InternshipStatus.PLANNED, 1L, InternshipStatus.IN_PROGRESS, 1L,
                InternshipStatus.COMPLETED, 0L), statisticsService.countByStatus());
        assertEquals(Map.of("Demo Software", 1L, "Sample Networks", 1L), statisticsService.countByCompany());
        assertEquals(Map.of("Leila Mansour", 1L, "Karim Haddad", 1L), statisticsService.countByTeacher());
        // moyenne de 33 % et 0 %
        assertEquals(16, statisticsService.averageProgress());
    }
}
