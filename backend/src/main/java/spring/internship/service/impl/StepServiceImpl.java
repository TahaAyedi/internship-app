package spring.internship.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.internship.exception.BusinessException;
import spring.internship.exception.NotFoundException;
import spring.internship.model.Internship;
import spring.internship.model.Step;
import spring.internship.model.StepStatus;
import spring.internship.repository.StepRepository;
import spring.internship.service.StepService;

@Service
@Transactional
public class StepServiceImpl implements StepService {

    private final StepRepository stepRepository;
    private final InternshipAccess access;

    public StepServiceImpl(StepRepository stepRepository, InternshipAccess access) {
        this.stepRepository = stepRepository;
        this.access = access;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Step> findByInternship(Long internshipId, String username) {
        access.asMember(internshipId, username);
        return stepRepository.findByInternshipIdOrderByPosition(internshipId);
    }

    // la nouvelle étape est placée à la fin
    @Override
    public Step create(Long internshipId, String title, LocalDate dueDate, String username) {
        Internship internship = access.asTeacher(internshipId, username);
        int position = stepRepository.findFirstByInternshipIdOrderByPositionDesc(internshipId)
                .map(last -> last.getPosition() + 1).orElse(1);
        return stepRepository.save(new Step(title, dueDate, position, internship));
    }

    @Override
    public Step update(Long stepId, String title, LocalDate dueDate, String username) {
        Step step = findAsTeacher(stepId, username);
        step.setTitle(title);
        step.setDueDate(dueDate);
        return step;
    }

    @Override
    public void delete(Long stepId, String username) {
        Step step = findAsTeacher(stepId, username);
        // la retirer aussi de la liste du stage, sinon la cascade peut annuler la suppression
        step.getInternship().getSteps().remove(step);
        stepRepository.delete(step);
    }

    @Override
    public Step validate(Long stepId, String comment, String username) {
        Step step = findAsTeacher(stepId, username);
        changeStatus(step, StepStatus.VALIDATED, Set.of(StepStatus.SUBMITTED));
        step.setTeacherComment(comment);
        return step;
    }

    @Override
    public Step returnToStudent(Long stepId, String comment, String username) {
        Step step = findAsTeacher(stepId, username);
        changeStatus(step, StepStatus.RETURNED, Set.of(StepStatus.SUBMITTED));
        step.setTeacherComment(comment);
        return step;
    }

    @Override
    public Step submit(Long stepId, String comment, String username) {
        Step step = find(stepId);
        access.asStudent(step.getInternship().getId(), username);
        changeStatus(step, StepStatus.SUBMITTED, Set.of(StepStatus.TODO, StepStatus.RETURNED));
        step.setStudentComment(comment);
        return step;
    }

    private void changeStatus(Step step, StepStatus next, Set<StepStatus> allowedFrom) {
        if (!allowedFrom.contains(step.getStatus())) {
            throw new BusinessException("A step cannot go from " + step.getStatus() + " to " + next);
        }
        step.setStatus(next);
    }

    private Step find(Long stepId) {
        return stepRepository.findById(stepId).orElseThrow(() -> new NotFoundException("Step not found"));
    }

    private Step findAsTeacher(Long stepId, String username) {
        Step step = find(stepId);
        access.asTeacher(step.getInternship().getId(), username);
        return step;
    }
}
