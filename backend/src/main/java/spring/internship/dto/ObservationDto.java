package spring.internship.dto;

import java.time.LocalDateTime;

import spring.internship.model.Observation;
import spring.internship.model.ObservationType;

public record ObservationDto(Long id, ObservationType type, String content, LocalDateTime createdAt) {

    public static ObservationDto from(Observation o) {
        return new ObservationDto(o.getId(), o.getType(), o.getContent(), o.getCreatedAt());
    }
}
