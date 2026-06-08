
package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.Menu;

import java.util.List;

public interface IMenuService extends IService<Menu> {

    List<Menu> getMenusByUserId(Long userId);

    List<Menu> getMenusByRoleId(Long roleId);

    List<Menu> getAllMenus();

    List<Menu> getMenuTree();

    boolean createMenu(Menu menu);

    boolean updateMenu(Menu menu);

    boolean deleteMenu(Long id);
}
