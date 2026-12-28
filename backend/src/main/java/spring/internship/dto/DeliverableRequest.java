package spring.internship.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// seuls les liens http(s) sont acceptés (évite les liens "javascript:")
public record DeliverableRequest(@NotBlank @Size(max = 100) String title, @Size(max = 1000) String description,
        @Size(max = 500) @Pattern(regexp = "^(https?://\\S+)?$", message = "must be an http or https link") String url) {
}
