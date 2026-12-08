# scheduleStatistics 程序逻辑说明文档

> **类路径**: `com.newapi.yzjs.job.StrategyStatisticsScheduler#scheduleStatistics()`
> **触发方式**: Spring `@Scheduled(initialDelay=30000, fixedRate=180000)` — 启动后30秒首次执行，之后每30分钟执行一次
> **输出表**: `strategy_statistics`（全量替换）

---

## 一、整体流程概览

```
Step 1 → 获取启用渠道
Step 2 → 读取全局定价配置，提取模型→策略映射
Step 3 → 查询近72小时日志，按(模型+渠道)分组统计
Step 4 → 计算成本分/延迟分/综合分
    4a → 从日志统计迭代（有真实数据的模型+渠道）
    4b → 补充无日志数据的配置模型（默认条目）
    4c → 归一化 + 排序 + 写入结果
Step 5 → 全量替换 strategy_statistics 表
Step 6 → 输出汇总日志
```

---

## 二、各步骤详细说明

### Step 1: 获取启用渠道

```java
List<Channel> enabledChannels = channelService.getEnabledChannels();
```

- 调用 `IChannelService.getEnabledChannels()` 获取所有 `status=1` 的渠道
- 构建 `channelMap: Map<Long, Channel>` 用于后续快速查找
- **提前退出**: 若无启用渠道则直接返回

### Step 2: 读取全局定价配置 → 模型策略映射

```java
pricingWrapper.eq(TieredPricing::getPricingStatus, 1)
              .eq(TieredPricing::getPricingScope, 0);  // 仅全局定价
```

遍历全局定价记录，构建三个映射：

| 映射 | Key | Value | 用途 |
|------|-----|-------|------|
| `modelStrategyMap` | `modelName` | 策略名 (cost_first/latency_first/smart) | 策略排序 |
| `modelCategoryMap` | `modelName` | `ModelCategoryEnum` | 成本计算采样场景选择 |
| `modelsNeedingStats` | — | `modelId` 集合 | 控制需要统计的模型范围 |

**关键逻辑**:
- `modelName` 取自 `TieredPricing.modelName`（显示名）
- `modelId` 取自 `TieredPricing.modelId`（唯一标识）
- `modelsNeedingStats` 存储的是 **`modelId`**（非 `modelName`）
- 策略默认值: 未配置时使用 `smart`
- 品类默认值: 未配置时使用 `TEXT`

### Step 3: 查询日志统计

```sql
SELECT model_name, channel_id,
       ROUND(AVG(use_time) * 1000) as avgLatency,
       COUNT(*) as callCount
FROM logs
WHERE created_at >= #{startTime}     -- 近72小时
  AND channel_id IS NOT NULL
  AND model_name IS NOT NULL AND model_name != ''
  AND quota IS NOT NULL AND quota > 0
  AND channel_id IN (启用渠道IDs)
GROUP BY model_name, channel_id
```

- 返回 `List<ChannelModelStats>`，每条记录是一个 (模型名, 渠道ID) 组合的聚合统计
- `avgLatency`: 平均耗时（从 `use_time` 字段计算）
- `callCount`: 调用次数
- 同时构建 `statsMap: Map<"modelName:channelId", ChannelModelStats>` 备用

### Step 4a: 从日志统计迭代（有真实数据的模型+渠道）

```
for each (ChannelModelStats stat : logStats):
    1. 取 stat.modelName 和 stat.channelId
    2. 从 modelStrategyMap 获取策略（无配置用默认 smart）
    3. 验证渠道存在且支持该模型
    4. 去重检查（processedModelChannels）
    5. 调用 channelCostCalculator.calculateWeightedCost() 计算加权成本
    6. 构建 ChannelModelEntry（hasLogData=true）
    7. 按 modelName 分组存入 modelEntriesMap
```

**注意**: 这里用 `stat.getModelName()`（日志中的模型名）作为 key，与 `modelStrategyMap` 的 key（定价配置的 `modelName`）进行匹配。

