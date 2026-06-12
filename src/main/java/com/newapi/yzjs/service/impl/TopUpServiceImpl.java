package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.entity.TopUp;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.entity.dto.TopUpDto;
import com.newapi.yzjs.entity.qo.TopUpQo;
import com.newapi.yzjs.entity.vo.TopUpVo;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.TopUpMapper;
import com.newapi.yzjs.mapper.UserMapper;
import com.newapi.yzjs.service.ILogService;
import com.newapi.yzjs.service.ITopUpService;

import com.newapi.yzjs.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TopUpServiceImpl extends ServiceImpl<TopUpMapper, TopUp> implements ITopUpService {

    private final UserMapper userMapper;
    private final ILogService logService;
    
    // 用于防止重复处理的锁
    private final Map<String, Object> tradeNoLocks = new ConcurrentHashMap<>();

    public TopUpServiceImpl(UserMapper userMapper, ILogService logService) {
        this.userMapper = userMapper;
        this.logService = logService;
    }

    @Override
    public Map<String, Object> getTopUpInfo() {
        Map<String, Object> result = new HashMap<>();
        
        // 支付方式
        List<Map<String, String>> payMethods = new ArrayList<>();
        Map<String, String> epayMethod = new HashMap<>();
        epayMethod.put("name", "易支付");
        epayMethod.put("type", "epay");
        epayMethod.put("color", "rgba(var(--semi-blue-5), 1)");
        epayMethod.put("min_topup", "10");
        payMethods.add(epayMethod);
        
        result.put("pay_methods", payMethods);
        result.put("min_topup", 10);
        result.put("enable_online_topup", true);
        
        // 金额选项
        List<Integer> amountOptions = Arrays.asList(10, 50, 100, 200, 500, 1000);
        result.put("amount_options", amountOptions);
        
        // 折扣配置
        Map<Integer, Double> discount = new HashMap<>();
        discount.put(100, 0.95);
        discount.put(200, 0.90);
        discount.put(500, 0.85);
        discount.put(1000, 0.80);
        result.put("discount", discount);
        
        return result;
    }

    @Override
    public List<TopUpVo> getUserTopUps(Long userId, TopUpQo qo, int pageNum, int pageSize) {
        Page<TopUp> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<TopUp> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(TopUp::getUserId, userId);
        
        if (StringUtils.hasText(qo.getTradeNo())) {
            wrapper.like(TopUp::getTradeNo, qo.getTradeNo());
        }
        if (StringUtils.hasText(qo.getStatus())) {
            wrapper.eq(TopUp::getStatus, qo.getStatus());
        }
        if (qo.getStartTimestamp() != null) {
            wrapper.ge(TopUp::getCreateTime, qo.getStartTimestamp());
        }
        if (qo.getEndTimestamp() != null) {
            wrapper.le(TopUp::getCreateTime, qo.getEndTimestamp());
        }
        
        wrapper.orderByDesc(TopUp::getId);
        
        Page<TopUp> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countUserTopUps(Long userId, TopUpQo qo) {
        LambdaQueryWrapper<TopUp> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(TopUp::getUserId, userId);
        
        if (StringUtils.hasText(qo.getTradeNo())) {
            wrapper.like(TopUp::getTradeNo, qo.getTradeNo());
        }
        if (StringUtils.hasText(qo.getStatus())) {
            wrapper.eq(TopUp::getStatus, qo.getStatus());
        }
        if (qo.getStartTimestamp() != null) {
            wrapper.ge(TopUp::getCreateTime, qo.getStartTimestamp());
        }
        if (qo.getEndTimestamp() != null) {
            wrapper.le(TopUp::getCreateTime, qo.getEndTimestamp());
        }
        
        return this.count(wrapper);
    }

    @Override
    public List<TopUpVo> getAllTopUps(TopUpQo qo, int pageNum, int pageSize) {
        Page<TopUp> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<TopUp> wrapper = new LambdaQueryWrapper<>();
        
        if (qo.getUserId() != null) {
            wrapper.eq(TopUp::getUserId, qo.getUserId());
        }
        if (StringUtils.hasText(qo.getTradeNo())) {
            wrapper.like(TopUp::getTradeNo, qo.getTradeNo());
        }
        if (StringUtils.hasText(qo.getStatus())) {
            wrapper.eq(TopUp::getStatus, qo.getStatus());
        }
        if (StringUtils.hasText(qo.getPaymentProvider())) {
            wrapper.eq(TopUp::getPaymentProvider, qo.getPaymentProvider());
        }
        if (qo.getStartTimestamp() != null) {
            wrapper.ge(TopUp::getCreateTime, qo.getStartTimestamp());
        }
        if (qo.getEndTimestamp() != null) {
            wrapper.le(TopUp::getCreateTime, qo.getEndTimestamp());
        }
        
        wrapper.orderByDesc(TopUp::getId);
        
        Page<TopUp> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countAllTopUps(TopUpQo qo) {
        LambdaQueryWrapper<TopUp> wrapper = new LambdaQueryWrapper<>();
        
        if (qo.getUserId() != null) {
            wrapper.eq(TopUp::getUserId, qo.getUserId());
        }
        if (StringUtils.hasText(qo.getTradeNo())) {
            wrapper.like(TopUp::getTradeNo, qo.getTradeNo());
        }
        if (StringUtils.hasText(qo.getStatus())) {
            wrapper.eq(TopUp::getStatus, qo.getStatus());
        }
        if (StringUtils.hasText(qo.getPaymentProvider())) {
            wrapper.eq(TopUp::getPaymentProvider, qo.getPaymentProvider());
        }
        if (qo.getStartTimestamp() != null) {
            wrapper.ge(TopUp::getCreateTime, qo.getStartTimestamp());
        }
        if (qo.getEndTimestamp() != null) {
            wrapper.le(TopUp::getCreateTime, qo.getEndTimestamp());
        }
        
        return this.count(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TopUpVo createTopUp(TopUpDto dto, Long userId) {
        if (dto.getAmount() == null || dto.getAmount() <= 0) {
            throw new BusinessException("充值金额必须大于0");
        }
        
        // 生成交易号
        String tradeNo = "USR" + userId + "NO" + System.currentTimeMillis() + StringUtil.generateRandomString(6);
        
        // 计算金额（这里简化处理）
        double money = dto.getAmount() * 0.01; // 假设比例
        
        TopUp topUp = new TopUp();
        topUp.setUserId(userId);
        topUp.setAmount(dto.getAmount());
        topUp.setMoney(money);
        topUp.setTradeNo(tradeNo);
        topUp.setPaymentMethod(dto.getPaymentMethod());
        topUp.setPaymentProvider(dto.getPaymentProvider() != null ? dto.getPaymentProvider() : "epay");
        topUp.setStatus(Constants.TOP_UP_STATUS_PENDING);
        topUp.setCreateTime(System.currentTimeMillis() / 1000);
        
        this.save(topUp);
        
        return convertToVo(topUp);
    }

    @Override
    public TopUpVo getTopUpByTradeNo(String tradeNo) {
        LambdaQueryWrapper<TopUp> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TopUp::getTradeNo, tradeNo);
        TopUp topUp = this.getOne(wrapper);
        return topUp != null ? convertToVo(topUp) : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean processPaymentSuccess(String tradeNo, String paymentProvider) {
        // 获取锁防止重复处理
        Object lock = tradeNoLocks.computeIfAbsent(tradeNo, k -> new Object());
        synchronized (lock) {
            try {
                LambdaQueryWrapper<TopUp> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(TopUp::getTradeNo, tradeNo);
                TopUp topUp = this.getOne(wrapper);
                
                if (topUp == null) {
                    log.warn("充值订单不存在: {}", tradeNo);
                    return false;
                }
                
                if (Constants.TOP_UP_STATUS_SUCCESS.equals(topUp.getStatus())) {
                    log.warn("充值订单已处理: {}", tradeNo);
                    return true;
                }
                
                if (!Constants.TOP_UP_STATUS_PENDING.equals(topUp.getStatus())) {
                    log.warn("充值订单状态异常: {}, status: {}", tradeNo, topUp.getStatus());
                    return false;
                }
                
                // 更新订单状态
                topUp.setStatus(Constants.TOP_UP_STATUS_SUCCESS);
                topUp.setCompleteTime(System.currentTimeMillis() / 1000);
                this.updateById(topUp);
                
                // 更新用户配额
                User user = userMapper.selectById(topUp.getUserId());
                if (user != null) {
                    user.setQuota((user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO).add(BigDecimal.valueOf(topUp.getAmount())));
                    userMapper.updateById(user);
                    
                    // 记录日志
                    logService.recordLog(topUp.getUserId(), Constants.LOG_TYPE_SYSTEM,
                            "充值成功，交易号: " + tradeNo + "，获得配额: " + topUp.getAmount());
                }
                
                log.info("充值订单处理成功: {}", tradeNo);
                return true;
            } finally {
                tradeNoLocks.remove(tradeNo);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean adminCompleteTopUp(String tradeNo, String clientIp) {
        return processPaymentSuccess(tradeNo, "admin");
    }

    private TopUpVo convertToVo(TopUp topUp) {
        TopUpVo vo = new TopUpVo();
        BeanUtils.copyProperties(topUp, vo);
        return vo;
    }
}
