
package com.example.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserDto {

    @Size(min = 3, max = 50,
            message = "Username must be 3–50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$",
            message = "Username can only contain letters, numbers, underscores")
    private String username;

    @Size(min = 8,
            message = "Password must be at least 8 characters")
    private String password;

    private String currentPassword;

    @Email(message = "Invalid email format")
    private String email;

    private String avatarUrl;
}