### Step 4b: 补充无日志数据的配置模型

```
for each (modelId in modelsNeedingStats):
    if modelId 在 modelEntriesMap 中无条目:
        为所有支持该模型的启用渠道生成默认条目
        (avgLatency=0, callCount=0, rawCost=null, hasLogData=false)
    else:
        检查已有条目中是否缺少某些渠道，缺少的补默认条目
```

**目的**: 确保所有配置了定价的模型，即使没有调用日志，也会在统计表中出现。

### Step 4c: 归一化计算 + 排序

对 `modelEntriesMap` 中每个模型的渠道列表：

#### 1) 成本归一化（仅用于内部排序打分）

```
costScores = ChannelCostCalculator.normalizeCosts(costs)
// min-max 归一化: costScore = (max - cost) / (max - min)
// 成本越低 → 分值越高（0~1）
// 所有成本相同 → 0.5
// 未配置定价 → 0.5
```

#### 2) 延迟归一化（置信度加权）

```
if (无日志数据):
    latencyScore = 0.5  (中性分)
elif (所有有日志渠道延迟相同):
    latencyScore = 0.5
else:
    baseScore = (maxLatency - latency) / (maxLatency - minLatency)
    confidence = callCount / maxCallCount
    latencyScore = confidence × baseScore + (1 - confidence) × 0.5
```

**置信度机制**: 调用次数越少的渠道，延迟分越向中性值 0.5 收缩，避免因少量数据产生极端评分。

#### 3) Smart 综合分

```
smartScore = 0.4 × costScore + 0.4 × latencyScore + 0.2
```

- costScore: 归一化成本分（0~1，越高越好）
- latencyScore: 归一化延迟分（0~1，越高越好）
- BASE_SCORE: 固定 0.2 基础分

#### 4) 策略排序

| 策略 | 排序规则 |
|------|----------|
| `cost_first` | 成本分降序（分高=成本低优先），同分按延迟升序 |
| `latency_first` | 延迟升序（低延迟优先） |
| `smart` | 综合分降序 |

#### 5) 写入结果

```java
StrategyStatistics stat = new StrategyStatistics();
stat.setModelId(modelId);              // modelId（非modelName）
stat.setStrategyEnum(configuredStrategy);
stat.setPriorityOrder(priority);       // 从1开始
stat.setChannelId(entry.getChannelId());
stat.setAvgLatency(entry.getAvgLatency());   // BigDecimal, ms
stat.setChannelCost(entry.getRawCost());     // 原始加权成本（元/次）
stat.setCallCount(entry.getCallCount());
```

### Step 5: 全量替换表数据

```java
strategyStatisticsService.replaceAll(allResults);
```

事务内操作：
1. `DELETE FROM strategy_statistics`（清空全表）
2. 设置所有记录的 `createdAt`/`updatedAt` 为当前时间
3. `saveBatch(statsList, 500)`（批量插入，每批500条）

---

## 三、成本计算（ChannelCostCalculator）

### 多点采样加权成本

```
weightedCost = 0.25 × cost(轻量场景) + 0.50 × cost(中等场景) + 0.25 × cost(重度场景)
```

各品类采样参数：

| 品类 | 轻量 (25%) | 中等 (50%) | 重度 (25%) |
|------|-----------|-----------|-----------|
| TEXT | 入200+出200 tokens | 入1000+出1000 tokens | 入8000+出4000 tokens |
| EMBEDDING | 200 tokens | 1000 tokens | 8000 tokens |
| VOICE | 10秒 | 60秒 | 300秒 |
| VISION_IMAGE | 1张 512×512 | 1张 1024×1024 | 1张 1024×1024 HD |
| VISION_VIDEO | 3秒 720p | 5秒 720p | 10秒 1080p |

- 调用 `tieredBillingService.calculateCost(modelId, channelId, context)` 获取每种场景的实际成本
- 若某场景未配置定价（返回 null），则跳过该场景，按剩余有效权重重新归一化
- 若所有场景均未配置定价，返回 `null`

