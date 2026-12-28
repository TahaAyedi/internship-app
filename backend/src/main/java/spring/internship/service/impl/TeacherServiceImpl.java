package spring.internship.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.internship.exception.BusinessException;
import spring.internship.exception.NotFoundException;
import spring.internship.model.Teacher;
import spring.internship.model.User;
import spring.internship.repository.InternshipRepository;
import spring.internship.repository.TeacherRepository;
import spring.internship.service.TeacherService;

@Service
@Transactional
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final InternshipRepository internshipRepository;
    private final AccountFactory accountFactory;

    public TeacherServiceImpl(TeacherRepository teacherRepository, InternshipRepository internshipRepository,
            AccountFactory accountFactory) {
        this.teacherRepository = teacherRepository;
        this.internshipRepository = internshipRepository;
        this.accountFactory = accountFactory;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Teacher> search(String keyword, int page) {
        return teacherRepository.search(Paging.keyword(keyword), Paging.of(page, "lastName", "firstName"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Teacher> findAll() {
        return teacherRepository.findAll(Sort.by("lastName", "firstName"));
    }

    @Override
    @Transactional(readOnly = true)
    public Teacher findById(Long id) {
        return teacherRepository.findById(id).orElseThrow(() -> new NotFoundException("Teacher not found"));
    }

    @Override
    public Teacher create(Teacher teacher, String username, String initialPassword) {
        checkUnique(teacher, null);
        User account = accountFactory.newAccount(username, initialPassword, "TEACHER");
        return teacherRepository.save(new Teacher(teacher.getFirstName(), teacher.getLastName(), teacher.getEmail(),
                account, teacher.getDepartment()));
    }

    // le compte de connexion n'est pas modifié
    @Override
    public Teacher update(Teacher teacher) {
        Teacher existing = findById(teacher.getId());
        checkUnique(teacher, existing.getId());
        existing.setFirstName(teacher.getFirstName());
        existing.setLastName(teacher.getLastName());
        existing.setEmail(teacher.getEmail());
        existing.setDepartment(teacher.getDepartment());
        return existing;
    }

    @Override
    public void delete(Long id) {
        Teacher teacher = findById(id);
        if (internshipRepository.existsByTeacherId(id)) {
            throw new BusinessException("This teacher supervises an internship. Assign another teacher first");
        }
        teacherRepository.delete(teacher);
    }

    private void checkUnique(Teacher teacher, Long ownId) {
        teacherRepository.findByEmailIgnoreCase(teacher.getEmail())
                .filter(found -> !found.getId().equals(ownId))
                .ifPresent(found -> {
                    throw new BusinessException("Another teacher already uses this email");
                });
    }
}
