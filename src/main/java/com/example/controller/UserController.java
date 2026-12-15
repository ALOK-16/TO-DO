package com.example.controller;

import com.example.dto.DeleteAccountDto;
import com.example.dto.UpdateUserDto;
import com.example.dto.UserResponseDto;
import com.example.entity.User;
import com.example.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController
{
    @Autowired
    UserService userService;

    //GET-USER-BY-USERNAME
    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> getUserByUsername()
    {

       return ResponseEntity.ok(userService.getUserByUsername());
    }


    @PutMapping("/update")
    public ResponseEntity<UserResponseDto> updateUser(
            @Valid @RequestBody UpdateUserDto request) {

        UserResponseDto response = userService.updateUser(request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteUser(@RequestBody(required = false) DeleteAccountDto body) {

        userService.deleteUser(body);

        return ResponseEntity.ok("Account deleted successfully");
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate(); // clears cached UserDetails
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok("Logged out successfully");
    }

}
