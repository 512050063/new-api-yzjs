package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.entity.Setup;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.entity.dto.SetupDto;
import com.newapi.yzjs.entity.qo.SetupQo;
import com.newapi.yzjs.entity.vo.SetupVo;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.SetupMapper;
import com.newapi.yzjs.mapper.UserMapper;
import com.newapi.yzjs.service.ISetupService;
import com.newapi.util.CryptoUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class SetupServiceImpl extends ServiceImpl<SetupMapper, Setup> implements ISetupService {

    private final UserMapper userMapper;
    
    // 内存标志，用于快速检查是否已设置
    private static volatile boolean setupComplete = false;

    public SetupServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
        // 初始化时检查数据库
        initSetupStatus();
    }

    private void initSetupStatus() {
        try {
            LambdaQueryWrapper<Setup> wrapper = new LambdaQueryWrapper<>();
            wrapper.last("LIMIT 1");
            Setup setup = this.getOne(wrapper);
            setupComplete = setup != null;
        } catch (Exception e) {
            log.warn("初始化设置状态失败: {}", e.getMessage());
            setupComplete = false;
        }
    }

    @Override
    public Map<String, Object> getSetupStatus() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", setupComplete);
        
        if (setupComplete) {
            return result;
        }
        
        // 检查是否已存在 root 用户
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getRole, Constants.ROLE_ROOT_USER)
                   .last("LIMIT 1");
        User rootUser = userMapper.selectOne(userWrapper);
        result.put("root_init", rootUser != null);
        
        // 数据库类型（这里简化处理）
        result.put("database_type", "mysql");
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeSetup(SetupDto setupDto) {
        if (setupComplete) {
            throw new BusinessException("系统已完成初始化");
        }
        
        // 检查是否已存在 root 用户
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getRole, Constants.ROLE_ROOT_USER)
                   .last("LIMIT 1");
        User existingRoot = userMapper.selectOne(userWrapper);
        
        // 如果不存在 root 用户，则创建
        if (existingRoot == null) {
            if (!StringUtils.hasText(setupDto.getUsername())) {
                throw new BusinessException("管理员用户名不能为空");
            }
            if (!StringUtils.hasText(setupDto.getPassword())) {
                throw new BusinessException("管理员密码不能为空");
            }
            if (setupDto.getUsername().length() > 12) {
                throw new BusinessException("用户名长度不能超过12个字符");
            }
            if (setupDto.getPassword().length() < 8) {
                throw new BusinessException("密码长度至少为8个字符");
            }
            if (!setupDto.getPassword().equals(setupDto.getConfirmPassword())) {
                throw new BusinessException("两次输入的密码不一致");
            }
            
            // 创建 root 用户
            User rootUser = new User();
            rootUser.setUsername(setupDto.getUsername());
            rootUser.setPassword(CryptoUtil.passwordHash(setupDto.getPassword()));
            rootUser.setDisplayName("Root User");
            rootUser.setRole(Constants.ROLE_ROOT_USER);
            rootUser.setStatus(Constants.USER_STATUS_ENABLED);
            rootUser.setQuota(BigDecimal.valueOf(100000000)); // 给 root 用户大量配额
            rootUser.setUsedQuota(BigDecimal.ZERO);
            rootUser.setRequestCount(0);
            rootUser.setGroup("default");
            rootUser.setAffCode(CryptoUtil.generateRandomString(4));
            rootUser.setTwoFaEnabled(false);
            
            userMapper.insert(rootUser);
        }
        
        // 保存系统设置选项
        if (setupDto.getOptions() != null) {
            for (Map.Entry<String, String> entry : setupDto.getOptions().entrySet()) {
                // 这里可以保存到 option 表
            }
        }
        
        // 创建设置记录
        Setup setup = new Setup();
        setup.setVersion("1.0.0");
        setup.setInitializedAt(new Date());
        this.save(setup);
        
        // 更新内存标志
        setupComplete = true;
        
        log.info("系统初始化完成");
        return true;
    }

    @Override
    public boolean isSetupComplete() {
        return setupComplete;
    }
}
