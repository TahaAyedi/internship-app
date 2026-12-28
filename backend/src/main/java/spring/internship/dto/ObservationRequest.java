package spring.internship.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import spring.internship.model.ObservationType;

public record ObservationRequest(@NotNull ObservationType type, @NotBlank @Size(max = 2000) String content) {
}
