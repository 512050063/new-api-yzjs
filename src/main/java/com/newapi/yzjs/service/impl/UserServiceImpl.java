
package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.config.Config;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.entity.UserRole;
import com.newapi.yzjs.entity.dto.UserDto;
import com.newapi.yzjs.entity.qo.UserQo;
import com.newapi.yzjs.entity.vo.UserVo;
import com.newapi.yzjs.mapper.UserMapper;

import com.newapi.yzjs.security.JwtTokenProvider;
import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.security.UserPrincipal;
import com.newapi.yzjs.service.IUserRoleService;
import com.newapi.yzjs.service.IUserService;
import com.newapi.util.CryptoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    private final JwtTokenProvider jwtTokenProvider;
    private final Config config;
    private final CaptchaService captchaService;
    private final EmailVerificationService emailVerificationService;
    private final IUserRoleService  userRoleService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean register(UserDto userDto) {
        if (Boolean.TRUE.equals(config.getEmailVerificationEnabled())) {
            if (StringUtils.hasText(userDto.getCaptchaKey()) && StringUtils.hasText(userDto.getCaptchaCode())) {
                if (!captchaService.verify(userDto.getCaptchaKey(), userDto.getCaptchaCode())) {
                    throw new BusinessException("图形验证码错误或已过期");
                }
            } else {
                throw new BusinessException("请先完成图形验证码校验");
            }
            if (!StringUtils.hasText(userDto.getVerificationCode())) {
                throw new BusinessException("请输入邮箱验证码");
            }
            if (!StringUtils.hasText(userDto.getEmail())) {
                throw new BusinessException("邮箱不能为空");
            }
            boolean codeOk = emailVerificationService.verify(
                    userDto.getEmail(), "register", userDto.getVerificationCode()
            );
            if (!codeOk) {
                throw new BusinessException("邮箱验证码错误或已过期");
            }
        }

        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, userDto.getUsername());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 检查邮箱是否已存在（如果提供了邮箱）
        if (StringUtils.hasText(userDto.getEmail())) {
            wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getEmail, userDto.getEmail());
            if (this.count(wrapper) > 0) {
                throw new BusinessException("邮箱已被使用");
            }
        }

        // 创建新用户
        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setPassword(CryptoUtil.passwordHash(userDto.getPassword()));
        user.setDisplayName(StringUtils.hasText(userDto.getDisplayName()) ? userDto.getDisplayName() : userDto.getUsername());
        user.setRole(Constants.ROLE_COMMON_USER);
        user.setStatus(Constants.USER_STATUS_ENABLED);
        user.setEmail(userDto.getEmail());
        user.setGroup(StringUtils.hasText(userDto.getGroup()) ? userDto.getGroup() : "default");
        user.setQuota(BigDecimal.ZERO); // 新用户默认配额为0，可通过邀请码或管理员设置
        user.setUsedQuota(BigDecimal.ZERO);
        user.setRequestCount(0);
        user.setAffCount(0);
        user.setAffQuota(0);
        user.setAffHistoryQuota(0);
        user.setInviterId(userDto.getInviterId());
        user.setAffCode(CryptoUtil.generateRandomString(4));
        user.setTwoFaEnabled(false);

        // 处理邀请人
        if (userDto.getInviterId() != null) {
            User inviter = this.getById(userDto.getInviterId());
            if (inviter != null) {
                inviter.setAffCount(inviter.getAffCount() + 1);
                // 这里可以添加邀请奖励逻辑
                this.updateById(inviter);
            }
        }
         this.save(user);

        // 补充角色信息
        UserRole userRole = new UserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(2L);
        userRoleService.save(userRole);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resetPasswordByCode(String email, String code, String newPassword) {
        if (!StringUtils.hasText(email)) {
            throw new BusinessException("邮箱不能为空");
        }
        if (!StringUtils.hasText(code)) {
            throw new BusinessException("验证码不能为空");
        }
        if (!StringUtils.hasText(newPassword) || newPassword.length() < 8 || newPassword.length() > 20) {
            throw new BusinessException("新密码长度需在 8-20 位之间");
        }

        boolean codeOk;
        try {
            codeOk = emailVerificationService.verify(email, "reset_password", code);
        } catch (BusinessException be) {
            throw be;
        } catch (Exception e) {
            log.error("Verify reset-password code failed for email={}", email, e);
            throw new BusinessException("服务暂时不可用，请稍后重试");
        }
        if (!codeOk) {
            return false;
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        User user = this.getOne(wrapper);
        if (user == null) {
            throw new BusinessException("该邮箱未注册");
        }
        user.setPassword(CryptoUtil.passwordHash(newPassword));
        return this.updateById(user);
    }

    @Override
    public UserVo login(String username, String password) {
        User user = baseMapper.selectByUsernameOrEmail(username, username, false);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getStatus() != Constants.USER_STATUS_ENABLED) {
            throw new BusinessException("用户已被禁用");
        }

        if (!CryptoUtil.validatePassword(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 更新最后登录时间
        updateLastLoginAt(user.getId());

        UserVo userVo = convertToVo(user);
        UserPrincipal userPrincipal = UserPrincipal.create(user);
        String token = jwtTokenProvider.generateToken(userPrincipal);
        userVo.setToken(token);
        return userVo;
    }

    @Override
    public UserVo getUserById(Long id) {
        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return convertToVo(user);
    }

    @Override
    public UserVo getCurrentUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        return getUserById(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUser(UserDto userDto) {
        User user = this.getById(userDto.getId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查当前用户是否有权限修改
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Integer currentUserRole = SecurityUtils.getCurrentUserRole();
        if (!currentUserId.equals(userDto.getId()) && 
            currentUserRole != Constants.ROLE_ADMIN_USER && 
            currentUserRole != Constants.ROLE_ROOT_USER) {
            throw new BusinessException("无权限修改");
        }

        // 管理员可以修改更多字段
        if (currentUserRole == Constants.ROLE_ADMIN_USER || currentUserRole == Constants.ROLE_ROOT_USER) {
            if (userDto.getRole() != null) {
                // 不能提升到和自己同级或更高级别的角色
                if (userDto.getRole() >= currentUserRole && !SecurityUtils.isRoot()) {
                    throw new BusinessException("无权限设置该角色");
                }
                user.setRole(userDto.getRole());
            }
            if (userDto.getStatus() != null) {
                user.setStatus(userDto.getStatus());
            }
            if (userDto.getQuota() != null) {
                user.setQuota(userDto.getQuota());
            }
            if (StringUtils.hasText(userDto.getGroup())) {
                user.setGroup(userDto.getGroup());
            }
            if (StringUtils.hasText(userDto.getRemark())) {
                user.setRemark(userDto.getRemark());
            }
        }

        // 普通用户可以修改的字段
        if (StringUtils.hasText(userDto.getDisplayName())) {
            user.setDisplayName(userDto.getDisplayName());
        }
        if (StringUtils.hasText(userDto.getEmail())) {
            // 检查邮箱是否被其他用户使用
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getEmail, userDto.getEmail());
            wrapper.ne(User::getId, userDto.getId());
            if (this.count(wrapper) > 0) {
                throw new BusinessException("邮箱已被使用");
            }
            user.setEmail(userDto.getEmail());
        }

        return this.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean changePassword(String oldPassword, String newPassword) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("未登录");
        }

        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!CryptoUtil.validatePassword(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }

        user.setPassword(CryptoUtil.passwordHash(newPassword));
        return this.updateById(user);
    }

    @Override
    public List<UserVo> getUserList(UserQo userQo, int pageNum, int pageSize) {
        // 检查权限
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException("无权限");
        }

        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        // 构建查询条件
        if (userQo.getId() != null) {
            wrapper.eq(User::getId, userQo.getId());
        }
        if (StringUtils.hasText(userQo.getUsername())) {
            wrapper.like(User::getUsername, userQo.getUsername());
        }
        if (StringUtils.hasText(userQo.getDisplayName())) {
            wrapper.like(User::getDisplayName, userQo.getDisplayName());
        }
        if (userQo.getRole() != null) {
            wrapper.eq(User::getRole, userQo.getRole());
        }
        if (userQo.getStatus() != null) {
            wrapper.eq(User::getStatus, userQo.getStatus());
        }
        if (StringUtils.hasText(userQo.getEmail())) {
            wrapper.like(User::getEmail, userQo.getEmail());
        }
        if (StringUtils.hasText(userQo.getGroup())) {
            wrapper.eq(User::getGroup, userQo.getGroup());
        }
        if (StringUtils.hasText(userQo.getAffCode())) {
            wrapper.eq(User::getAffCode, userQo.getAffCode());
        }
        if (userQo.getInviterId() != null) {
            wrapper.eq(User::getInviterId, userQo.getInviterId());
        }

        wrapper.orderByDesc(User::getId);

        Page<User> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countUsers(UserQo userQo) {
        // 检查权限
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException("无权限");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        // 构建查询条件
        if (userQo.getId() != null) {
            wrapper.eq(User::getId, userQo.getId());
        }
        if (StringUtils.hasText(userQo.getUsername())) {
            wrapper.like(User::getUsername, userQo.getUsername());
        }
        if (StringUtils.hasText(userQo.getDisplayName())) {
            wrapper.like(User::getDisplayName, userQo.getDisplayName());
        }
        if (userQo.getRole() != null) {
            wrapper.eq(User::getRole, userQo.getRole());
        }
        if (userQo.getStatus() != null) {
            wrapper.eq(User::getStatus, userQo.getStatus());
        }
        if (StringUtils.hasText(userQo.getEmail())) {
            wrapper.like(User::getEmail, userQo.getEmail());
        }
        if (StringUtils.hasText(userQo.getGroup())) {
            wrapper.eq(User::getGroup, userQo.getGroup());
        }
        if (StringUtils.hasText(userQo.getAffCode())) {
            wrapper.eq(User::getAffCode, userQo.getAffCode());
        }
        if (userQo.getInviterId() != null) {
            wrapper.eq(User::getInviterId, userQo.getInviterId());
        }

        return this.count(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUserStatus(Long id, Integer status) {
        // 检查权限
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException("无权限");
        }

        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 不能禁用root用户
        if (user.getRole() == Constants.ROLE_ROOT_USER && status == Constants.USER_STATUS_DISABLED) {
            throw new BusinessException("不能禁用root用户");
        }

        user.setStatus(status);
        return this.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean adjustQuota(Long id, Integer quota) {
        // 检查权限
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException("无权限");
        }

        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setQuota((user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO).add(BigDecimal.valueOf(quota)));
        return this.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean overrideQuota(Long id, Integer quota) {
        // 检查权限
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException("无权限");
        }

        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setQuota(BigDecimal.valueOf(quota));
        return this.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchAdjustQuota(List<Long> ids, Integer quota) {
        // 检查权限
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException("无权限");
        }

        baseMapper.batchIncreaseQuota(ids, quota);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchOverrideQuota(List<Long> ids, Integer quota) {
        // 检查权限
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException("无权限");
        }

        baseMapper.batchOverrideQuota(ids, quota);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteUser(Long id) {
        // 检查权限
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException("无权限");
        }

        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 不能删除root用户
        if (user.getRole() == Constants.ROLE_ROOT_USER) {
            throw new BusinessException("不能删除root用户");
        }

        return this.removeById(id);
    }

    @Override
    public User getUserByUsernameOrEmail(String username, String email) {
        return baseMapper.selectByUsernameOrEmail(username, email, false);
    }

    @Override
    public User getUserByAffCode(String affCode) {
        return baseMapper.selectByAffCode(affCode, false);
    }

    @Override
    public void updateLastLoginAt(Long id) {
        User user = this.getById(id);
        if (user != null) {
            user.setLastLoginAt(System.currentTimeMillis() / 1000);
            this.updateById(user);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String generateAccessToken(Long id) {
        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        String token = CryptoUtil.generateRandomString(32);
        user.setAccessToken(token);
        this.updateById(user);
        return token;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean transferAffQuotaToQuota(Long id, Integer quota) {
        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (user.getAffQuota() == null || user.getAffQuota() < quota) {
            throw new BusinessException("邀请配额不足");
        }

        user.setAffQuota(user.getAffQuota() - quota);
        user.setQuota((user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO).add(BigDecimal.valueOf(quota)));
        return this.updateById(user);
    }

    @Override
    public String getAffCode(Long id) {
        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!StringUtils.hasText(user.getAffCode())) {
            user.setAffCode(CryptoUtil.generateRandomString(4));
            this.updateById(user);
        }

        return user.getAffCode();
    }

    private UserVo convertToVo(User user) {
        UserVo vo = new UserVo();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
