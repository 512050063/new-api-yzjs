package com.newapi.yzjs.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

@Component
public class MetaObjectHandlerConfig implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        long currentTime = System.currentTimeMillis() / 1000;
        this.strictInsertFill(metaObject, "createdAt", Long.class, currentTime);
        this.strictInsertFill(metaObject, "updatedAt", Long.class, currentTime);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        long currentTime = System.currentTimeMillis() / 1000;
        this.strictUpdateFill(metaObject, "updatedAt", Long.class, currentTime);
    }
}
