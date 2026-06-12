package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.entity.Checkin;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.entity.dto.CheckinDto;
import com.newapi.yzjs.entity.qo.CheckinQo;
import com.newapi.yzjs.entity.vo.CheckinVo;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.CheckinMapper;
import com.newapi.yzjs.mapper.UserMapper;
import com.newapi.yzjs.service.ICheckinService;
import com.newapi.yzjs.service.ILogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CheckinServiceImpl extends ServiceImpl<CheckinMapper, Checkin> implements ICheckinService {

    private final UserMapper userMapper;
    private final ILogService logService;
    
    // 签到配置（实际应该从数据库或配置文件读取）
    private static final boolean CHECKIN_ENABLED = true;
    private static final int MIN_QUOTA = 10;
    private static final int MAX_QUOTA = 50;

    public CheckinServiceImpl(UserMapper userMapper, ILogService logService) {
        this.userMapper = userMapper;
        this.logService = logService;
    }

    @Override
    public Map<String, Object> getCheckinStatus(Long userId, String month) {
        Map<String, Object> result = new HashMap<>();
        result.put("enabled", CHECKIN_ENABLED);
        result.put("min_quota", MIN_QUOTA);
        result.put("max_quota", MAX_QUOTA);
        
        if (!CHECKIN_ENABLED) {
            return result;
        }
        
        // 处理月份参数
        YearMonth targetMonth;
        if (StringUtils.hasText(month)) {
            try {
                targetMonth = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy-MM"));
            } catch (Exception e) {
                targetMonth = YearMonth.now();
            }
        } else {
            targetMonth = YearMonth.now();
        }
        
        // 获取当月签到记录
        String monthStr = targetMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        LambdaQueryWrapper<Checkin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Checkin::getUserId, userId.intValue())
               .likeRight(Checkin::getCheckinDate, monthStr)
               .orderByDesc(Checkin::getCreatedAt);
        
        List<Checkin> checkins = this.list(wrapper);
        
        // 构建统计数据
        Set<String> checkinDates = checkins.stream()
                .map(Checkin::getCheckinDate)
                .collect(Collectors.toSet());
        
        int daysInMonth = targetMonth.lengthOfMonth();
        LocalDate today = LocalDate.now();
        boolean checkedToday = checkinDates.contains(today.toString());
        
        int totalQuota = checkins.stream()
                .mapToInt(c -> c.getQuotaAwarded() != null ? c.getQuotaAwarded() : 0)
                .sum();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("checked_dates", new ArrayList<>(checkinDates));
        stats.put("checked_today", checkedToday);
        stats.put("total_quota", totalQuota);
        stats.put("checkin_count", checkins.size());
        stats.put("days_in_month", daysInMonth);
        
        result.put("stats", stats);
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckinVo doCheckin(Long userId) {
        if (!CHECKIN_ENABLED) {
            throw new BusinessException("签到功能未启用");
        }
        
        LocalDate today = LocalDate.now();
        String todayStr = today.toString();
        
        // 检查今天是否已签到
        LambdaQueryWrapper<Checkin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Checkin::getUserId, userId.intValue())
               .eq(Checkin::getCheckinDate, todayStr);
        
        Checkin existingCheckin = this.getOne(wrapper);
        if (existingCheckin != null) {
            throw new BusinessException("今日已签到");
        }
        
        // 生成随机配额
        int quotaAwarded = ThreadLocalRandom.current().nextInt(MIN_QUOTA, MAX_QUOTA + 1);
        
        // 创建签到记录
        Checkin checkin = new Checkin();
        checkin.setUserId(userId.intValue());
        checkin.setCheckinDate(todayStr);
        checkin.setQuotaAwarded(quotaAwarded);
        checkin.setCreatedAt(System.currentTimeMillis() / 1000);
        
        this.save(checkin);
        
        // 更新用户配额
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setQuota((user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO).add(BigDecimal.valueOf(quotaAwarded)));
            userMapper.updateById(user);
            
            // 记录日志
            logService.recordLog(userId, Constants.LOG_TYPE_SYSTEM,
                    "签到成功，获得配额 " + quotaAwarded);
        }
        
        return convertToVo(checkin);
    }

    @Override
    public List<CheckinVo> getUserCheckinHistory(Long userId, String month, int pageNum, int pageSize) {
        Page<Checkin> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Checkin> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(Checkin::getUserId, userId.intValue());
        
        if (StringUtils.hasText(month)) {
            wrapper.likeRight(Checkin::getCheckinDate, month);
        }
        
        wrapper.orderByDesc(Checkin::getId);
        
        Page<Checkin> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countUserCheckinHistory(Long userId, String month) {
        LambdaQueryWrapper<Checkin> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(Checkin::getUserId, userId.intValue());
        
        if (StringUtils.hasText(month)) {
            wrapper.likeRight(Checkin::getCheckinDate, month);
        }
        
        return this.count(wrapper);
    }

    private CheckinVo convertToVo(Checkin checkin) {
        CheckinVo vo = new CheckinVo();
        BeanUtils.copyProperties(checkin, vo);
        return vo;
    }
}
