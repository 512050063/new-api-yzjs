package com.newapi.yzjs.controller;

import com.newapi.payment.entity.enums.ClientTypeEnum;
import com.newapi.payment.entity.enums.OrderTypeEnum;
import com.newapi.payment.entity.enums.PayStatusEnum;
import com.newapi.payment.entity.enums.PaymentMethodEnum;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.enums.ChannelStatusEnum;
import com.newapi.yzjs.entity.enums.KeyStatusEnum;
import com.newapi.yzjs.entity.enums.ModelStatusEnum;
import com.newapi.yzjs.entity.enums.RedemptionStatusEnum;
import com.newapi.yzjs.entity.enums.UserStatusEnum;
import com.newapi.yzjs.entity.vo.EnumItem;
import com.newapi.yzjs.relay.constant.ApiType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/enum")
@Tag(name = "枚举管理", description = "统一枚举数据接口")
public class EnumController {

    private static final Map<String, List<EnumItem>> ENUM_REGISTRY = new LinkedHashMap<>();

    static {
        // ApiType
        List<EnumItem> apiTypes = Arrays.stream(ApiType.values())
                .map(t -> new EnumItem(t.getCode(), t.getName()))
                .collect(Collectors.toList());
        ENUM_REGISTRY.put("ApiType", apiTypes);

        // ChannelStatus
        List<EnumItem> channelStatuses = Arrays.stream(ChannelStatusEnum.values())
                .map(e -> new EnumItem(e.getCode(), e.getLabel()))
                .collect(Collectors.toList());
        ENUM_REGISTRY.put("ChannelStatus", channelStatuses);

        // ModelStatus
        List<EnumItem> modelStatuses = Arrays.stream(ModelStatusEnum.values())
                .map(e -> new EnumItem(e.getCode(), e.getLabel()))
                .collect(Collectors.toList());
        ENUM_REGISTRY.put("ModelStatus", modelStatuses);

        // KeyStatus
        List<EnumItem> keyStatuses = Arrays.stream(KeyStatusEnum.values())
                .map(e -> new EnumItem(e.getCode(), e.getLabel()))
                .collect(Collectors.toList());
        ENUM_REGISTRY.put("KeyStatus", keyStatuses);

        // UserStatus
        List<EnumItem> userStatuses = Arrays.stream(UserStatusEnum.values())
                .map(e -> new EnumItem(e.getCode(), e.getLabel()))
                .collect(Collectors.toList());
        ENUM_REGISTRY.put("UserStatus", userStatuses);

        // PaymentMethod
        List<EnumItem> paymentMethods = Arrays.stream(PaymentMethodEnum.values())
                .map(e -> new EnumItem(e.ordinal() + 1, e.paymentName()))
                .collect(Collectors.toList());
        ENUM_REGISTRY.put("PaymentMethod", paymentMethods);

        // PayStatus
        List<EnumItem> payStatuses = Arrays.stream(PayStatusEnum.values())
                .map(e -> new EnumItem(e.ordinal() + 1, e.description()))
                .collect(Collectors.toList());
        ENUM_REGISTRY.put("PayStatus", payStatuses);

        // OrderType
        List<EnumItem> orderTypes = Arrays.stream(OrderTypeEnum.values())
                .map(e -> new EnumItem(e.ordinal() + 1, e.name()))
                .collect(Collectors.toList());
        ENUM_REGISTRY.put("OrderType", orderTypes);

        // ClientType
        List<EnumItem> clientTypes = Arrays.stream(ClientTypeEnum.values())
                .map(e -> new EnumItem(e.ordinal() + 1, e.clientName()))
                .collect(Collectors.toList());
        ENUM_REGISTRY.put("ClientType", clientTypes);

        // RedemptionStatus
        List<EnumItem> redemptionStatuses = Arrays.stream(RedemptionStatusEnum.values())
                .map(e -> new EnumItem(e.getCode(), e.getLabel()))
                .collect(Collectors.toList());
        ENUM_REGISTRY.put("RedemptionStatus", redemptionStatuses);
    }

    @Operation(summary = "获取所有枚举类型")
    @GetMapping("/list")
    public Result<Map<String, List<EnumItem>>> getAllEnums() {
        return Result.ok(new LinkedHashMap<>(ENUM_REGISTRY));
    }

    @Operation(summary = "获取指定枚举类型")
    @GetMapping("/{type}")
    public Result<List<EnumItem>> getEnumByType(
            @Parameter(description = "枚举类型名称") @PathVariable String type) {
        List<EnumItem> items = ENUM_REGISTRY.get(type);
        if (items == null) {
            return Result.error("不支持的枚举类型: " + type);
        }
        return Result.ok(items);
    }
}
