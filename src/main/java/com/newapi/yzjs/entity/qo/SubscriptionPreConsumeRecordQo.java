package com.newapi.yzjs.entity.qo;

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
@Schema(name = "SubscriptionPreConsumeRecordQo", description = "订阅预消费记录查询对象")
public class SubscriptionPreConsumeRecordQo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "请求ID")
    private String requestId;

    @Schema(description = "用户ID")
    private Integer userId;

    @Schema(description = "用户订阅ID")
    private Integer userSubscriptionId;

    @Schema(description = "状态")
    private String status;

}
