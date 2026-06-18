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

/**
 * 预存款业务层实现
 *
 * @author pikachu
 * @since 2020-02-25 14:10:16
 */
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
        //获取当前登录的会员
        User user = userService.getById(authUser.getId());
        //构建sn
        String sn = "Y" + SnowFlake.getId();
        //整合充值订单数据
        Recharge recharge = new Recharge(sn, ""+authUser.getId(), authUser.getUsername(),price, price);
        recharge.setCreateTime(new DateTime());
        //添加预存款充值账单
        this.save(recharge);
        //返回预存款
        return recharge;
    }


    @Override
    public void paySuccess(String sn, String receivableNo, String paymentMethod) {
        //根据sn获取支付账单
        Recharge recharge = this.getOne(new QueryWrapper<Recharge>().eq("trade_no", sn));
        //如果支付账单不为空则进行一下逻辑
        if (recharge != null && !recharge.getPayStatus().equals(PayStatusEnum.PAID.name())) {
            //将此账单支付状态更改为已支付
            recharge.setPayStatus(PayStatusEnum.PAID.name());
            recharge.setReceivableNo(receivableNo);
            recharge.setPayTime(new DateTime());
            recharge.setRechargeWay(paymentMethod);
            //执行保存操作
            this.updateById(recharge);
            // 增加预存款余额
            User user = userService.getById(recharge.getUserId());
            if (user != null) {
                user.setQuota(user.getQuota().add(BigDecimal.valueOf(recharge.getRechargeMoney())));
                userService.updateById(user);
            }

        }
    }

    @Override
    public Recharge getRecharge(String sn) {
        Recharge recharge = this.getOne(new QueryWrapper<Recharge>().eq("trade_no", sn));
        if (recharge != null) {
            return recharge;
        }
        throw new ServiceException(ResultCode.ORDER_NOT_EXIST);
    }
}