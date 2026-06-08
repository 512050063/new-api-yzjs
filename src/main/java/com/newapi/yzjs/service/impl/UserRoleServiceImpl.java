
package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.UserRole;
import com.newapi.yzjs.mapper.UserRoleMapper;
import com.newapi.yzjs.service.IUserRoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements IUserRoleService {

    @Override
    public List<UserRole> getUserRolesByUserId(Long userId) {
        return baseMapper.selectByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignRolesToUser(Long userId, List<Long> roleIds) {
        baseMapper.deleteByUserId(userId);
        
        if (roleIds != null && !roleIds.isEmpty()) {
            long now = System.currentTimeMillis() / 1000;
            List<UserRole> userRoles = roleIds.stream()
                    .map(roleId -> {
                        UserRole userRole = new UserRole();
                        userRole.setUserId(userId);
                        userRole.setRoleId(roleId);
                        userRole.setCreatedAt(now);
                        userRole.setUpdatedAt(now);
                        userRole.setDeleted(0);
                        return userRole;
                    })
                    .collect(Collectors.toList());
            
            for (UserRole userRole : userRoles) {
                baseMapper.insert(userRole);
            }
        }
        return true;
    }

    @Override
    public List<Long> getRoleIdsByUserId(Long userId) {
        List<UserRole> userRoles = getUserRolesByUserId(userId);
        return userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
    }
}
