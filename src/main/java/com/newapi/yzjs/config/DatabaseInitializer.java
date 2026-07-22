
package com.newapi.yzjs.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.entity.Setup;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.mapper.SetupMapper;
import com.newapi.yzjs.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;

@Slf4j
@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SetupMapper setupMapper;

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting database initialization...");

        if (isInitialized()) {
            log.info("Database already initialized, skipping...");
            return;
        }

        createRootUserIfNeeded();

        markAsInitialized();

        log.info("Database initialization completed");
    }

    private boolean isInitialized() {
        Long count = setupMapper.selectCount(null);
        return count > 0;
    }

    private void createRootUserIfNeeded() {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, Constants.ROOT_USERNAME);
        User existingUser = userMapper.selectOne(queryWrapper);

        if (existingUser != null) {
            log.info("Root user already exists, skipping...");
            return;
        }

        User rootUser = new User();
        rootUser.setUsername(Constants.ROOT_USERNAME);
        rootUser.setPassword(Constants.ROOT_DEFAULT_PASSWORD);
        rootUser.setDisplayName("Root User");
        rootUser.setRole(Constants.ROLE_ROOT_USER);
        rootUser.setStatus(Constants.USER_STATUS_ENABLED);
        rootUser.setQuota(Constants.ROOT_DEFAULT_QUOTA);
        rootUser.setGroup("default");

        userMapper.insert(rootUser);
        log.info("Root user created successfully, username={}", Constants.ROOT_USERNAME);
    }

    private void markAsInitialized() {
        Setup setup = new Setup();
        setup.setVersion("1.0.0");
        setup.setInitializedAt(new Date());
        setupMapper.insert(setup);
    }
}
