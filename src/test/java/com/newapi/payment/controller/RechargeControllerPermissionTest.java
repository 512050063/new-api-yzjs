package com.newapi.payment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.payment.entity.Recharge;
import com.newapi.payment.service.RechargeService;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.security.UserPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RechargeControllerPermissionTest {

    @Mock
    private RechargeService rechargeService;

    @InjectMocks
    private RechargeController rechargeController;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void commonUserRechargeOrdersAreAlwaysScopedToCurrentUser() {
        setCurrentUser(6L, "lifangchao", Constants.ROLE_COMMON_USER);
        Recharge filter = new Recharge();
        filter.setUserId("1");
        PageEntity<Recharge> page = page(filter);

        rechargeController.getRechargePage(page);

        assertEquals("6", filter.getUserId(), "普通用户查询充值订单时必须强制限定为当前登录用户");
    }

    @Test
    void commonUserRechargeOrdersWithoutFilterAreStillScopedToCurrentUser() {
        setCurrentUser(6L, "lifangchao", Constants.ROLE_COMMON_USER);
        PageEntity<Recharge> page = page(null);

        rechargeController.getRechargePage(page);

        assertNotNull(page.getEntity(), "充值订单查询未传筛选条件时应初始化空筛选对象");
        assertEquals("6", page.getEntity().getUserId(), "普通用户即使不传筛选条件，也只能查询当前登录用户的充值订单");
    }

    @Test
    void rootUserCanQueryAllRechargeOrdersWhenNoUserFilterIsProvided() {
        setCurrentUser(1L, "root", Constants.ROLE_ROOT_USER);
        Recharge filter = new Recharge();

        rechargeController.getRechargePage(page(filter));

        assertFalse("1".equals(filter.getUserId()), "超级管理员不传用户筛选时应能查看全平台充值订单");
    }

    @Test
    void rootUserCanFilterRechargeOrdersByRequestedUser() {
        setCurrentUser(1L, "root", Constants.ROLE_ROOT_USER);
        Recharge filter = new Recharge();
        filter.setUserId("6");

        rechargeController.getRechargePage(page(filter));

        assertEquals("6", filter.getUserId(), "超级管理员可以按指定用户筛选充值订单");
    }

    private PageEntity<Recharge> page(Recharge filter) {
        when(rechargeService.page(any(Page.class), any()))
                .thenReturn(new Page<Recharge>(1, 10));
        PageEntity<Recharge> page = new PageEntity<>();
        page.setPageNum(1);
        page.setPageSize(10);
        page.setEntity(filter);
        return page;
    }

    private void setCurrentUser(Long id, String username, Integer role) {
        UserPrincipal principal = new UserPrincipal(
                id,
                username,
                role,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
