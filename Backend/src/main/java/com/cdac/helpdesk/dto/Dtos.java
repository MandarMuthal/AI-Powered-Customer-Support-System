package com.cdac.helpdesk.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
    public record CategoryRequest(
        @NotBlank @Size(min = 2, max = 60, message = "Category name must be 2-60 characters") String name,
        @NotBlank @Size(min = 2, max = 60, message = "Department must be 2-60 characters") String department,
        boolean active) {}
    public record FaqRequest(
        @NotBlank @Size(max = 200, message = "Question is too long") String question,
        @NotBlank @Size(max = 200, message = "Keywords are too long") String keywords,
        @NotBlank @Size(min = 5, max = 500, message = "Answer must be 5-500 characters") String answer,
        boolean active) {}
    public record SlaRequest(
        @Min(value = 1, message = "Hours must be between 1 and 720") @Max(value = 720, message = "Hours must be between 1 and 720") int critical,
        @Min(value = 1, message = "Hours must be between 1 and 720") @Max(value = 720, message = "Hours must be between 1 and 720") int high,
        @Min(value = 1, message = "Hours must be between 1 and 720") @Max(value = 720, message = "Hours must be between 1 and 720") int medium,
        @Min(value = 1, message = "Hours must be between 1 and 720") @Max(value = 720, message = "Hours must be between 1 and 720") int low) {}
}
