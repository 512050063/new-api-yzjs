
package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.Menu;
import com.newapi.yzjs.mapper.MenuMapper;
import com.newapi.yzjs.mapper.RoleMenuMapper;
import com.newapi.yzjs.service.IMenuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements IMenuService {

    @Autowired
    private RoleMenuMapper roleMenuMapper;

    @Override
    public List<Menu> getMenusByUserId(Long userId) {
        List<Menu> menus = baseMapper.selectMenusByUserId(userId);
        return buildMenuTree(menus, 0L);
    }

    @Override
    public List<Menu> getMenusByRoleId(Long roleId) {
        List<Menu> menus = baseMapper.selectMenusByRoleId(roleId);
        return buildMenuTree(menus, 0L);
    }

    @Override
    public List<Menu> getAllMenus() {
        return baseMapper.selectAllMenus();
    }

    @Override
    public List<Menu> getMenuTree() {
        List<Menu> allMenus = baseMapper.selectMenuTree();
        return buildMenuTree(allMenus, 0L);
    }

    private List<Menu> buildMenuTree(List<Menu> menus, Long parentId) {
        List<Menu> tree = new ArrayList<>();
        for (Menu menu : menus) {
            if (menu.getPid().equals(parentId)) {
                List<Menu> children = buildMenuTree(menus, menu.getId());
                if (children.size() > 0) {
                    menu.setChildren(children);
                }
                tree.add(menu);
            }
        }
        return tree;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createMenu(Menu menu) {
        long now = System.currentTimeMillis() / 1000;
        menu.setCreatedAt(now);
        menu.setUpdatedAt(now);
        menu.setDeleted(0);
        return this.save(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMenu(Menu menu) {
        menu.setUpdatedAt(System.currentTimeMillis() / 1000);
        return this.updateById(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteMenu(Long id) {
        Menu menu = this.getById(id);
        if (menu != null) {
            menu.setDeleted(1);
            menu.setUpdatedAt(System.currentTimeMillis() / 1000);
            this.updateById(menu);
            
            roleMenuMapper.deleteByMenuId(id);
        }
        return true;
    }
}
