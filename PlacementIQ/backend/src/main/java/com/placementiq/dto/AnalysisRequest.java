package com.placementiq.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnalysisRequest(
        @NotBlank(message = "Student name is required")
        @Size(max = 100, message = "Student name must be 100 characters or fewer")
        String studentName,

        @Email(message = "Enter a valid email address")
        String email,

        @NotBlank(message = "Resume text is required")
        @Size(min = 30, max = 20000, message = "Resume text must be between 30 and 20,000 characters")
        String resumeText,

        @NotBlank(message = "Job description is required")
        @Size(min = 20, max = 20000, message = "Job description must be between 20 and 20,000 characters")
        String jobDescription) {
}
