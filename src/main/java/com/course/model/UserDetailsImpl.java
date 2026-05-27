package com.course.model;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import lombok.Getter;

@Getter
public class UserDetailsImpl implements UserDetails, OAuth2User {
	private static final long serialVersionUID = 1L;
    private final Account account;
    private final Map<String, Object> attributes; 

    public UserDetailsImpl(Account account) {
        this.account = account;
        this.attributes = Collections.emptyMap();
    }

    // Constructor mới cho OAuth2
    public UserDetailsImpl(Account account, Map<String, Object> attributes) {
        this.account = account;
        this.attributes = attributes;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (account.getRole() != null) {
            return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + account.getRole().getRoleName()));
        }
        return Collections.emptyList();
    }

    @Override
    public String getPassword() {
        return account.getPassword();
    }

    @Override
    public String getUsername() {
        return account.getEmail();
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

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public String getName() {
        if (attributes.containsKey("email")) {
            return (String) attributes.get("email");
        }
        if (attributes.containsKey("sub")) { 
            return (String) attributes.get("sub");
        }
        if (attributes.containsKey("id")) { 
            return attributes.get("id").toString();
        }
        return account.getEmail(); 
    }
}