package com.example.dto;

public record AttachmentResponseDto(Long id, String name, String contentType,
                                    long size, boolean viewable, String url) {}