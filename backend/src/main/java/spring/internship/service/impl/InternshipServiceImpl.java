package spring.internship.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.internship.exception.BusinessException;
import spring.internship.exception.NotFoundException;
import spring.internship.model.Internship;
import spring.internship.model.StepStatus;
import spring.internship.repository.InternshipRepository;
import spring.internship.repository.StepRepository;
import spring.internship.service.CompanyService;
import spring.internship.service.InternshipService;
import spring.internship.service.StudentService;
import spring.internship.service.TeacherService;

@Service
@Transactional
public class InternshipServiceImpl implements InternshipService {

    private final InternshipRepository internshipRepository;
    private final StepRepository stepRepository;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final CompanyService companyService;
    private final InternshipAccess access;

    public InternshipServiceImpl(InternshipRepository internshipRepository, StepRepository stepRepository,
            StudentService studentService, TeacherService teacherService, CompanyService companyService,
            InternshipAccess access) {
        this.internshipRepository = internshipRepository;
        this.stepRepository = stepRepository;
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.companyService = companyService;
        this.access = access;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Internship> search(String keyword, int page) {
        return internshipRepository.findBySubjectContainingIgnoreCase(Paging.keyword(keyword),
                Paging.of(page, "subject"));
    }

    @Override
    @Transactional(readOnly = true)
    public Internship findById(Long id) {
        return internshipRepository.findById(id).orElseThrow(() -> new NotFoundException("Internship not found"));
    }

    // id null = nouveau stage, sinon modification
    @Override
    public Internship save(Internship internship) {
        if (!internship.getEndDate().isAfter(internship.getStartDate())) {
            throw new BusinessException("The end date must be after the start date");
        }
        Long studentId = internship.getStudent().getId();
        Internship target;
        if (internship.getId() == null) {
            if (internshipRepository.existsByStudentId(studentId)) {
                throw new BusinessException("This student already has an internship");
            }
            target = new Internship();
            target.setStudent(studentService.findById(studentId));
        } else {
            target = findById(internship.getId());
            // le suivi (étapes, livrables) appartient à l'étudiant du stage
            if (!target.getStudent().getId().equals(studentId)) {
                throw new BusinessException("The student of an internship cannot be changed");
            }
        }
        target.setSubject(internship.getSubject());
        target.setStartDate(internship.getStartDate());
        target.setEndDate(internship.getEndDate());
        target.setStatus(internship.getStatus());
        target.setTeacher(teacherService.findById(internship.getTeacher().getId()));
        target.setCompany(companyService.findById(internship.getCompany().getId()));
        return internshipRepository.save(target);
    }

    @Override
    public void delete(Long id) {
        internshipRepository.delete(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Internship> findForTeacher(String username) {
        return internshipRepository.findByTeacherUserUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Internship findForStudent(String username) {
        return internshipRepository.findByStudentUserUsername(username)
                .orElseThrow(() -> new NotFoundException("You have no internship yet"));
    }

    @Override
    @Transactional(readOnly = true)
    public Internship findAccessible(Long id, String username) {
        return access.asMember(id, username);
    }

    // arrondi à l'entier inférieur : 100 % seulement si tout est validé
    @Override
    @Transactional(readOnly = true)
    public int calculateProgress(Internship internship) {
        long total = stepRepository.countByInternshipId(internship.getId());
        if (total == 0) {
            return 0;
        }
        long validated = stepRepository.countByInternshipIdAndStatus(internship.getId(), StepStatus.VALIDATED);
        return (int) (validated * 100 / total);
    }
}
