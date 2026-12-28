package spring.internship.dto;

import java.time.LocalDate;

import spring.internship.model.Internship;
import spring.internship.model.InternshipStatus;

public record InternshipDto(Long id, String subject, LocalDate startDate, LocalDate endDate, InternshipStatus status,
        String studentName, String studentEmail, String teacherName, String teacherEmail,
        String companyName, String companyAddress, int progress) {

    // progress est calculé par InternshipService
    public static InternshipDto from(Internship i, int progress) {
        return new InternshipDto(i.getId(), i.getSubject(), i.getStartDate(), i.getEndDate(), i.getStatus(),
                i.getStudent().getFullName(), i.getStudent().getEmail(),
                i.getTeacher().getFullName(), i.getTeacher().getEmail(),
                i.getCompany().getName(), i.getCompany().getAddress(), progress);
    }
}
