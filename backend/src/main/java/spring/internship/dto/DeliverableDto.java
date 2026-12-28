package spring.internship.dto;

import java.time.LocalDateTime;

import spring.internship.model.Deliverable;

public record DeliverableDto(Long id, String title, String description, String url, LocalDateTime submittedAt) {

    public static DeliverableDto from(Deliverable d) {
        return new DeliverableDto(d.getId(), d.getTitle(), d.getDescription(), d.getUrl(), d.getSubmittedAt());
    }
}
