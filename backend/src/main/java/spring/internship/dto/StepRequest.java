package spring.internship.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StepRequest(@NotBlank @Size(max = 100) String title, LocalDate dueDate) {
}
