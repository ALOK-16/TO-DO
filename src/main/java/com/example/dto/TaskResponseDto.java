package com.example.dto;



import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;
@Data @Builder
public class TaskResponseDto {
    private Long id;
    private String category;
    private String title;
    private String description;
    private String link;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<AttachmentResponseDto> attachments;
}
