
package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.UserRole;

import java.util.List;

public interface IUserRoleService extends IService<UserRole> {

    List<UserRole> getUserRolesByUserId(Long userId);

    boolean assignRolesToUser(Long userId, List<Long> roleIds);

    List<Long> getRoleIdsByUserId(Long userId);
}