### 成本归一化（normalizeCosts）

```
costScore = (maxCost - cost) / (maxCost - minCost)
```

- 仅用于内部 `costScore` 计算（策略排序用）
- 写入数据库的 `channelCost` 是 **原始加权成本**（`rawCost`），不做归一化
- 所有成本相同 → 0.5
- 未配置定价（null）→ 0.5

---

## 四、数据流图

```
┌─────────────────┐     ┌──────────────────────┐     ┌───────────────────┐
│  channels 表     │     │  tiered_pricing 表    │     │  logs 表           │
│  (status=1)      │     │  (scope=0, status=1)  │     │  (近72h)           │
└────────┬─────────┘     └──────────┬───────────┘     └─────────┬─────────┘
         │                          │                           │
    Step 1│                    Step 2│                     Step 3│
         ▼                          ▼                           ▼
   enabledChannels          modelStrategyMap             logStats
   channelMap               modelCategoryMap             statsMap
                            modelsNeedingStats
                                         │
                                    Step 4a│◄──────────────────────┘
                                         ▼
                                  modelEntriesMap (有日志的条目)
                                         │
                                    Step 4b│
                                         ▼
                                  modelEntriesMap (补充无日志条目)
                                         │
                                    Step 4c│
                                         ▼
                              ┌──────────────────────┐
                              │  归一化: costScore    │ ← normalizeCosts()
                              │  归一化: latencyScore │ ← 置信度加权
                              │  计算:   smartScore   │ ← 0.4C + 0.4L + 0.2
                              │  排序:   按策略       │
                              └──────────┬───────────┘
                                         │
                                    Step 5│
                                         ▼
                              ┌──────────────────────┐
                              │ strategy_statistics   │
                              │ (全量替换)             │
                              └──────────────────────┘
```

---

## 五、输出表结构（strategy_statistics）

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | bigint AUTO_INCREMENT | 主键 |
| `model_id` | varchar(128) | 模型ID（取自 `tiered_pricing.model_id`） |
| `strategy_enum` | varchar(32) | 策略枚举: cost_first / latency_first / smart |
| `priority_order` | int | 优先级序号，从1开始，越小越优先 |
| `channel_id` | bigint | 渠道ID |
| `avg_latency` | decimal(12,2) | 平均响应耗时(ms)，来自日志统计 |
| `channel_cost` | decimal(18,6) | 平均实际成本(元/次)，多点采样加权值 |
| `call_count` | bigint | 统计周期内调用次数 |
| `created_at` | datetime | 创建时间 |
| `updated_at` | datetime | 更新时间 |

---

## 六、已知风险点与核查清单

### ⚠️ 风险1: modelName vs modelId 不一致

**位置**: Step 2 vs Step 4a

- `modelStrategyMap` 的 key 是 `modelName`（定价配置的显示名）
- `modelsNeedingStats` 存储的是 `modelId`（唯一标识）
- Step 4a 用 `stat.getModelName()`（日志中的模型名）去 `modelStrategyMap` 查找策略
- Step 4b 用 `modelId` 去 `modelEntriesMap` 查找已有条目

**问题**: 如果日志中的 `model_name` 与定价配置的 `model_name` 不一致（例如用户请求时用了别名），Step 4a 会匹配不到策略（走默认 smart），且 Step 4b 中 `modelEntriesMap.get(modelId)` 也可能匹配不上（因为 4a 的 key 是 `modelName`）。

**核查方法**: 对比 `logs.model_name` 与 `tiered_pricing.model_name` 是否完全一致。

### ⚠️ 风险2: SQL 中 `use_time` 单位问题

**位置**: Step 3 SQL

- 当前 SQL: `ROUND(AVG(use_time) * 1000) as avgLatency`
- `use_time` 字段原为整数秒存储，`* 1000` 换算为毫秒
- 若已将 `use_time` 改为毫秒存储（参见 `RelayNewController` 修改），则 `* 1000` 会导致结果放大1000倍
- **核查方法**: 确认 `logs.use_time` 当前存储单位，SQL 是否需要改为 `ROUND(AVG(use_time), 2)`

