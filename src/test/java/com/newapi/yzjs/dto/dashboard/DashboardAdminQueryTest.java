package com.newapi.yzjs.dto.dashboard;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DashboardAdminQueryTest {

    @Test
    void defaultsMissingDatesToTheMostRecentSevenDays() {
        DashboardAdminQuery query = new DashboardAdminQuery();

        query.normalize();

        assertThat(query.getStartTime()).isNotNull();
        assertThat(query.getEndTime()).isNotNull();
        assertThat(query.getStartTime()).isBefore(query.getEndTime());
    }
}
