
package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MenuMapper extends BaseMapper<Menu> {

    List<Menu> selectMenusByRoleId(@Param("roleId") Long roleId);

    List<Menu> selectMenusByUserId(@Param("userId") Long userId);

    List<Menu> selectAllMenus();

    List<Menu> selectMenuTree();
}
