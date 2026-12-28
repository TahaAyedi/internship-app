package spring.internship.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import spring.internship.model.Company;
import spring.internship.model.Internship;
import spring.internship.model.InternshipStatus;
import spring.internship.model.Observation;
import spring.internship.model.ObservationType;
import spring.internship.model.Role;
import spring.internship.model.Step;
import spring.internship.model.StepStatus;
import spring.internship.model.Student;
import spring.internship.model.Teacher;
import spring.internship.model.User;
import spring.internship.repository.CompanyRepository;
import spring.internship.repository.InternshipRepository;
import spring.internship.repository.RoleRepository;
import spring.internship.repository.StudentRepository;
import spring.internship.repository.TeacherRepository;
import spring.internship.repository.UserRepository;

// Données de démonstration, insérées uniquement si la base est vide
@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CompanyRepository companyRepository;
    private final InternshipRepository internshipRepository;
    private final PasswordEncoder passwordEncoder;
    private final String demoPassword;

    public DataInitializer(RoleRepository roleRepository, UserRepository userRepository,
            StudentRepository studentRepository, TeacherRepository teacherRepository,
            CompanyRepository companyRepository, InternshipRepository internshipRepository,
            PasswordEncoder passwordEncoder, @Value("${app.demo-password}") String demoPassword) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.companyRepository = companyRepository;
        this.internshipRepository = internshipRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoPassword = demoPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        Role admin = roleRepository.save(new Role("ADMIN", "Pedagogical administrator"));
        Role teacher = roleRepository.save(new Role("TEACHER", "Supervising teacher"));
        Role student = roleRepository.save(new Role("STUDENT", "Intern"));

        userRepository.save(account("admin", admin));

        Teacher t1 = teacherRepository.save(new Teacher("Leila", "Mansour", "leila.mansour@example.com",
                account("teacher1", teacher), "Computer Science"));
        Teacher t2 = teacherRepository.save(new Teacher("Karim", "Haddad", "karim.haddad@example.com",
                account("teacher2", teacher), "Networks"));

        Student s1 = studentRepository.save(new Student("Amine", "Trabelsi", "amine.trabelsi@example.com",
                account("student1", student), "ST001", "Software Engineering"));
        Student s2 = studentRepository.save(new Student("Sarra", "Ben Ali", "sarra.benali@example.com",
                account("student2", student), "ST002", "Software Engineering"));
        // sans stage, pour tester la création par l'administrateur
        studentRepository.save(new Student("Youssef", "Gharbi", "youssef.gharbi@example.com",
                account("student3", student), "ST003", "Networks"));

        Company c1 = companyRepository.save(new Company("Demo Software", "12 Example Street, Sfax",
                "Nadia Karray", "contact@demo-software.example"));
        Company c2 = companyRepository.save(new Company("Sample Networks", "5 Sample Avenue, Tunis",
                "Hedi Jaziri", "contact@sample-networks.example"));

        LocalDate today = LocalDate.now();
        Internship i1 = new Internship("Inventory tracking web application", today.minusWeeks(4), today.plusWeeks(8),
                InternshipStatus.IN_PROGRESS, s1, t1, c1);
        Step specification = new Step("Specification", today.minusWeeks(2), 1, i1);
        specification.setStatus(StepStatus.VALIDATED);
        Step design = new Step("Design", today, 2, i1);
        design.setStatus(StepStatus.SUBMITTED);
        design.setStudentComment("Class diagram finished.");
        i1.getSteps().addAll(List.of(specification, design, new Step("Development", today.plusWeeks(5), 3, i1)));
        i1.getObservations().add(new Observation(ObservationType.RECOMMENDATION,
                "Write the tests as you go, not at the end.", i1));
        internshipRepository.save(i1);

        internshipRepository.save(new Internship("Network monitoring dashboard", today.plusWeeks(2),
                today.plusWeeks(14), InternshipStatus.PLANNED, s2, t2, c2));
    }

    private User account(String username, Role role) {
        return new User(username, passwordEncoder.encode(demoPassword), true, List.of(role));
    }
}
