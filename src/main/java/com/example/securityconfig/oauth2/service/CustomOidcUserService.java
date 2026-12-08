package com.example.securityconfig.oauth2.service;

import com.example.entity.User;
import com.example.entity.type.AuthProvider;
import com.example.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {

    private final UserRepository userRepository;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest)
            throws OAuth2AuthenticationException {

        //  Step 1: Get user from Google (ID Token)
        OidcUser oidcUser = super.loadUser(userRequest);

        //  Step 2: Extract data (directly from ID token)
        String providerId = oidcUser.getSubject();   // sub
        String email = oidcUser.getEmail();
        String name = oidcUser.getFullName();
        String picture = oidcUser.getPicture();

        AuthProvider provider = AuthProvider.GOOGLE;

        //  Step 3: Save or update user
        User user = userRepository
                .findByProviderAndProviderId(provider, providerId)
                .map(existing -> updateExistingUser(existing, picture))
                .orElseGet(() -> createNewUser(email, name, picture, providerId, provider));

        //  Step 4: Return SAME OidcUser (important)
        return oidcUser;
    }

    private User createNewUser(String email, String name, String picture,
                               String providerId, AuthProvider provider) {

        String username = deriveUsername(email, name, provider);

        return userRepository.save(
                User.builder()
                        .username(username)
                        .email(email)
                        .provider(provider)
                        .providerId(providerId)
                        .avatarUrl(picture)
                        .build()
        );
    }

    private String deriveUsername(String email, String name, AuthProvider provider) {
        String base;

        if (email != null) {
            base = email.split("@")[0];           // "alok.shukla" from "alok.shukla@gmail.com"
        } else if (name != null) {
            base = name;
        } else {
            base = provider.name().toLowerCase();
        }

        // Replace any character that isn't a letter, digit, or underscore
        return base.replaceAll("[^a-zA-Z0-9_]", "_");
    }

    private User updateExistingUser(User user, String picture) {
        user.setAvatarUrl(picture);
        return userRepository.save(user);
    }
}