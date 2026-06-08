
package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.RoleMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoleMenuMapper extends BaseMapper<RoleMenu> {

    List<RoleMenu> selectByRoleId(@Param("roleId") Long roleId);

    void deleteByRoleId(@Param("roleId") Long roleId);

    void deleteByMenuId(@Param("menuId") Long menuId);
}
