
package com.newapi.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "PageResult", description = "分页结果")
public class PageResult&lt;T&gt; implements Serializable {

    @Schema(description = "数据列表")
    private List&lt;T&gt; records;

    @Schema(description = "总记录数")
    private long total;

    @Schema(description = "当前页")
    private long pageNum;

    @Schema(description = "每页条数")
    private long pageSize;

    @Schema(description = "总页数")
    private long pages;

    public static &lt;T&gt; PageResult&lt;T&gt; of(List&lt;T&gt; records, long total, long pageNum, long pageSize) {
        long pages = pageSize &gt; 0 ? (total + pageSize - 1) / pageSize : 0;
        return new PageResult&lt;&gt;(records, total, pageNum, pageSize, pages);
    }
}

