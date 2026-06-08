package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 角色菜单关系
 *
 * @author 阿沐 babamu@126.com
 */
@Data
@EqualsAndHashCode(callSuper=true)
@TableName("role_menu")
@Schema(description = "角色菜单关系实体")
public class RoleMenu extends BaseEntity {
	/**
	 * 角色ID
	 */
	@TableField("role_id")
	@Schema(description = "角色ID")
	private Long roleId;
	/**
	 * 菜单ID
	 */
	@TableField("menu_id")
	@Schema(description = "菜单ID")
	private Long menuId;

}
