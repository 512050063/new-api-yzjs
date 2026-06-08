package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 用户角色关系
 *
 * @author 阿沐 babamu@126.com
 */
@Data
@EqualsAndHashCode(callSuper=true)
@TableName("user_role")
@Schema(description = "用户角色关系实体")
public class UserRole extends BaseEntity {
	private static final long serialVersionUID = 1L;

	/**
	 * 角色ID
	 */
	@TableField("role_id")
	@Schema(description = "角色ID")
	private Long roleId;
	/**
	 * 用户ID
	 */
	@TableField("user_id")
	@Schema(description = "用户ID")
	private Long userId;

}
