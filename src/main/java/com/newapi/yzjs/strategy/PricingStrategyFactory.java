package com.newapi.yzjs.strategy;

import com.newapi.yzjs.enums.ModelCategoryEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class PricingStrategyFactory {

    @Autowired
    private Map<String, PricingStrategy> strategyMap;

    /**
     * 根据模型分类获取对应的计费策略
     * <p>
     * 根据传入的模型分类枚举，从策略映射中查找并返回对应的计费策略实现类。
     * 支持的模型分类与策略映射关系如下：
     * <ul>
     *     <li>TEXT → textPricingStrategy（文本模型计费策略）</li>
     *     <li>VOICE → voicePricingStrategy（语音模型计费策略）</li>
     *     <li>VISION_IMAGE → visionPricingStrategy（视觉图片模型计费策略）</li>
     *     <li>VISION_VIDEO → visionPricingStrategy（视觉视频模型计费策略）</li>
     *     <li>EMBEDDING → embeddingPricingStrategy（向量模型计费策略）</li>
     * </ul>
     * </p>
     *
     * @param modelCategory 模型分类枚举
     * @return 对应的计费策略实现
     * @throws IllegalArgumentException 当模型分类未知或不支持时抛出
     */
    public PricingStrategy getStrategy(ModelCategoryEnum modelCategory) {
        if (modelCategory == null) {
            log.warn("模型分类为空，无法获取计费策略");
            throw new IllegalArgumentException("模型分类不能为空");
        }

        String beanName;
        switch (modelCategory) {
            case TEXT:
                beanName = "textPricingStrategy";
                break;
            case VOICE:
                beanName = "voicePricingStrategy";
                break;
            case VISION_IMAGE:
            case VISION_VIDEO:
                beanName = "visionPricingStrategy";
                break;
            case EMBEDDING:
                beanName = "embeddingPricingStrategy";
                break;
            default:
                log.warn("未知的模型分类：{}，无法获取对应的计费策略", modelCategory);
                throw new IllegalArgumentException("不支持的模型分类：" + modelCategory);
        }

        PricingStrategy strategy = strategyMap.get(beanName);
        if (strategy == null) {
            log.warn("未找到对应的计费策略实现，beanName：{}，模型分类：{}", beanName, modelCategory);
            throw new IllegalArgumentException("未找到对应的计费策略实现：" + beanName);
        }

        return strategy;
    }
}
