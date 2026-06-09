package com.newapi.yzjs.security;

import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPrincipal implements UserDetails {

    private Long id;
    private String username;
    private String password;
    private Integer role;
    private Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(Long id, String username, Integer role, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.authorities = authorities;
    }

    public static UserPrincipal create(User user) {
        Collection<GrantedAuthority> authorities = getAuthorities(user.getRole());
        return new UserPrincipal(
                user.getId().longValue(),
                user.getUsername(),
                user.getPassword(),
                user.getRole(),
                authorities
        );
    }

    private static Collection<GrantedAuthority> getAuthorities(Integer role) {
        String roleName;
        if (role == null || role == Constants.ROLE_COMMON_USER) {
            roleName = "ROLE_USER";
        } else if (role == Constants.ROLE_ADMIN_USER) {
            roleName = "ROLE_ADMIN";
        } else if (role == Constants.ROLE_ROOT_USER) {
            roleName = "ROLE_ROOT";
        } else {
            roleName = "ROLE_USER";
        }
        return Collections.singletonList(new SimpleGrantedAuthority(roleName));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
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
