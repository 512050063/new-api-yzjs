
package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.entity.dto.ResetPasswordDto;
import com.newapi.yzjs.entity.dto.SendVerifyCodeDto;
import com.newapi.yzjs.entity.dto.UserDto;
import com.newapi.yzjs.entity.qo.UserQo;
import com.newapi.yzjs.entity.vo.UserVo;
import com.newapi.yzjs.entity.vo.CreationModelVo;
import com.newapi.yzjs.entity.vo.TieredPricingVo;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.ITieredPricingService;
import com.newapi.yzjs.service.*;
import com.newapi.yzjs.service.impl.CaptchaService;
import com.newapi.yzjs.service.impl.EmailService;
import com.newapi.yzjs.service.impl.EmailVerificationService;
import com.newapi.util.IPUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
@Tag(name = "用户管理", description = "用户管理接口")
public class UserController {

    private static final Set<String> CREATION_MODEL_TAGS = Set.of(
            "文本", "语音", "图片", "视频", "多模态模型"
    );

    private final IUserService userService;

    private final ILogService logService;

    private final IOptionService optionService;
    private final IChannelService channelService;
    private final ITieredPricingService tieredPricingService;
    private final CaptchaService captchaService;
    private final EmailVerificationService emailVerificationService;
    private final EmailService emailService;


    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<UserVo> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        UserVo userVo = userService.login(username, password);
        return Result.ok(userVo);
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Boolean> register(@RequestBody UserDto userDto) {
        boolean success = userService.register(userDto);
        return Result.ok(success);
    }

    @Operation(summary = "管理员创建用户")
    @PostMapping("/admin/create")
    public Result<Boolean> adminCreateUser(@RequestBody UserDto userDto) {
        boolean success = userService.adminCreateUser(userDto);
        return Result.ok(success);
    }

    @Operation(summary = "获取图形验证码")
    @GetMapping("/captcha")
    public Result<Map<String, String>> getCaptcha() {
        return Result.ok(captchaService.generate());
    }

    @Operation(summary = "发送邮箱验证码")
    @PostMapping("/email/verify-code/send")
    public Result<Boolean> sendVerifyCode(@RequestBody SendVerifyCodeDto dto, HttpServletRequest request) {
        if (dto == null || StrUtil.isBlank(dto.getEmail())) {
            throw new BusinessException("邮箱不能为空");
        }
        if (!isValidEmail(dto.getEmail())) {
            throw new BusinessException("邮箱格式不正确");
        }
        String scene = (StrUtil.isBlank(dto.getScene()) ? "register" : dto.getScene());
        if (!"register".equals(scene) && !"reset_password".equals(scene)) {
            throw new BusinessException("非法的场景参数");
        }
        if (StrUtil.isBlank(dto.getCaptchaKey()) || StrUtil.isBlank(dto.getCaptchaCode())) {
            throw new BusinessException("请先完成图形验证码校验");
        }
        if (!captchaService.verify(dto.getCaptchaKey(), dto.getCaptchaCode())) {
            throw new BusinessException("图形验证码错误或已过期");
        }
        String ip = IPUtil.getIp(request);
        String code = emailVerificationService.generateAndStore(dto.getEmail(), scene, ip);
        try {
            emailService.sendVerifyCode(dto.getEmail(), code, scene);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Send email failed: {}", e.getMessage());
            throw new BusinessException("邮件发送失败，请稍后重试");
        }
        return Result.ok(true);
    }

    @Operation(summary = "发送当前用户邮箱绑定验证码")
    @PostMapping("/email/bind/send-code")
    public Result<Boolean> sendBindEmailCode(@RequestBody Map<String, String> params, HttpServletRequest request) {
        String email = params == null ? null : params.get("email");
        if (StrUtil.isBlank(email)) {
            throw new BusinessException("邮箱不能为空");
        }
        if (!isValidEmail(email)) {
            throw new BusinessException("邮箱格式不正确");
        }
        String ip = IPUtil.getIp(request);
        String code = emailVerificationService.generateAndStore(email, "bind_email", ip);
        try {
            emailService.sendVerifyCode(email, code, "bind_email");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Send bind email failed: {}", e.getMessage());
            throw new BusinessException("邮件发送失败，请稍后重试");
        }
        return Result.ok(true);
    }

