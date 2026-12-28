package spring.internship.dto;

import java.time.LocalDate;

import spring.internship.model.Step;
import spring.internship.model.StepStatus;

public record StepDto(Long id, String title, LocalDate dueDate, int position, StepStatus status,
        String studentComment, String teacherComment) {

    public static StepDto from(Step s) {
        return new StepDto(s.getId(), s.getTitle(), s.getDueDate(), s.getPosition(), s.getStatus(),
                s.getStudentComment(), s.getTeacherComment());
    }
}
