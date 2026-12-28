package spring.internship.dto;

import jakarta.validation.constraints.Size;

// commentaire envoyé avec submit, validate ou return
public record CommentRequest(@Size(max = 1000) String comment) {
}
