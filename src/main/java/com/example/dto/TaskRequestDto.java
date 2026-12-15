package com.example.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class TaskRequestDto {                       // create
    @NotBlank(message = "Category is required")
    @Size(max = 50, message = "Category max 50 characters")
    private String category;

    @NotBlank(message = "Title is required")
    @Size(min = 2, max = 100, message = "Title must be 2-100 characters")
    private String title;

    @Size(max = 1000, message = "Description max 1000 characters")
    private String description;

    @Pattern(regexp = "^(https?://).*", message = "Link must start with http:// or https://")
    private String link;

    @NotNull(message = "Task details are required")
    @Valid
    private TaskDetailsDto taskDetails;
}
