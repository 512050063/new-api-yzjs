package com.newapi.yzjs.service;

import com.newapi.yzjs.service.impl.DashboardAdminUsageServiceImpl;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class DashboardAdminUsageServiceImplTest {

    @Test
    void amountUsesQuotaValueDirectlyBecauseQuotaIsRmbAmount() {
        BigDecimal amount = DashboardAdminUsageServiceImpl.amountFromRmbQuota(new BigDecimal("5432.99991600"));

        assertThat(amount).isEqualByComparingTo(new BigDecimal("5432.99991600"));
    }

    @Test
    void amountDoesNotRequireQuotaPerUnitConfiguration() {
        BigDecimal amount = DashboardAdminUsageServiceImpl.amountFromRmbQuota(new BigDecimal("85000"));

        assertThat(amount).isEqualByComparingTo(new BigDecimal("85000"));
    }

    @Test
    void amountUsesZeroWhenQuotaValueIsMissing() {
        BigDecimal amount = DashboardAdminUsageServiceImpl.amountFromRmbQuota(null);

        assertThat(amount).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
