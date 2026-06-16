
package com.newapi.yzjs.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "SendVerifyCodeDto", description = "发送邮箱验证码请求体")
public class SendVerifyCodeDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "场景：register 注册 / reset_password 找回密码")
    private String scene;

    @Schema(description = "图形验证码 key")
    private String captchaKey;

    @Schema(description = "图形验证码内容")
    private String captchaCode;
}
