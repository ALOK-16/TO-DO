package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class UserResponseDto
{
    private Long id;
    private String username;
    private String email;
    private String avatarUrl;
    private String provider;

}
