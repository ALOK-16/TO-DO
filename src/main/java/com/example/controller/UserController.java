package com.example.controller;

import com.example.dto.UserResponseDto;
import com.example.entity.User;
import com.example.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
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
//       Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//       String username=authentication.getName();
//       User user=userService.getUserByUsername(username);
       return ResponseEntity.ok(userService.getUserByUsername());
    }

    @PutMapping("/update")
    public ResponseEntity<String> updateUser(@RequestBody User user)
    {
      userService.updateUser(user);
       return ResponseEntity.ok("User Data Updated Successfully!");
    }

    @DeleteMapping("delete/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id)
    {
        userService.deleteUserBYId(id);
        return ResponseEntity.ok("User Deleted Successfully");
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
