package spring.internship.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import spring.internship.exception.BusinessException;
import spring.internship.exception.NotFoundException;
import spring.internship.model.Internship;
import spring.internship.model.ObservationType;
import spring.internship.model.Step;
import spring.internship.model.StepStatus;

// Suivi d'un stage. Données de DataInitializer : student1 est encadré par teacher1, student2 par teacher2
@SpringBootTest
@Transactional
class FollowUpServicesTest {

    @Autowired
    private InternshipService internshipService;
    @Autowired
    private StepService stepService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private ObservationService observationService;
    @Autowired
    private DeliverableService deliverableService;
    @Autowired
    private EntityManager em;

    private Internship internship;
    private Long id;

    @BeforeEach
    void loadInternship() {
        internship = internshipService.findForStudent("student1");
        id = internship.getId();
    }

    private void reload() {
        em.flush();
        em.clear();
    }

    private Step stepWith(StepStatus status) {
        Step step = stepService.create(id, "Test step", null, "teacher1");
        step.setStatus(status);
        return step;
    }

    private void assertDenied(Executable action) {
        assertThrows(AccessDeniedException.class, action);
    }

    // --- changements de statut : chaque statut de départ est testé ---

    @ParameterizedTest
    @EnumSource(StepStatus.class)
    void studentSubmitsOnlyTodoOrReturnedSteps(StepStatus from) {
        Step step = stepWith(from);
        if (from == StepStatus.TODO || from == StepStatus.RETURNED) {
            stepService.submit(step.getId(), "done", "student1");
            reload();
            Step saved = em.find(Step.class, step.getId());
            assertEquals(StepStatus.SUBMITTED, saved.getStatus());
            assertEquals("done", saved.getStudentComment());
        } else {
            assertThrows(BusinessException.class, () -> stepService.submit(step.getId(), null, "student1"));
            assertEquals(from, step.getStatus());
        }
    }

    @ParameterizedTest
    @EnumSource(StepStatus.class)
    void teacherValidatesOnlySubmittedSteps(StepStatus from) {
        Step step = stepWith(from);
        if (from == StepStatus.SUBMITTED) {
            assertEquals(StepStatus.VALIDATED, stepService.validate(step.getId(), "ok", "teacher1").getStatus());
        } else {
            assertThrows(BusinessException.class, () -> stepService.validate(step.getId(), null, "teacher1"));
            assertEquals(from, step.getStatus());
        }
    }

    @ParameterizedTest
    @EnumSource(StepStatus.class)
    void teacherReturnsOnlySubmittedSteps(StepStatus from) {
        Step step = stepWith(from);
        if (from == StepStatus.SUBMITTED) {
            Step returned = stepService.returnToStudent(step.getId(), "redo", "teacher1");
            assertEquals(StepStatus.RETURNED, returned.getStatus());
            assertEquals("redo", returned.getTeacherComment());
        } else {
            assertThrows(BusinessException.class, () -> stepService.returnToStudent(step.getId(), null, "teacher1"));
            assertEquals(from, step.getStatus());
        }
    }

    // --- avancement ---

    @Test
    void progressIsTheShareOfValidatedSteps() {
        // démonstration : 1 étape validée sur 3
        assertEquals(33, internshipService.calculateProgress(internship));
        for (Step step : stepService.findByInternship(id, "teacher1")) {
            step.setStatus(StepStatus.VALIDATED);
        }
        assertEquals(100, internshipService.calculateProgress(internship));
    }

    @Test
    void progressIsZeroWithoutSteps() {
        assertEquals(0, internshipService.calculateProgress(internshipService.findForStudent("student2")));
    }

    // --- étapes, réunions, observations, livrables ---

    @Test
    void newStepsAreAddedAtTheEnd() {
        stepService.create(id, "Defense", null, "teacher1");
        List<Step> steps = stepService.findByInternship(id, "student1");
        assertEquals("Defense", steps.get(3).getTitle());
        assertEquals(4, steps.get(3).getPosition());
    }

