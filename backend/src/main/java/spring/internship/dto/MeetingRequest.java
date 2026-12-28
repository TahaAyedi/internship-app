package spring.internship.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MeetingRequest(@NotNull LocalDateTime dateTime, @Size(max = 200) String location,
        @Size(max = 2000) String notes) {
}
