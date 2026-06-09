package com.newapi.yzjs.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.entity.User;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
                        .or()
                        .eq(User::getEmail, username)
        );

        if (user == null) {
            throw new UsernameNotFoundException("User not found with username or email: " + username);
        }

        if (user.getStatus() == null || user.getStatus() != Constants.USER_STATUS_ENABLED) {
            throw new BusinessException("User is disabled");
        }

        return UserPrincipal.create(user);
    }

    public UserDetails loadUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new UsernameNotFoundException("User not found with id: " + id);
        }
        return UserPrincipal.create(user);
    }
}
