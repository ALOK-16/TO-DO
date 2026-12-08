package com.example.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDto
{
  private String username;
  private String password;
//  private String email;
}
