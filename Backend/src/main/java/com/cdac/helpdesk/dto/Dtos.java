package com.cdac.helpdesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request bodies for complaint and chat endpoints. */
public final class Dtos {
    private Dtos() {}
    public record ComplaintRequest(
        @NotBlank @Size(min = 5, max = 150, message = "Subject must be 5-150 characters") String subject,
        @NotBlank @Size(min = 20, max = 2000, message = "Description must be 20-2000 characters") String description,
        @Size(max = 60) String referenceNo) {}
    public record StatusRequest(@NotBlank String status, String remark) {}
    public record PriorityRequest(@NotBlank String priority, String reason) {}
    public record CommentRequest(@NotBlank String message, boolean internal) {}
    public record ReasonRequest(String reason) {}
    public record NoteRequest(String note) {}
    public record ChatRequest(@NotBlank @Size(max = 500) String message) {}
}
