package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.dto.dashboard.DashboardAdminQuery;
import com.newapi.yzjs.dto.dashboard.DashboardPageResult;
import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.DashboardAdminUsageService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.beans.PropertyEditorSupport;
import java.util.Date;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dashboard/admin")
public class DashboardAdminController {

    private final DashboardAdminUsageService dashboardAdminUsageService;

    @InitBinder
    public void initDashboardDateBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Date.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (!StringUtils.hasText(text)) {
                    setValue(null);
                    return;
                }
                try {
                    setValue(new Date(Long.parseLong(text.trim())));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Dashboard timestamps must use epoch milliseconds", e);
                }
            }
        });
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(
            @RequestParam(required = false) Date startTime,
            @RequestParam(required = false) Date endTime,
            @RequestParam(required = false, defaultValue = "quota") String metric
    ) {
        Result<Map<String, Object>> denied = denyUnlessRoot();
        if (denied != null) {
            return denied;
        }
        DashboardAdminQuery query = baseQuery(startTime, endTime, metric);
        return execute(() -> dashboardAdminUsageService.getOverview(query));
    }

    @GetMapping("/models")
    public Result<Map<String, Object>> models(
            @RequestParam(required = false) Date startTime,
            @RequestParam(required = false) Date endTime,
            @RequestParam(required = false) String modelName,
            @RequestParam(required = false) String username,
            @RequestParam(required = false, defaultValue = "quota") String metric
    ) {
        Result<Map<String, Object>> denied = denyUnlessRoot();
        if (denied != null) {
            return denied;
        }
        DashboardAdminQuery query = baseQuery(startTime, endTime, metric);
        query.setModelName(modelName);
        query.setUsername(username);
        return execute(() -> dashboardAdminUsageService.getModels(query));
    }

    @GetMapping("/users")
    public Result<Map<String, Object>> users(
            @RequestParam(required = false) Date startTime,
            @RequestParam(required = false) Date endTime,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false, defaultValue = "quota") String metric
    ) {
        Result<Map<String, Object>> denied = denyUnlessRoot();
        if (denied != null) {
            return denied;
        }
        DashboardAdminQuery query = baseQuery(startTime, endTime, metric);
        query.setUsername(username);
        query.setRole(role);
        query.setStatus(status);
        return execute(() -> dashboardAdminUsageService.getUsers(query));
    }

    @GetMapping("/overview/recent-calls")
    public Result<DashboardPageResult<?>> recentCalls(DashboardAdminQuery query) {
        Result<DashboardPageResult<?>> denied = denyUnlessRoot();
        if (denied != null) {
            return denied;
        }
        return execute(() -> dashboardAdminUsageService.getRecentCalls(query));
    }

    @GetMapping("/overview/top-models")
    public Result<DashboardPageResult<?>> topModels(DashboardAdminQuery query) {
        Result<DashboardPageResult<?>> denied = denyUnlessRoot();
        if (denied != null) {
            return denied;
        }
        return execute(() -> dashboardAdminUsageService.getTopModels(query));
    }

    @GetMapping("/overview/top-users")
    public Result<DashboardPageResult<?>> topUsers(DashboardAdminQuery query) {
        Result<DashboardPageResult<?>> denied = denyUnlessRoot();
        if (denied != null) {
            return denied;
        }
        return execute(() -> dashboardAdminUsageService.getTopUsers(query));
    }

    @GetMapping("/models/details")
    public Result<DashboardPageResult<?>> modelDetails(DashboardAdminQuery query) {
        Result<DashboardPageResult<?>> denied = denyUnlessRoot();
        if (denied != null) {
            return denied;
        }
        return execute(() -> dashboardAdminUsageService.getModelDetails(query));
    }

    @GetMapping("/users/distribution")
    public Result<DashboardPageResult<?>> userDistribution(DashboardAdminQuery query) {
        Result<DashboardPageResult<?>> denied = denyUnlessRoot();
        if (denied != null) {
            return denied;
        }
        return execute(() -> dashboardAdminUsageService.getUserDistribution(query));
    }

    @GetMapping("/users/ranking")
    public Result<DashboardPageResult<?>> userRanking(DashboardAdminQuery query) {
        Result<DashboardPageResult<?>> denied = denyUnlessRoot();
        if (denied != null) {
            return denied;
        }
        return execute(() -> dashboardAdminUsageService.getUserRanking(query));
    }

    private DashboardAdminQuery baseQuery(Date startTime, Date endTime, String metric) {
        DashboardAdminQuery query = new DashboardAdminQuery();
        query.setStartTime(startTime);
        query.setEndTime(endTime);
        query.setMetric(metric);
        return query;
    }

    private <T> Result<T> denyUnlessRoot() {
        if (SecurityUtils.getCurrentUserId() == null) {
            return Result.error(401, "用户未登录");
        }
        if (!SecurityUtils.isRoot()) {
            return Result.error(403, "无权查看全平台数据");
        }
        return null;
    }

    private <T> Result<T> execute(QuerySupplier<T> supplier) {
        try {
            return Result.ok(supplier.get());
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        }
    }

    private interface QuerySupplier<T> {
        T get();
    }
}
