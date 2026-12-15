package com.example.controller;

import com.example.dto.LoginRequestDto;
import com.example.dto.LoginResponseDto;
import com.example.dto.RefreshRequestDto;
import com.example.dto.RegisterRequestDto;
import com.example.entity.RefreshToken;
import com.example.entity.User;
import com.example.securityconfig.AuthService;
import com.example.securityconfig.AuthUtil;
import com.example.securityconfig.UserDetail;
import com.example.service.RefreshTokenService;
import com.example.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController
{
  private final UserService userService;
  private final AuthService authService;
  private final RefreshTokenService refreshTokenService;
  private final AuthUtil authUtil;

  @Autowired
  public AuthController(UserService userService,AuthService authService,RefreshTokenService refreshTokenService,AuthUtil authUtil)
  {
      this.userService=userService;
      this.authService=authService;
      this.refreshTokenService=refreshTokenService;
      this.authUtil=authUtil;
  }

    //REGISTER-USER
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequestDto request)
    {
        userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("User Created Successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto loginRequestDto)
    {
        return ResponseEntity.ok(authService.login(loginRequestDto));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDto> refresh(@RequestBody RefreshRequestDto request)
    {
      RefreshToken newRefreshToken= refreshTokenService.rotateRefreshToken(request.getRefreshToken());

        UserDetail userDetail= new UserDetail(newRefreshToken.getUser());
        String newAccessToken=authUtil.generateAccessToken(userDetail);

        return ResponseEntity.ok(new LoginResponseDto(newAccessToken,newRefreshToken.getRefreshToken(),newRefreshToken.getUser().getId()));
    }

    @PostMapping("/logout-all")
    public ResponseEntity<String> logoutAll(@RequestBody RefreshRequestDto request)
    {
        RefreshToken token=refreshTokenService.getByToken(request.getRefreshToken());

        String username =
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName();

        if (!token.getUser().getUsername().equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You cannot logout another user's sessions");
        }
        refreshTokenService.invalidateAllUserTokens(token.getUser());
        return ResponseEntity.ok("Logged out All successfully");
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestBody RefreshRequestDto request,
                                         @AuthenticationPrincipal UserDetail currentUser) {
        RefreshToken token = refreshTokenService.getByToken(request.getRefreshToken());

        if (!token.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(403).body("Forbidden");
        }

        refreshTokenService.deleteByToken(token.getRefreshToken());
        return ResponseEntity.ok("Logged out successfully");
    }



}
