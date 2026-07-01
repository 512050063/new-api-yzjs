
package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.entity.dto.UserDto;
import com.newapi.yzjs.entity.qo.UserQo;
import com.newapi.yzjs.entity.vo.UserVo;

import java.util.List;
import java.util.Map;

public interface IUserService extends IService<User> {

    /**
     * 用户注册
     *
     * @param userDto 用户信息
     * @return 注册是否成功
     */
    boolean register(UserDto userDto);

    /**
     * 管理员创建用户，不走公开注册验证码流程。
     *
     * @param userDto 用户信息
     * @return 创建是否成功
     */
    boolean adminCreateUser(UserDto userDto);

    /**
     * 通过邮箱验证码重置密码
     *
     * @param email 注册邮箱
     * @param code 邮箱验证码
     * @param newPassword 新密码
     * @return 是否成功
     */
    boolean resetPasswordByCode(String email, String code, String newPassword);

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 用户信息
     */
    UserVo login(String username, String password);

    /**
     * 根据ID获取用户信息
     *
     * @param id 用户ID
     * @return 用户信息
     */
    UserVo getUserById(Long id);

    /**
     * 获取当前用户信息
     *
     * @return 用户信息
     */
    UserVo getCurrentUser();

    /**
     * 更新用户信息
     *
     * @param userDto 用户信息
     * @return 更新是否成功
     */
    boolean updateUser(UserDto userDto);

    /**
     * 更新当前登录用户的个人设置 JSON。
     *
     * @param settings 设置项
     * @return 合并后的设置
     */
    Map<String, Object> updateCurrentUserSettings(Map<String, Object> settings);

    /**
     * 绑定或换绑当前登录用户邮箱。
     *
     * @param email 邮箱
     * @param code 邮箱验证码
     * @return 是否成功
     */
    boolean bindCurrentUserEmail(String email, String code);

    /**
     * 解绑当前登录用户邮箱。
     *
     * @return 是否成功
     */
    boolean unbindCurrentUserEmail();

    /**
     * 修改密码
     *
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改是否成功
     */
    boolean changePassword(String oldPassword, String newPassword);

    /**
     * Delete the currently logged-in user after password confirmation.
     *
     * @param currentPassword current login password
     * @return whether deletion succeeded
     */
    boolean deleteCurrentUserAccount(String currentPassword);

    /**
     * 分页查询用户列表
     *
     * @param userQo 查询条件
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 用户列表
     */
    List<UserVo> getUserList(UserQo userQo, int pageNum, int pageSize);

    /**
     * 统计用户数量
     *
     * @param userQo 查询条件
     * @return 用户数量
     */
    long countUsers(UserQo userQo);

    /**
     * 启用/禁用用户
     *
     * @param id 用户ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateUserStatus(Long id, Integer status);

    /**
     * 调整用户配额
     *
     * @param id 用户ID
     * @param quota 配额变化量
     * @return 是否成功
     */
    boolean adjustQuota(Long id, Integer quota);

    /**
     * 覆盖用户配额
     *
     * @param id 用户ID
     * @param quota 新配额
     * @return 是否成功
     */
    boolean overrideQuota(Long id, Integer quota);

    /**
     * 批量调整用户配额
     *
     * @param ids 用户ID列表
     * @param quota 配额变化量
     * @return 是否成功
     */
    boolean batchAdjustQuota(List<Long> ids, Integer quota);

    /**
     * 批量覆盖用户配额
     *
     * @param ids 用户ID列表
     * @param quota 新配额
     * @return 是否成功
     */
    boolean batchOverrideQuota(List<Long> ids, Integer quota);

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 是否成功
     */
    boolean deleteUser(Long id);

    /**
     * 根据用户名或邮箱查询用户
     *
     * @param username 用户名
     * @param email 邮箱
     * @return 用户信息
     */
    User getUserByUsernameOrEmail(String username, String email);

    /**
     * 根据邀请码查询用户
     *
     * @param affCode 邀请码
     * @return 用户信息
     */
    User getUserByAffCode(String affCode);

    /**
     * 更新用户最后登录时间
     *
     * @param id 用户ID
     */
    void updateLastLoginAt(Long id);

    /**
     * 生成访问令牌
     *
     * @param id 用户ID
     * @return 访问令牌
     */
    String generateAccessToken(Long id);

    /**
     * 转账邀请配额到主配额
     *
     * @param id 用户ID
     * @param quota 转账配额
     * @return 是否成功
     */
    boolean transferAffQuotaToQuota(Long id, Integer quota);

    /**
     * 获取邀请码
     *
     * @param id 用户ID
     * @return 邀请码
     */
    String getAffCode(Long id);
}
