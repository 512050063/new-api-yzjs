package com.newapi.yzjs.util;

import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.dto.TieredPricingDto;
import com.newapi.yzjs.entity.vo.TieredPricingVo;
import com.newapi.yzjs.service.ITieredPricingService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class TieredPricingDisplayFieldsTest {

    @Test
    void entitySettersGetters_6DisplayFields_consistentWithBeanCopy() {
        TieredPricing entity = new TieredPricing();
        entity.setModelIcon("minio://models/logos/entity-test.png");
        entity.setContextLength(256000L);
        entity.setInputModalities("text,audio");
        entity.setOutputModalities("text,audio,video");
        entity.setCapabilities("tts,stt");
        entity.setBatchLimit(100);

        TieredPricingVo vo = new TieredPricingVo();
        org.springframework.beans.BeanUtils.copyProperties(entity, vo);

        assertEquals(entity.getModelIcon(), vo.getModelIcon());
        assertEquals(entity.getContextLength(), vo.getContextLength());
        assertEquals(entity.getInputModalities(), vo.getInputModalities());
        assertEquals(entity.getOutputModalities(), vo.getOutputModalities());
        assertEquals(entity.getCapabilities(), vo.getCapabilities());
        assertEquals(entity.getBatchLimit(), vo.getBatchLimit());

        TieredPricingDto dto2 = new TieredPricingDto();
        org.springframework.beans.BeanUtils.copyProperties(entity, dto2);

        assertEquals(entity.getModelIcon(), dto2.getModelIcon());
        assertEquals(entity.getContextLength(), dto2.getContextLength());
        assertEquals(entity.getInputModalities(), dto2.getInputModalities());
        assertEquals(entity.getOutputModalities(), dto2.getOutputModalities());
        assertEquals(entity.getCapabilities(), dto2.getCapabilities());
        assertEquals(entity.getBatchLimit(), dto2.getBatchLimit());
    }

    @Test
    void voFields_all6DisplayFields_declaredWithCorrectTypes() throws NoSuchFieldException {
        assertField(TieredPricingVo.class, "modelIcon", String.class);
        assertField(TieredPricingVo.class, "contextLength", Long.class);
        assertField(TieredPricingVo.class, "inputModalities", String.class);
        assertField(TieredPricingVo.class, "outputModalities", String.class);
        assertField(TieredPricingVo.class, "capabilities", String.class);
        assertField(TieredPricingVo.class, "batchLimit", Integer.class);

        assertField(TieredPricingDto.class, "modelIcon", String.class);
        assertField(TieredPricingDto.class, "contextLength", Long.class);
        assertField(TieredPricingDto.class, "inputModalities", String.class);
        assertField(TieredPricingDto.class, "outputModalities", String.class);
        assertField(TieredPricingDto.class, "capabilities", String.class);
        assertField(TieredPricingDto.class, "batchLimit", Integer.class);

        assertField(TieredPricing.class, "modelIcon", String.class);
        assertField(TieredPricing.class, "contextLength", Long.class);
        assertField(TieredPricing.class, "inputModalities", String.class);
        assertField(TieredPricing.class, "outputModalities", String.class);
        assertField(TieredPricing.class, "capabilities", String.class);
        assertField(TieredPricing.class, "batchLimit", Integer.class);
    }

    private static void assertField(Class<?> clazz, String fieldName, Class<?> expectedType) throws NoSuchFieldException {
        Field field = clazz.getDeclaredField(fieldName);
        assertNotNull(field, "字段 " + fieldName + " 在 " + clazz.getSimpleName() + " 中不存在");
        assertEquals(expectedType, field.getType(),
                "字段 " + fieldName + " 在 " + clazz.getSimpleName() + " 中类型错误，期望 " + expectedType.getSimpleName() + " 实际 " + field.getType().getSimpleName());
    }

    @Nested
    @SpringBootTest
    @ActiveProfiles("local")
    @Transactional
    @Disabled("需要本地 MySQL(127.0.0.1:3306/newapi_local) + Redis(127.0.0.1:6379) 运行，" +
            "且已执行 sql/V20260730_01__add_tiered_pricing_display_fields.sql 添加 6 列。" +
            "环境就绪后移除此 @Disabled 注解即可运行。")
    class IntegrationRoundTripTest {

        @Autowired
        private ITieredPricingService tieredPricingService;

        @Test
        void roundTrip_saveWith6DisplayFields_queryByIdReturnsSameValues() {
            TieredPricingDto dto = new TieredPricingDto();
            dto.setModelName("display-fields-test-model-" + System.currentTimeMillis());
            dto.setModelId("gpt-display-test-001");
            dto.setModelCategory("text");
            dto.setPricingStatus("1");
            dto.setPricingMode("tiered");

            dto.setModelIcon("minio://models/logos/gpt-test.png");
            dto.setContextLength(128000L);
            dto.setInputModalities("text,image,file");
            dto.setOutputModalities("text,image");
            dto.setCapabilities("chat,vision,function_call,tool_use");
            dto.setBatchLimit(50);

            TieredPricingVo created = tieredPricingService.createPricing(dto);
            assertNotNull(created.getId());

            TieredPricingVo queried = tieredPricingService.getPricingById(created.getId());
            assertNotNull(queried);

            assertEquals("minio://models/logos/gpt-test.png", queried.getModelIcon());
            assertEquals(Long.valueOf(128000L), queried.getContextLength());
            assertEquals("text,image,file", queried.getInputModalities());
            assertEquals("text,image", queried.getOutputModalities());
            assertEquals("chat,vision,function_call,tool_use", queried.getCapabilities());
            assertEquals(Integer.valueOf(50), queried.getBatchLimit());
        }
    }
}
