package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;


/**
 * 菜单管理
 *
 * @author 阿沐 babamu@126.com
 */
@Data
@EqualsAndHashCode(callSuper=true)
@TableName("menu")
@Schema(description = "菜单实体")
public class Menu extends BaseEntity {
	/**
	 * 上级ID，一级菜单为0
	 */
	@TableField("pid")
	@Schema(description = "上级ID，一级菜单为0")
	private Long pid;
	/**
	 * 菜单名称
	 */
	@TableField("name")
	@Schema(description = "菜单名称")
	private String name;
	/**
	 * 菜单URL
	 */
	@TableField("url")
	@Schema(description = "菜单URL")
	private String url;
	/**
	 * 授权标识(多个用逗号分隔，如：sys:menu:list,sys:menu:save)
	 */
	@TableField("authority")
	@Schema(description = "授权标识")
	private String authority;
	/**
	 * 类型   0：菜单   1：按钮   2：接口
	 */
	@TableField("type")
	@Schema(description = "类型 0：菜单 1：按钮 2：接口")
	private Integer type;
	/**
	 * 打开方式   0：内部   1：外部
	 */
	@TableField("open_style")
	@Schema(description = "打开方式 0：内部 1：外部")
	private Integer openStyle;
	/**
	 * 菜单图标
	 */
	@TableField("icon")
	@Schema(description = "菜单图标")
	private String icon;
	/**
	 * 排序
	 */
	@TableField("sort")
	@Schema(description = "排序")
	private Integer sort;

	/**
	 * 子菜单（非数据库字段）
	 */
	@TableField(exist = false)
	@Schema(description = "子菜单")
	private List<Menu> children;

}
