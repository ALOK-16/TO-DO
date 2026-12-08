package com.example.securityconfig.oauth2.userinfo;

import java.util.Map;

public class GitHubOAuth2UserInfo extends OAuth2UserInfo
{

    public GitHubOAuth2UserInfo(Map<String,Object> attributes)
    {
        super(attributes);
    }
    @Override public String getId()        { return String.valueOf(attributes.get("id")); }
    @Override public String getName()      { return (String) attributes.get("login"); }
    @Override public String getEmail()     { return (String) attributes.get("email"); }
    @Override public String getAvatarUrl() { return (String) attributes.get("avatar_url"); }
}
