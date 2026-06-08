
package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.Role;

import java.util.List;

public interface IRoleService extends IService<Role> {

    List<Role> getRolesByUserId(Long userId);

    List<Role> getAllRoles();

    boolean createRole(Role role);

    boolean updateRole(Role role);

    boolean deleteRole(Long id);

    boolean assignMenusToRole(Long roleId, List<Long> menuIds);

    List<Long> getMenuIdsByRoleId(Long roleId);
}
