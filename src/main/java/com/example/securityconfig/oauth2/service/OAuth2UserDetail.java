package com.example.securityconfig.oauth2.service;

import com.example.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

public class OAuth2UserDetail implements OAuth2User,UserDetails
{
    private final User user;
    private final Map<String,Object> attributes;

    public OAuth2UserDetail(User user, Map<String, Object> attributes)
    {
        this.user = user;
        this.attributes = attributes;
    }

    public Long getId()
    {
        return user.getId();
    }
    public String getEmail()
    {
        return user.getEmail();
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }


    //oauth
    @Override
    public String getName() {
        return user.getUsername();
    }



    @Override
    public String getPassword() {
        return null;
    }

    //user detail
    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.EMPTY_LIST;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

}
