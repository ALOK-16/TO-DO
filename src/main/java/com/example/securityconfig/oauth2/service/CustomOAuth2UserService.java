package com.example.securityconfig.oauth2.service;


import com.example.entity.User;
import com.example.entity.type.AuthProvider;
import com.example.repo.UserRepository;
import com.example.securityconfig.UserDetail;
import com.example.securityconfig.oauth2.userinfo.OAuth2UserInfo;
import com.example.securityconfig.oauth2.userinfo.OAuth2UserInfoFactory;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService
{
    private final UserRepository userRepository;
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException   //OAuthUserRequest contain access token +user detail
    {

           OAuth2User oAuth2User = super.loadUser(userRequest);

           String registrationId = userRequest.getClientRegistration().getRegistrationId();

           OAuth2UserInfo userInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(registrationId, oAuth2User.getAttributes());

           AuthProvider provider = AuthProvider.valueOf(registrationId.toUpperCase());

           User user = userRepository.findByProviderAndProviderId(provider, userInfo.getId())
                   .map(existing -> updateExistingUser(existing, userInfo))
                   .orElseGet(() -> createNewUser(userInfo, provider));

           return new OAuth2UserDetail(user, oAuth2User.getAttributes());

    }

    private User createNewUser(OAuth2UserInfo userInfo,AuthProvider provider)
    {
        String rawUsername;

        if (userInfo.getEmail() != null) {
            // Use the part before '@' from email, e.g. "john.doe@gmail.com" → "john_doe"
            rawUsername = userInfo.getEmail().split("@")[0];
        } else {
            rawUsername = userInfo.getName() + "_" + provider.name().toLowerCase();
        }

        // Sanitize: replace anything that isn't a letter, digit, or underscore
        String username = rawUsername.replaceAll("[^a-zA-Z0-9_]", "_");

        return userRepository.save(
                User.builder()
                        .username(username)
                        .email(userInfo.getEmail())
                        .provider(provider)
                        .providerId(userInfo.getId())
                        .avatarUrl(userInfo.getAvatarUrl())
                        .build()
        );
    }

    private User updateExistingUser(User user, OAuth2UserInfo userInfo) {
        user.setAvatarUrl(userInfo.getAvatarUrl());
        return userRepository.save(user);
    }
}
