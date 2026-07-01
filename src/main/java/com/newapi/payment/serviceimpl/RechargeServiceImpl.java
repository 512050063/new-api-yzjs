package com.newapi.payment.serviceimpl;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.payment.entity.Recharge;
import com.newapi.payment.entity.enums.PayStatusEnum;
import com.newapi.payment.entity.enums.ResultCode;
import com.newapi.payment.exception.ServiceException;
import com.newapi.payment.mapper.RechargeMapper;
import com.newapi.payment.service.RechargeService;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.security.UserPrincipal;
import com.newapi.yzjs.service.IUserService;
import com.newapi.yzjs.util.SnowFlake;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class RechargeServiceImpl extends ServiceImpl<RechargeMapper, Recharge> implements RechargeService {

    @Autowired
    private IUserService userService;

    @Override
    public Recharge recharge(Double price) {
        if (price == null || price <= 0 || price > 1000000) {
            throw new ServiceException(ResultCode.RECHARGE_PRICE_ERROR);
        }

        UserPrincipal authUser = SecurityUtils.getCurrentUser();
        String sn = "Y" + SnowFlake.getId();
        long now = System.currentTimeMillis() / 1000;

        Recharge recharge = new Recharge(sn, String.valueOf(authUser.getId()), authUser.getUsername(), price);
        recharge.setCreateTime(new DateTime());
        recharge.setCreatedAt(now);
        recharge.setUpdatedAt(now);
        recharge.setDeleted(0);
        this.save(recharge);

        return recharge;
    }

    @Override
    public void paySuccess(String sn, String receivableNo, String paymentMethod) {
        Recharge recharge = this.getOne(new QueryWrapper<Recharge>().eq("recharge_sn", sn));
        if (recharge != null && !PayStatusEnum.PAID.name().equals(recharge.getPayStatus())) {
            recharge.setPayStatus(PayStatusEnum.PAID.name());
            recharge.setReceivableNo(receivableNo);
            recharge.setPayTime(new DateTime());
            recharge.setRechargeWay(paymentMethod);
            recharge.setUpdatedAt(System.currentTimeMillis() / 1000);
            this.updateById(recharge);

            User user = userService.getById(recharge.getUserId());
            if (user != null) {
                BigDecimal currentQuota = user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO;
                user.setQuota(currentQuota.add(BigDecimal.valueOf(recharge.getRechargeMoney())));
                userService.updateById(user);
            }
        }
    }

    @Override
    public Recharge getRecharge(String sn) {
        Recharge recharge = this.getOne(new QueryWrapper<Recharge>().eq("recharge_sn", sn));
        if (recharge != null) {
            return recharge;
        }
        throw new ServiceException(ResultCode.ORDER_NOT_EXIST);
    }
}
