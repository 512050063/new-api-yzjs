package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("options")
public class Option implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("`key`")
    private String key;

    private String value;
}