    @Operation(summary = "绑定当前用户邮箱")
    @PostMapping("/email/bind/confirm")
    public Result<Boolean> bindCurrentUserEmail(@RequestBody Map<String, String> params) {
        String email = params == null ? null : params.get("email");
        String code = params == null ? null : params.get("code");
        boolean success = userService.bindCurrentUserEmail(email, code);
        return Result.ok(success);
    }

    @Operation(summary = "解绑当前用户邮箱")
    @PostMapping("/email/unbind")
    public Result<Boolean> unbindCurrentUserEmail() {
        boolean success = userService.unbindCurrentUserEmail();
        return Result.ok(success);
    }

    @Operation(summary = "通过邮箱验证码重置密码")
    @PostMapping("/password/reset")
    public Result<Boolean> resetPasswordByCode(@RequestBody ResetPasswordDto dto) {
        if (dto == null) {
            throw new BusinessException("请求参数不能为空");
        }
        if (StrUtil.isBlank(dto.getEmail())) {
            throw new BusinessException("邮箱不能为空");
        }
        if (StrUtil.isBlank(dto.getNewPassword()) || StrUtil.isBlank(dto.getConfirmPassword())) {
            throw new BusinessException("新密码不能为空");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        if (StrUtil.isNotBlank(dto.getCaptchaKey()) && StrUtil.isNotBlank(dto.getCaptchaCode())) {
            if (!captchaService.verify(dto.getCaptchaKey(), dto.getCaptchaCode())) {
                throw new BusinessException("图形验证码错误或已过期");
            }
        }
        boolean success = userService.resetPasswordByCode(
                dto.getEmail(),
                dto.getVerificationCode(),
                dto.getNewPassword()
        );
        if (!success) {
            throw new BusinessException("邮箱验证码错误或已过期");
        }
        return Result.ok(true);
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/current")
    public Result<UserVo> getCurrentUser() {
        UserVo userVo = userService.getCurrentUser();
        return Result.ok(userVo);
    }

    @Operation(summary = "获取当前用户设置")
    @GetMapping("/settings")
    public Result<Map<String, Object>> getCurrentUserSettings() {
        UserVo userVo = userService.getCurrentUser();
        Map<String, Object> settings = new LinkedHashMap<>();
        if (StringUtils.hasText(userVo.getSetting())) {
            try {
                settings.putAll(JSON.parseObject(userVo.getSetting(), new TypeReference<Map<String, Object>>() {}));
            } catch (Exception e) {
                log.warn("Invalid user setting JSON for user {}", userVo.getId());
            }
        }
        return Result.ok(settings);
    }

    @Operation(summary = "更新当前用户设置")
    @PutMapping("/settings")
    public Result<Map<String, Object>> updateCurrentUserSettings(@RequestBody Map<String, Object> settings) {
        Map<String, Object> saved = userService.updateCurrentUserSettings(settings);
        return Result.ok(saved);
    }

    @Operation(summary = "用户退出登录")
    @GetMapping("/logout")
    public Result<Boolean> logout() {
        return Result.ok(true);
    }

    @Operation(summary = "获取AI创作工具可用模型")
    @GetMapping("/creation-models")
    public Result<List<CreationModelVo>> getCreationModels() {
        Map<String, Boolean> muxVideoByModel = new LinkedHashMap<>();

        for (Channel channel : channelService.getEnabledChannels()) {
            if (!StringUtils.hasText(channel.getModels())) continue;
            boolean muxVideoChannel = isMuxVideoChannel(channel);
            for (String rawModel : channel.getModels().split(",")) {
                String model = rawModel.trim();
                if (!StringUtils.hasText(model)) continue;
                muxVideoByModel.merge(model, muxVideoChannel, Boolean::logicalOr);
            }
        }

        List<CreationModelVo> result = new ArrayList<>();
        for (Map.Entry<String, Boolean> entry : muxVideoByModel.entrySet()) {
            String model = entry.getKey();
            try {
                TieredPricingVo pricing = tieredPricingService.getPricingByModelName(model);
                if (pricing == null || !StringUtils.hasText(pricing.getModelCategory())) {
                    log.debug("Creation model skipped: missing pricing or category, model={}", model);
                    continue;
                }
                String tagName = resolveCreationTagName(pricing);
                if (tagName == null || !CREATION_MODEL_TAGS.contains(tagName)) {
                    log.warn("Creation model skipped: unsupported pricing tag, model={}, tag={}", model, tagName);
                    continue;
                }
                result.add(CreationModelVo.builder()
                        .model(model)
                        .tagName(tagName)
                        .hasPricing(true)
                        .supportedEndpointTypes(creationEndpointsForTag(tagName, entry.getValue()))
                        .build());
            } catch (RuntimeException exception) {
                log.warn("Creation model skipped because pricing lookup is ambiguous or invalid, model={}", model, exception);
            }
        }
        return Result.ok(result);
    }

    @Operation(summary = "根据ID获取用户信息")
    @GetMapping("/{id}")
    public Result<UserVo> getUserById(@PathVariable Long id) {
        UserVo userVo = userService.getUserById(id);
        return Result.ok(userVo);
    }

    @Operation(summary = "更新用户信息")
    @PutMapping("/update")
    public Result<Boolean> updateUser(@RequestBody UserDto userDto) {
        boolean success = userService.updateUser(userDto);
        return Result.ok(success);
    }

    @Operation(summary = "修改密码")
    @PutMapping("/change-password")
    public Result<Boolean> changePassword(@RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        boolean success = userService.changePassword(oldPassword, newPassword);
        return Result.ok(success);
    }

    @Operation(summary = "Delete current user account")
    @DeleteMapping("/current")
    public Result<Boolean> deleteCurrentUserAccount(@RequestBody Map<String, String> params) {
        String currentPassword = params.get("currentPassword");
        boolean success = userService.deleteCurrentUserAccount(currentPassword);
        return Result.ok(success);
    }

    @Operation(summary = "分页查询用户列表")
    @PostMapping("/list")
    public Result<Page<User>> getUserList(@RequestBody PageEntity<UserQo> page) {
        UserQo userQo = page.getEntity();
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotNull(userQo.getId()), User::getId, userQo.getId());
        wrapper.like(StrUtil.isNotBlank(userQo.getUsername()), User::getUsername, userQo.getUsername());
        wrapper.like(StrUtil.isNotBlank(userQo.getDisplayName()), User::getDisplayName, userQo.getDisplayName());
        wrapper.eq(ObjectUtil.isNotNull(userQo.getRole()), User::getRole, userQo.getRole());
        wrapper.eq(ObjectUtil.isNotNull(userQo.getStatus()), User::getStatus, userQo.getStatus());
        wrapper.like(StrUtil.isNotBlank(userQo.getEmail()), User::getEmail, userQo.getEmail());
        wrapper.eq(StrUtil.isNotBlank(userQo.getGroup()), User::getGroup, userQo.getGroup());
        wrapper.eq(StrUtil.isNotBlank(userQo.getAffCode()), User::getAffCode, userQo.getAffCode());
        wrapper.eq(ObjectUtil.isNotNull(userQo.getInviterId()), User::getInviterId, userQo.getInviterId());
        wrapper.orderByDesc(User::getId);
        Page<User> resultPage = userService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);

        return Result.ok(resultPage);
    }