### ⚠️ 风险3: `replaceAll` 非原子操作

**位置**: Step 5

- `replaceAll` 在事务内先 `DELETE` 全表再 `INSERT`
- 在 DELETE 和 INSERT 完成之间，前端查询会看到空表
- 如果数据量大，INSERT 耗时较长，窗口期更长
- **建议**: 考虑双表切换或临时表方案

### ⚠️ 风险4: 日志统计窗口过长/过短

**当前值**: `STATS_WINDOW_HOURS = 72`（3天）

- 过长: 包含过时数据，无法反映渠道最新状态
- 过短: 调用量不足的模型可能没有数据
- **核查方法**: 根据实际调用频率调整，确保大部分活跃模型有数据覆盖

### ⚠️ 风险5: `channelSupportsModel` 的 `*` 通配符

**位置**: Step 4a 渠道模型匹配

```java
if (trimmed.equals(modelId) || "*".equals(trimmed))
```

- 渠道配置 `models="*"` 表示支持所有模型
- 此时 Step 4b 也会为该模型的所有 `*` 渠道生成默认条目
- **核查**: 确认 `*` 渠道是否应该参与所有模型的统计

### ⚠️ 风险6: 成本为 null 时的处理

**位置**: Step 4c 成本归一化

- 未配置定价的渠道 `rawCost = null`
- 归一化时 null 被当作 `BigDecimal.ZERO` 处理
- 这会导致未配置定价的渠道被视为"零成本"，获得最高成本分
- **但**: 写入数据库的 `channelCost` 是 `rawCost`（null），前端显示为 `-`
- **核查**: 确认未配置定价的渠道是否应该在排序中被 penalized

### ⚠️ 风险7: 置信度因子中 `maxCallCount = 0` 的除零保护

**位置**: Step 4c 延迟归一化

```java
BigDecimal confidence = BigDecimal.valueOf(entry.getCallCount())
    .divide(BigDecimal.valueOf(maxCallCount), 4, RoundingMode.HALF_UP);
```

- 如果 `maxCallCount = 0`（所有渠道都无日志数据），会触发 `ArithmeticException: Division by zero`
- 但外层有 `if (!entry.isHasLogData())` 保护，无日志渠道不会进入此分支
- **核查**: 确认是否存在 `hasLogData=true` 但 `callCount=0` 的边界情况

### ⚠️ 风险8: `statsMap` 构建后未被使用

**位置**: Step 3 末尾构建了 `statsMap`，但 Step 4a 直接迭代 `logStats` 而非通过 `statsMap` 查找

- `statsMap` 成为死代码
- **建议**: 移除 `statsMap` 的构建，减少混淆

---

## 七、常量配置一览

| 常量 | 值 | 说明 |
|------|-----|------|
| `STATS_WINDOW_HOURS` | 72 | 日志统计时间窗口（小时） |
| `COST_WEIGHT` | 0.4 | Smart 综合分中成本权重 |
| `LATENCY_WEIGHT` | 0.4 | Smart 综合分中延迟权重 |
| `BASE_SCORE` | 0.2 | Smart 综合分固定基础分 |
| `NO_LOG_LATENCY_SCORE` | 0.5 | 无日志渠道/低置信度的延迟中性分 |
| `DEFAULT_COST_SCORE` | 0.5 | 无法归一化时的默认成本分 |
| `DEFAULT_STRATEGY` | "smart" | 未配置策略时的默认策略 |

---

## 八、依赖关系

```
StrategyStatisticsScheduler
├── IChannelService.getEnabledChannels()
├── TieredPricingMapper.selectList()
├── LogMapper.selectChannelModelStats()
├── ChannelCostCalculator.calculateWeightedCost()
│   └── ITieredBillingService.calculateCost()
├── ChannelCostCalculator.normalizeCosts()  (static)
└── IStrategyStatisticsService.replaceAll()
    └── StrategyStatisticsMapper.delete() + saveBatch()
```
