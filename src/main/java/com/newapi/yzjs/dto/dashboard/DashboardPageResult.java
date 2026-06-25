package com.newapi.yzjs.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardPageResult<T> {

    private List<T> items;
    private long total;
    private int page;
    private int size;
    private long totalPages;

    public static <T> DashboardPageResult<T> of(List<T> items, long total, int page, int size) {
        long totalPages = size > 0 ? (long) Math.ceil(total * 1.0 / size) : 0L;
        return new DashboardPageResult<>(items, total, page, size, totalPages);
    }
}
