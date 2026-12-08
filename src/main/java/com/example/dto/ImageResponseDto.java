package com.example.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data

@NoArgsConstructor
public class ImageResponseDto
{
    private Long id;
    private String originalName;
    private String contentType;
    private Long size;
    private String url;
}
