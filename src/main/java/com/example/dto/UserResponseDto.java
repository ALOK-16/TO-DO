package com.example.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {

    private Long id;
    private String username;
    private String email;
    private String avatarUrl;
    private String provider;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String accessToken;
}