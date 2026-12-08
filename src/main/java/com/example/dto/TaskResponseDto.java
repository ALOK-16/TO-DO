package com.example.dto;



import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.util.List;
@Data

@NoArgsConstructor
public class TaskResponseDto
{

    private Long id;
    private String category;
    private String title;
    private String description;
    private String link;
    private List<ImageResponseDto> images;
}
