# 模型广场缓存读取价显示实现计划

> **面向 AI 代理的工作者：** 必需子技能：使用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 逐任务实现此计划。步骤使用复选框（`- [ ]`）语法来跟踪进度。

**目标：** 在模型广场的列表页和详情页中显示缓存读取价(元/MToken)，并对计价单位不同的情况进行标注

**架构：** 修改 PlazaModelTable.vue 和 PlazaModelDetailDrawer.vue 两个组件，在阶梯明细显示中增加缓存读取价列，并在计价单位不同时显示"计价单位不同"标签

**技术栈：** Vue 3 + TypeScript + Element Plus

---

## 文件列表

| 文件 | 修改类型 | 职责 |
|------|----------|------|
| `src/features/model-plaza/components/PlazaModelTable.vue` | 修改 | 列表页阶梯明细增加缓存读取价显示，修改差异比较逻辑 |
| `src/features/model-plaza/components/PlazaModelDetailDrawer.vue` | 修改 | 详情页阶梯定价表格增加缓存读取价列 |

---

## 任务 1：修改列表页阶梯明细显示

**文件：**
- 修改：`src/features/model-plaza/components/PlazaModelTable.vue`

- [ ] **步骤 1：扩展 TierDisplay 接口**

在第 354-359 行找到 TierDisplay 接口，修改为：

```typescript
interface TierDisplay {
  label: string;
  price: string;
  cacheReadPrice?: string;
  diffTag?: string;
  diffType?: 'success' | 'danger' | 'warning';
}
```

- [ ] **步骤 2：修改 displayTiersOf 函数**

在第 374-392 行找到 `displayTiersOf` 函数，修改返回对象部分：

在第 384-389 行的返回对象中增加 cacheReadPrice：

```typescript
result.push({
  label: translateIoType(tt),
  price: `¥${fmtNum(t.unitPrice ?? 0)}/M`,
  cacheReadPrice: t.cacheReadPrice != null ? `¥${fmtNum(t.cacheReadPrice)}/M` : undefined,
  diffTag: diff?.diffText,
  diffType: diff?.diffType,
});
```

- [ ] **步骤 3：修改平台阶梯明细模板（expand 展开行）**

在第 91-98 行找到平台阶梯明细显示代码，修改为：

```vue
<span
  v-for="(t, idx) in displayTiersOf(row)"
  :key="'pl-t-'+idx"
  class="inline-flex items-center gap-1 text-xs px-2 py-0.5 bg-white dark:bg-gray-700 border border-gray-200 dark:border-gray-600 rounded"
>
  <span class="text-gray-500">{{ t.label }}</span>
  <span class="font-medium text-gray-800 dark:text-gray-200">{{ t.price }}</span>
  <span v-if="t.cacheReadPrice" class="ml-1 text-[10px] text-blue-500">
    ({{ t.cacheReadPrice }})
  </span>
  <el-tag v-if="t.diffTag" size="small" :type="t.diffType" effect="plain" class="ml-1">{{ t.diffTag }}</el-tag>
</span>
```

- [ ] **步骤 4：修改平台阶梯明细汇总列**

在第 215-233 行找到"平台定价"汇总列，修改为：

```vue
<!-- 平台定价（汇总） -->
<el-table-column :label="'平台定价'" min-width="240">
  <template #default="{ row }">
    <div class="flex flex-col gap-0.5">
      <template v-for="(t, idx) in displayTiersOf(row).slice(0, 2)" :key="'pt-'+idx">
        <div class="flex items-center gap-1 text-xs">
          <span class="text-gray-500">{{ t.label }}</span>
          <span class="font-medium text-gray-800 dark:text-gray-200">{{ t.price }}</span>
          <span v-if="t.cacheReadPrice" class="text-[10px] text-blue-500">
            缓存读 {{ t.cacheReadPrice }}
          </span>
          <el-tag v-if="t.diffTag" size="small" :type="t.diffType" effect="plain">{{ t.diffTag }}</el-tag>
        </div>
      </template>
      <div v-if="(row.tiers?.length ?? 0) > 2" class="text-[11px] text-gray-400">
        +{{ (row.tiers?.length ?? 0) - 2 }} 条
      </div>
      <div v-if="(row.rateRules?.length ?? 0) > 0" class="text-[11px] text-blue-500 mt-0.5">
        含 {{ row.rateRules?.length }} 条费率规则
      </div>
    </div>
  </template>
</el-table-column>
```

- [ ] **步骤 5：修改 diffTagsOf 函数**

在第 417-448 行找到 `diffTagsOf` 函数，修改定价模式差异处理：

将第 421-422 行的：
```typescript
if (row.pricingMode !== row.official.pricingMode) tags.push({ label: '定价模式不同', type: 'warning' });
```

修改为：
```typescript
if (row.pricingMode !== row.official.pricingMode) tags.push({ label: '计价单位不同', type: 'warning' });
```

- [ ] **步骤 6：验证修改**

运行开发服务器，检查列表页：
1. 展开任意模型行，验证平台阶梯明细显示缓存读取价
2. 验证汇总列显示缓存读取价
3. 如有计价单位不同的模型，验证显示"计价单位不同"标签

---

## 任务 2：修改详情页阶梯定价显示

**文件：**
- 修改：`src/features/model-plaza/components/PlazaModelDetailDrawer.vue`

- [ ] **步骤 1：在阶梯定价表格中增加缓存读取价列**

在第 146-157 行找到阶梯定价表格，修改为：

```vue
<el-table :data="tierGroups[tierType]" size="small" border stripe>
  <el-table-column :label="'区间'" width="180">
    <template #default="{ row }">
      {{ fmtTokensRange(row.minTokens, row.maxTokens) }}
    </template>
  </el-table-column>
  <el-table-column :label="'缓存读取价(元/MToken)'" width="160">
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

- [ ] **步骤 2：在阶梯单价对比表格中增加缓存读取价**

在第 100-117 行找到"阶梯单价对比"表格，需要确认是否也需要显示缓存读取价。如果需要，在平台单价列后增加缓存读取价对比列。

- [ ] **步骤 3：验证修改**

运行开发服务器，检查详情页：
1. 打开任意模型详情
2. 切换到"阶梯定价"标签页
3. 验证表格显示"缓存读取价(元/MToken)"列

---

## 验证检查清单

- [ ] 列表页 expand 展开行显示缓存读取价
- [ ] 列表页汇总列显示缓存读取价
- [ ] 详情页阶梯定价标签页显示缓存读取价
- [ ] 计价单位不同时显示"计价单位不同"标签（而非"定价模式不同"）
- [ ] 无 TypeScript 编译错误
- [ ] 无 console.error 或 console.warn
