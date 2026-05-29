package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("logs")
public class Log implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @TableField("user_id")
    private Integer userId;

    @TableField("created_at")
    private Long createdAt;

    @TableField("type")
    private Integer type;

    @TableField("content")
    private String content;

    @TableField("username")
    private String username;

    @TableField("token_name")
    private String tokenName;

    @TableField("model_name")
    private String modelName;

    @TableField("quota")
    private Integer quota;

    @TableField("prompt_tokens")
    private Integer promptTokens;

    @TableField("completion_tokens")
    private Integer completionTokens;

    @TableField("use_time")
    private Integer useTime;

    @TableField("is_stream")
    private Boolean isStream;

    @TableField("channel_id")
    private Long channelId;

    @TableField("channel_name")
    private String channelName;

    @TableField("token_id")
    private Long tokenId;

    @TableField("`group`")
    private String group;

    @TableField("ip")
    private String ip;

    @TableField("request_id")
    private String requestId;

    @TableField("upstream_request_id")
    private String upstreamRequestId;

    @TableField("other")
    private String other;
}
