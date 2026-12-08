package com.example.securityconfig.oauth2.userinfo;

import java.util.Map;

public class OAuth2UserInfoFactory
{
    public static OAuth2UserInfo getOAuth2UserInfo(String registrationId, Map<String, Object> attributes)
    {
        return switch (registrationId.toLowerCase()) {
            case "google"   -> new GoogleOAuth2UserInfo(attributes);
            case "github"   -> new GitHubOAuth2UserInfo(attributes);
            default -> throw new RuntimeException("Unsupported provider: " + registrationId);
        };
    }
}
