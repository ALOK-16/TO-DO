package com.example.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDto
{
    private String accessToken;
    private String refreshToken;
    private Long id;



}