    @Operation(summary = "启用/禁用用户")
    @PutMapping("/{id}/status")
    public Result<Boolean> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer status = params.get("status");
        boolean success = userService.updateUserStatus(id, status);
        return Result.ok(success);
    }

    @Operation(summary = "调整用户配额")
    @PutMapping("/{id}/quota/adjust")
    public Result<Boolean> adjustQuota(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer quota = params.get("quota");
        boolean success = userService.adjustQuota(id, quota);
        return Result.ok(success);
    }

    @Operation(summary = "覆盖用户配额")
    @PutMapping("/{id}/quota/override")
    public Result<Boolean> overrideQuota(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer quota = params.get("quota");
        boolean success = userService.overrideQuota(id, quota);
        return Result.ok(success);
    }

    @Operation(summary = "批量调整用户配额")
    @PutMapping("/batch/quota/adjust")
    public Result<Boolean> batchAdjustQuota(@RequestBody Map<String, Object> params) {
        List<Long> ids = parseLongIds(params.get("ids"));
        Integer quota = parseInteger(params.get("quota"), "quota");
        boolean success = userService.batchAdjustQuota(ids, quota);
        return Result.ok(success);
    }

    @Operation(summary = "批量覆盖用户配额")
    @PutMapping("/batch/quota/override")
    public Result<Boolean> batchOverrideQuota(@RequestBody Map<String, Object> params) {
        List<Long> ids = parseLongIds(params.get("ids"));
        Integer quota = parseInteger(params.get("quota"), "quota");
        boolean success = userService.batchOverrideQuota(ids, quota);
        return Result.ok(success);
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteUser(@PathVariable Long id) {
        boolean success = userService.deleteUser(id);
        return Result.ok(success);
    }

    @Operation(summary = "生成访问令牌")
    @PostMapping("/{id}/access-token")
    public Result<String> generateAccessToken(@PathVariable Long id) {
        String token = userService.generateAccessToken(id);
        return Result.ok(token);
    }

    @Operation(summary = "转账邀请配额到主配额")
    @PostMapping("/{id}/transfer-aff-quota")
    public Result<Boolean> transferAffQuotaToQuota(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer quota = params.get("quota");
        boolean success = userService.transferAffQuotaToQuota(id, quota);
        return Result.ok(success);
    }

    @Operation(summary = "获取邀请码")
    @GetMapping("/{id}/aff-code")
    public Result<String> getAffCode(@PathVariable Long id) {
        String affCode = userService.getAffCode(id);
        return Result.ok(affCode);
    }

    @Operation(summary = "获取当前用户可用的模型列表")
    @GetMapping("/models")
    public Result<List<String>> getUserModels() {
        Long userId = SecurityUtils.getCurrentUserId();
        Set<String> models = new LinkedHashSet<>();
        // If no models from abilities, get models from enabled channels
        if (models.isEmpty()) {
            List<Channel> enabledChannels = channelService.getEnabledChannels();
            for (Channel channel : enabledChannels) {
                if (StringUtils.hasText(channel.getModels())) {
                    String[] channelModels = channel.getModels().split(",");
                    for (String model : channelModels) {
                        if (StringUtils.hasText(model.trim())) {
                            models.add(model.trim());
                        }
                    }
                }
            }
        }
        return Result.ok(new ArrayList<>(models));
    }


    static boolean channelAllowsUserGroup(Channel channel, String userGroup) {
        if (channel == null || !StringUtils.hasText(userGroup) || "auto".equals(userGroup)
                || !StringUtils.hasText(channel.getGroup())) {
            return true;
        }
        return Arrays.stream(channel.getGroup().split(","))
                .map(String::trim)
                .anyMatch(userGroup::equals);
    }

    static List<String> creationEndpointsForTag(String tagName, boolean muxVideoChannel) {
        return switch (tagName) {
            case "图片" -> List.of("images/generations");
            case "文本", "多模态模型" -> List.of("chat/completions");
            case "视频" -> muxVideoChannel ? List.of("contents/generations/tasks") : List.of();
            default -> List.of();
        };
    }

    static boolean isMuxVideoChannel(Channel channel) {
        if (channel == null || !StringUtils.hasText(channel.getBaseUrl())) {
            return false;
        }
        try {
            String host = URI.create(channel.getBaseUrl().trim()).getHost();
            if (host == null) return false;
            String normalizedHost = host.toLowerCase(Locale.ROOT);
            return normalizedHost.equals("muxtech.cc") || normalizedHost.endsWith(".muxtech.cc");
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    static String resolveCreationTagName(TieredPricingVo pricing) {
        if (pricing == null) return null;
        String inputModalities = pricing.getInputModalities() == null ? "" : pricing.getInputModalities().toLowerCase(Locale.ROOT);
        boolean hasText = inputModalities.contains("text");
        boolean hasImage = inputModalities.contains("image");
        boolean hasVideo = inputModalities.contains("video");
        if (hasText && (hasImage || hasVideo)) {
            return "多模态模型";
        }
        ModelCategoryEnum category = ModelCategoryEnum.of(pricing.getModelCategory());
        if (category == null) return null;
        return switch (category) {
            case TEXT -> "文本";
            case VOICE -> "语音";
            case VISION_IMAGE -> "图片";
            case VISION_VIDEO -> "视频";
            case EMBEDDING -> null;
        };
    }

    @Operation(summary = "获取当前用户可用的分组（别名）")
    @GetMapping("/group")
    public Result<List<String>> getUserGroupsAlias() {
        List<String> groups = new ArrayList<>();
        return Result.ok(groups);
    }

    @Operation(summary = "获取当前用户可用的模型组")
    @GetMapping("/self/groups")
    public Result<Map<String, Map<String, Object>>> getUserGroups() {
        String userGroup = getUserGroup();
        Map<String, Map<String, Object>> usableGroups = new HashMap<>();

        Map<String, String> userUsableGroups = getUserUsableGroups(userGroup);
        Map<String, Double> groupRatio = getGroupRatio(userGroup);
        List<String> autoGroups = getAutoGroups(userGroup);

        for (String groupName : groupRatio.keySet()) {
            if (userUsableGroups.containsKey(groupName)) {
                Map<String, Object> groupInfo = new HashMap<>();
                groupInfo.put("ratio", groupRatio.get(groupName));
                groupInfo.put("desc", userUsableGroups.get(groupName));
                usableGroups.put(groupName, groupInfo);
            }
        }

        for (String autoGroup : autoGroups) {
            if (userUsableGroups.containsKey(autoGroup) && !usableGroups.containsKey(autoGroup)) {
                Map<String, Object> groupInfo = new HashMap<>();
                groupInfo.put("ratio", "自动");
                groupInfo.put("desc", userUsableGroups.get(autoGroup));
                usableGroups.put(autoGroup, groupInfo);
            }
        }

        // 确保至少返回默认分组
        if (usableGroups.isEmpty()) {
            Map<String, Object> autoGroupInfo = new HashMap<>();
            autoGroupInfo.put("ratio", "自动");
            autoGroupInfo.put("desc", "自动分组");
            usableGroups.put("auto", autoGroupInfo);
        }

        return Result.ok(usableGroups);
    }

    private String getUserGroup() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            if (userId != null) {
                User user = userService.getById(userId);
                if (user != null && user.getGroup() != null) {
                    return user.getGroup();
                }
            }
        } catch (Exception e) {
            log.error("获取用户分组失败", e);
        }
        return null;
    }

    private Map<String, Double> getGroupRatio(String userGroup) {
        String groupRatioStr = optionService.getOptionValue("GroupRatio", "{\"default\":1.0}");
        try {
            Map<String, Double> groupRatio = JSON.parseObject(groupRatioStr, new TypeReference<Map<String, Double>>() {});
            if (groupRatio == null || groupRatio.isEmpty()) {
                groupRatio = defaultGroupRatio();
            }
            
            String groupGroupRatioStr = optionService.getOptionValue("GroupGroupRatio", "{}");
            Map<String, Map<String, Double>> groupGroupRatio = JSON.parseObject(groupGroupRatioStr, new TypeReference<Map<String, Map<String, Double>>>() {});
            if (groupGroupRatio == null) {
                groupGroupRatio = Collections.emptyMap();
            }
            
            if (StringUtils.hasText(userGroup) && groupGroupRatio.containsKey(userGroup)) {
                Map<String, Double> userGroupRatio = groupGroupRatio.get(userGroup);
                if (userGroupRatio != null) {
                    for (Map.Entry<String, Double> entry : userGroupRatio.entrySet()) {
                        groupRatio.put(entry.getKey(), entry.getValue());
                    }
                }
            }
            
            return groupRatio;
        } catch (Exception e) {
            log.error("解析分组比例失败", e);
            return defaultGroupRatio();
        }
    }

    private Map<String, String> getUserUsableGroups(String userGroup) {
        String usableGroupsStr = optionService.getOptionValue("UserUsableGroups", "{\"default\":\"默认分组\"}");
        try {
            Map<String, String> usableGroups = JSON.parseObject(usableGroupsStr, new TypeReference<Map<String, String>>() {});
            if (usableGroups == null || usableGroups.isEmpty()) {
                usableGroups = defaultUserUsableGroups();
            }
            
            if (StringUtils.hasText(userGroup)) {
                usableGroups.put(userGroup, userGroup);
            }
            
            return usableGroups;
        } catch (Exception e) {
            log.error("解析可用分组失败", e);
            Map<String, String> defaultGroups = new HashMap<>();
            defaultGroups.put("default", "默认分组");
            return defaultGroups;
        }
    }

    private List<String> getAutoGroups(String userGroup) {
        String autoGroupsStr = optionService.getOptionValue("AutoGroups", "[\"default\"]");
        try {
            List<String> autoGroups = JSON.parseObject(autoGroupsStr, new TypeReference<List<String>>() {});
            if (autoGroups == null || autoGroups.isEmpty()) {
                return defaultAutoGroups();
            }
            return autoGroups;
        } catch (Exception e) {
            log.error("解析自动分组失败", e);
            return defaultAutoGroups();
        }
    }

    private Map<String, Double> defaultGroupRatio() {
        Map<String, Double> defaultRatio = new LinkedHashMap<>();
        defaultRatio.put("default", 1.0);
        return defaultRatio;
    }

    private Map<String, String> defaultUserUsableGroups() {
        Map<String, String> defaultGroups = new LinkedHashMap<>();
        defaultGroups.put("default", "\u9ed8\u8ba4\u5206\u7ec4");
        return defaultGroups;
    }

    private List<String> defaultAutoGroups() {
        return List.of("default");
    }

    private boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private List<Long> parseLongIds(Object rawIds) {
        if (!(rawIds instanceof List<?> rawList) || rawList.isEmpty()) {
            throw new BusinessException("用户ID不能为空");
        }
        return rawList.stream()
                .map(this::parseLongId)
                .collect(Collectors.toList());
    }

    private Long parseLongId(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String stringValue && StrUtil.isNotBlank(stringValue)) {
            try {
                return Long.parseLong(stringValue);
            } catch (NumberFormatException e) {
                throw new BusinessException("用户ID格式不正确");
            }
        }
        throw new BusinessException("用户ID格式不正确");
    }

    private Integer parseInteger(Object value, String fieldName) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String stringValue && StrUtil.isNotBlank(stringValue)) {
            try {
                return Integer.parseInt(stringValue);
            } catch (NumberFormatException e) {
                throw new BusinessException(fieldName + "格式不正确");
            }
        }
        throw new BusinessException(fieldName + "不能为空");
    }
}
