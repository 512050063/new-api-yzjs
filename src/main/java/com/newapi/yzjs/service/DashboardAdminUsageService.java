package com.newapi.yzjs.service;

import com.newapi.yzjs.dto.dashboard.DashboardAdminQuery;
import com.newapi.yzjs.dto.dashboard.DashboardPageResult;

import java.util.Map;

public interface DashboardAdminUsageService {

    Map<String, Object> getOverview(DashboardAdminQuery query);

    Map<String, Object> getModels(DashboardAdminQuery query);

    Map<String, Object> getUsers(DashboardAdminQuery query);

    DashboardPageResult<?> getRecentCalls(DashboardAdminQuery query);

    DashboardPageResult<?> getTopModels(DashboardAdminQuery query);

    DashboardPageResult<?> getTopUsers(DashboardAdminQuery query);

    DashboardPageResult<?> getModelDetails(DashboardAdminQuery query);

    DashboardPageResult<?> getUserDistribution(DashboardAdminQuery query);

    DashboardPageResult<?> getUserRanking(DashboardAdminQuery query);
}
