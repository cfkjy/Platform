package com.jingshe.studyroom.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.jingshe.studyroom.common.context.BaseContext;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 公共字段自动填充
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        Long currentId = BaseContext.getCurrentId();
        if (currentId != null) {
            strictInsertFill(metaObject, "createUser", Long.class, currentId);
            strictInsertFill(metaObject, "updateUser", Long.class, currentId);
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        Long currentId = BaseContext.getCurrentId();
        if (currentId != null) {
            strictUpdateFill(metaObject, "updateUser", Long.class, currentId);
        }
    }
}
