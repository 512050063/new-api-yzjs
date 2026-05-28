package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("setup")
public class Setup implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @TableField("version")
    private String version;

    @TableField("initialized_at")
    private Long initializedAt;
}
