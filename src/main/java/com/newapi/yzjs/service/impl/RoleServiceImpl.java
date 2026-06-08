
package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.Role;
import com.newapi.yzjs.entity.RoleMenu;
import com.newapi.yzjs.mapper.RoleMapper;
import com.newapi.yzjs.mapper.RoleMenuMapper;
import com.newapi.yzjs.mapper.UserRoleMapper;
import com.newapi.yzjs.service.IRoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements IRoleService {

    @Autowired
    private RoleMenuMapper roleMenuMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Override
    public List<Role> getRolesByUserId(Long userId) {
        return baseMapper.selectRolesByUserId(userId);
    }

    @Override
    public List<Role> getAllRoles() {
        return baseMapper.selectAllRoles();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createRole(Role role) {
        long now = System.currentTimeMillis() / 1000;
        role.setCreatedAt(now);
        role.setUpdatedAt(now);
        role.setDeleted(0);
        return this.save(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRole(Role role) {
        role.setUpdatedAt(System.currentTimeMillis() / 1000);
        return this.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRole(Long id) {
        Role role = this.getById(id);
        if (role != null) {
            role.setDeleted(1);
            role.setUpdatedAt(System.currentTimeMillis() / 1000);
            this.updateById(role);
            
            roleMenuMapper.deleteByRoleId(id);
            userRoleMapper.deleteByRoleId(id);
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignMenusToRole(Long roleId, List<Long> menuIds) {
        roleMenuMapper.deleteByRoleId(roleId);
        
        if (menuIds != null && !menuIds.isEmpty()) {
            long now = System.currentTimeMillis() / 1000;
            List<RoleMenu> roleMenus = menuIds.stream()
                    .map(menuId -> {
                        RoleMenu roleMenu = new RoleMenu();
                        roleMenu.setRoleId(roleId);
                        roleMenu.setMenuId(menuId);
                        roleMenu.setCreatedAt(now);
                        roleMenu.setUpdatedAt(now);
                        roleMenu.setDeleted(0);
                        return roleMenu;
                    })
                    .collect(Collectors.toList());
            
            for (RoleMenu roleMenu : roleMenus) {
                roleMenuMapper.insert(roleMenu);
            }
        }
        return true;
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        List<RoleMenu> roleMenus = roleMenuMapper.selectByRoleId(roleId);
        return roleMenus.stream()
                .map(RoleMenu::getMenuId)
                .collect(Collectors.toList());
    }
}
