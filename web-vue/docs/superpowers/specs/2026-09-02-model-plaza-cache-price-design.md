# 模型广场缓存读取价显示设计方案

**日期：** 2026-09-02
**状态：** 已批准

## 需求背景

1. 模型广场的输入侧价格需要显示缓存读取价(元/MToken)，不仅在列表显示，还要在详情中显示
2. 官方模型定价按量，平台按次数，没有比较价值，显示即可

## 设计决策

| 决策项 | 选择 | 说明 |
|--------|------|------|
| 缓存读取价显示方式 | 选项 A | 在阶梯明细中增加缓存读取价列 |
| 计价单位不同处理 | 选项 B | 在差异说明中标注"计价单位不同" |
| 调整范围 | 选项 C | 列表页和详情页都调整 |

## 详细设计

### 1. 列表页调整 (`PlazaModelTable.vue`)

#### 1.1 平台阶梯明细（expand 展开行）

在第 91-98 行的平台阶梯明细显示中，增加缓存读取价：

```vue
<span
  v-for="(t, idx) in displayTiersOf(row)"
  :key="'pl-t-'+idx"
  class="inline-flex items-center gap-1 text-xs px-2 py-0.5 bg-white dark:bg-gray-700 border border-gray-200 dark:border-gray-600 rounded"
>
  <span class="text-gray-500">{{ t.label }}</span>
  <span class="font-medium text-gray-800 dark:text-gray-200">{{ t.price }}</span>
  <!-- 新增：缓存读取价 -->
  <span v-if="t.cacheReadPrice" class="ml-1 text-[10px] text-blue-500">
    缓存读 {{ t.cacheReadPrice }}
  </span>
  <el-tag v-if="t.diffTag" size="small" :type="t.diffType" effect="plain" class="ml-1">{{ t.diffTag }}</el-tag>
</span>
```

#### 1.2 TierDisplay 接口扩展

在第 354-359 行扩展 TierDisplay 接口：

```typescript
interface TierDisplay {
  label: string;
  price: string;
  cacheReadPrice?: string;  // 新增
  diffTag?: string;
  diffType?: 'success' | 'danger' | 'warning';
}
```

#### 1.3 displayTiersOf 函数修改

在第 374-392 行修改 `displayTiersOf` 函数，增加缓存读取价提取：

```typescript
function displayTiersOf(m: PlazaCardModel | null | undefined): TierDisplay[] {
  if (!m) return [];
  const tiers = m.tiers ?? [];
  const seen = new Set<string>();
  const result: TierDisplay[] = [];
  for (const t of tiers) {
    const tt = t.tierType ?? '';
    if (!tt || seen.has(tt)) continue;
    seen.add(tt);
    const diff = calcDiff(t.unitPrice ?? null, firstTierUnitPrice(m.official?.tiers ?? null, tt));
    result.push({
      label: translateIoType(tt),
      price: `¥${fmtNum(t.unitPrice ?? 0)}/M`,
      cacheReadPrice: t.cacheReadPrice != null ? `¥${fmtNum(t.cacheReadPrice)}/M` : undefined,  // 新增
      diffTag: diff?.diffText,
      diffType: diff?.diffType,
    });
  }
  return result;
}
```

#### 1.4 差异比较逻辑修改

在 `diffTagsOf` 函数（第 417-448 行）中修改定价模式差异处理：

```typescript
function diffTagsOf(row: PlazaCardModel): DiffTag[] {
  if (!row.official) return [];
  const tags: DiffTag[] = [];
  // 主表差异
  if (row.pricingMode !== row.official.pricingMode) {
    tags.push({ label: '计价单位不同', type: 'warning' });
  } else {
    // 仅在计价单位相同时显示价格差异
    // ... 现有的价格差异逻辑
  }
  // ... 其他逻辑
}
```

### 2. 详情页调整 (`PlazaModelDetailDrawer.vue`)

#### 2.1 阶梯定价表格增加列

在第 146-157 行的阶梯定价表格中增加缓存读取价列：

```vue
<el-table :data="tierGroups[tierType]" size="small" border stripe>
  <el-table-column :label="'区间'" width="180">
    <template #default="{ row }">
      {{ fmtTokensRange(row.minTokens, row.maxTokens) }}
    </template>
  </el-table-column>
  <!-- 新增：缓存读取价列 -->
  <el-table-column :label="'缓存读取价(元/MToken)'" width="150">
    <template #default="{ row }">
      {{ row.cacheReadPrice != null ? '¥' + fmtNum(row.cacheReadPrice, 4) : '-' }}
    </template>
  </el-table-column>
  <el-table-column :label="'单价 / M Token'">
    <template #default="{ row }">
      ¥{{ fmtNum((row.unitPrice ?? 0) , 4) }}
    </template>
  </el-table-column>
</el-table>
```

### 3. 官方对比页签调整

在 `compareTierRows` 计算属性中，同样需要增加缓存读取价的显示逻辑。

## 涉及文件

| 文件 | 修改类型 |
|------|----------|
| `src/features/model-plaza/components/PlazaModelTable.vue` | 修改 |
| `src/features/model-plaza/components/PlazaModelDetailDrawer.vue` | 修改 |

## 测试要点

1. 验证列表页 expand 展开行显示缓存读取价
2. 验证列表页汇总列显示缓存读取价
3. 验证详情页阶梯定价标签页显示缓存读取价
4. 验证计价单位不同时显示"计价单位不同"标签
