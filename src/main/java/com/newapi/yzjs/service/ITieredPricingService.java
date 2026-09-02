
package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.dto.TieredPricingDto;
import com.newapi.yzjs.entity.qo.TieredPricingCompareQo;
import com.newapi.yzjs.entity.qo.TieredPricingQo;
import com.newapi.yzjs.entity.vo.TieredPricingCompareDetailVo;
import com.newapi.yzjs.entity.vo.TieredPricingCompareSummaryVo;
import com.newapi.yzjs.entity.vo.TieredPricingHistoryVo;
import com.newapi.yzjs.entity.vo.TieredPricingVo;
import com.newapi.yzjs.entity.vo.ModelSquareCompareVo;

import java.util.List;

public interface ITieredPricingService extends IService<TieredPricing> {

    TieredPricingVo createPricing(TieredPricingDto dto);

    TieredPricingVo updatePricing(TieredPricingDto dto);

    TieredPricingVo getPricingById(Long id);

    TieredPricingVo getPricingById(Long id, Integer expectedScope);

    boolean deletePricing(Long id);

    boolean deletePricing(Long id, Integer expectedScope);

    Page<TieredPricingVo> getPricingPage(TieredPricingQo qo, int pageNum, int pageSize);

    boolean toggleStatus(Long id, Integer status);

    boolean toggleStatus(Long id, Integer status, Integer expectedScope);

    List<TieredPricingHistoryVo> getPricingHistory(Long pricingId);

    List<TieredPricingHistoryVo> getPricingHistory(Long pricingId, Integer expectedScope);

    /**
     * 获取模型广场列表
     * @param qo
     * @param pageNum
     * @param pageSize
     * @return
     */
    Page<TieredPricingVo> modelSquare(TieredPricingQo qo, int pageNum, int pageSize);

    /**
     * 关联官方参考定价（记录引用模式）：将 scope=0 平台定价的 official_ref_id 指向某条 scope=-1 官方定价
     * @param id 平台定价主键(pricing_scope=0)
     * @param officialPricingId 官方参考定价主键(pricing_scope=-1)
     */
    void bindOfficialPricing(Long id, Long officialPricingId);

    /**
     * 解绑官方参考定价：将 scope=0 平台定价的 official_ref_id 置空
     * @param id 平台定价主键(pricing_scope=0)
     */
    void unbindOfficialPricing(Long id);

    /**
     * 模型广场对比查询：分页返回平台定价 + 对应官方参考定价
     */
    Page<ModelSquareCompareVo> modelSquareCompare(TieredPricingQo qo, int pageNum, int pageSize);

    TieredPricingCompareSummaryVo compareTieredPricing(TieredPricingCompareQo qo);

    TieredPricingCompareDetailVo getCompareDetail(String modelId, Long channelId);

    TieredPricingVo getPricingByModelName(String modelName);
}