    @Test
    void deletedItemsStayDeletedEvenWhenTheListsAreLoaded() {
        Step step = stepService.create(id, "Wrong", null, "teacher1");
        var meeting = meetingService.create(id, LocalDateTime.now(), "Room 1", null, "teacher1");
        var deliverable = deliverableService.create(id, "Report", null, "https://example.com", "student1");
        reload();
        Internship loaded = internshipService.findById(id);
        assertEquals(4, loaded.getSteps().size());
        assertEquals(1, loaded.getMeetings().size());
        assertEquals(1, loaded.getDeliverables().size());

        stepService.delete(step.getId(), "teacher1");
        meetingService.delete(meeting.getId(), "teacher1");
        deliverableService.delete(deliverable.getId(), "student1");
        reload();
        assertEquals(3, stepService.findByInternship(id, "teacher1").size());
        assertTrue(meetingService.findByInternship(id, "teacher1").isEmpty());
        assertTrue(deliverableService.findByInternship(id, "teacher1").isEmpty());
    }

    @Test
    void studentReadsMeetingsAndObservations() {
        meetingService.create(id, LocalDateTime.now(), "Room 1", "Bring the diagram", "teacher1");
        observationService.create(id, ObservationType.OBSERVATION, "Good start", "teacher1");
        assertEquals(1, meetingService.findByInternship(id, "student1").size());
        assertEquals(2, observationService.findByInternship(id, "student1").size());
    }

    // --- droits d'accès ---

    @Test
    void outsidersCannotReadTheInternship() {
        for (String outsider : List.of("teacher2", "student2", "admin")) {
            assertDenied(() -> internshipService.findAccessible(id, outsider));
            assertDenied(() -> stepService.findByInternship(id, outsider));
            assertDenied(() -> meetingService.findByInternship(id, outsider));
            assertDenied(() -> observationService.findByInternship(id, outsider));
            assertDenied(() -> deliverableService.findByInternship(id, outsider));
        }
    }

    @Test
    void onlyTheSupervisingTeacherWritesTheFollowUp() {
        Step step = stepWith(StepStatus.SUBMITTED);
        var meeting = meetingService.create(id, LocalDateTime.now(), null, null, "teacher1");
        for (String other : List.of("teacher2", "student1")) {
            assertDenied(() -> stepService.create(id, "x", null, other));
            assertDenied(() -> stepService.update(step.getId(), "x", null, other));
            assertDenied(() -> stepService.delete(step.getId(), other));
            assertDenied(() -> stepService.validate(step.getId(), null, other));
            assertDenied(() -> stepService.returnToStudent(step.getId(), null, other));
            assertDenied(() -> meetingService.create(id, LocalDateTime.now(), null, null, other));
            assertDenied(() -> meetingService.update(meeting.getId(), LocalDateTime.now(), null, null, other));
            assertDenied(() -> meetingService.delete(meeting.getId(), other));
            assertDenied(() -> observationService.create(id, ObservationType.OBSERVATION, "x", other));
        }
    }

    @Test
    void onlyTheStudentSubmitsStepsAndDeliverables() {
        Step step = stepWith(StepStatus.TODO);
        var deliverable = deliverableService.create(id, "Report", null, null, "student1");
        for (String other : List.of("teacher1", "student2")) {
            assertDenied(() -> stepService.submit(step.getId(), null, other));
            assertDenied(() -> deliverableService.create(id, "x", null, null, other));
            assertDenied(() -> deliverableService.delete(deliverable.getId(), other));
        }
    }

    @Test
    void teacherSeesOnlyAssignedInternships() {
        assertEquals(List.of(id), internshipService.findForTeacher("teacher1").stream().map(Internship::getId).toList());
    }

    @Test
    void missingObjectsAreReported() {
        assertThrows(NotFoundException.class, () -> internshipService.findForStudent("student3"));
        assertThrows(NotFoundException.class, () -> internshipService.findAccessible(-1L, "teacher1"));
        assertThrows(NotFoundException.class, () -> stepService.validate(-1L, null, "teacher1"));
    }
}
