package com.example.securityconfig;

import com.example.dto.LoginRequestDto;
import com.example.dto.LoginResponseDto;
import com.example.entity.RefreshToken;
import com.example.entity.User;
import com.example.entity.type.AuthProvider;
import com.example.repo.UserRepository;
import com.example.securityconfig.oauth2.service.OAuth2UserDetail;
import com.example.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;



@RequiredArgsConstructor
@Service
public class AuthService
{
    private final AuthenticationManager authenticationManager;
    private final AuthUtil authUtil;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;



    public LoginResponseDto login(LoginRequestDto loginRequestDto)
    {
        try
        {
            Authentication authentication = authenticationManager.authenticate
                    (
                            new UsernamePasswordAuthenticationToken(loginRequestDto.getUsername(), loginRequestDto.getPassword())
                    );

            UserDetail user = (UserDetail) authentication.getPrincipal();

            String accessToken = authUtil.generateAccessToken(user);

          RefreshToken refreshToken= refreshTokenService.createRefreshToken(user.getUsername());

            return new LoginResponseDto(accessToken,refreshToken.getRefreshToken() ,user.getId());
        }
        catch (Exception e)
        {
            e.printStackTrace();
            throw e;
        }
    }



}
