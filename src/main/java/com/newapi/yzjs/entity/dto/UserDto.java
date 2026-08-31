
package com.newapi.yzjs.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "UserDto", description = "用户数据传输对象")
public class UserDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "显示名称")
    private String displayName;

    @Schema(description = "角色")
    private Integer role;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "密码")
    private String password;

    @Schema(description = "配额")
    private BigDecimal quota;

    @Schema(description = "用户组")
    private String group;

    @Schema(description = "邀请人ID")
    private Long inviterId;

    @Schema(description = "推广码")
    private String aff;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "邮箱验证码（启用邮箱验证注册时需要）")
    private String verificationCode;

    @Schema(description = "图形验证码 key")
    private String captchaKey;

    @Schema(description = "图形验证码内容")
    private String captchaCode;
}
