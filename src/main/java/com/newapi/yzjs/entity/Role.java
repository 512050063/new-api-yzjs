package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;



/**
 * 角色
 *
 * @author 阿沐 babamu@126.com
 */
@Data
@EqualsAndHashCode(callSuper=true)
@TableName("role")
@Schema(description = "角色实体")
public class Role extends BaseEntity {
	/**
	 * 角色名称
	 */
	@TableField("name")
	@Schema(description = "角色名称")
	private String name;
	/**
	 * 备注
	 */
	@TableField("remark")
	@Schema(description = "备注")
	private String remark;
	/**
	 * 数据范围
	 */
	@TableField("data_scope")
	@Schema(description = "数据范围")
	private Integer dataScope;
	/**
	 * 机构ID
	 */
	@TableField(fill = FieldFill.INSERT, value = "org_id")
	@Schema(description = "机构ID")
	private Long orgId;

	/**
	 * 租户id
	 */
	@TableField("project_id")
	@Schema(description = "租户ID")
	private Long projectId;
}
