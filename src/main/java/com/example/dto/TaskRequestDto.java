package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskRequestDto {
    private String category;
    private String title;
    private String description;
    private String link;

    private TaskDetailsDto taskDetails;
}
