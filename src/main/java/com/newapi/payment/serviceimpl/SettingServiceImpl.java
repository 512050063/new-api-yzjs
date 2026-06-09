package com.newapi.payment.serviceimpl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.payment.entity.Setting;
import com.newapi.payment.mapper.SettingMapper;
import com.newapi.payment.service.SettingService;
import org.springframework.stereotype.Service;

/**
 * 配置业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 3:52 下午
 */
@Service
public class SettingServiceImpl extends ServiceImpl<SettingMapper, Setting> implements SettingService {

    @Override
    public Setting get(String key) {
        LambdaQueryWrapper<Setting> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Setting::getKey, key);
        Setting setting = this.getOne(queryWrapper);
        return setting;
    }


}