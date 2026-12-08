<template>
  <div>
    <!-- 加载骨架屏 -->
    <div v-if="loading" class="space-y-3">
      <div v-for="i in 8" :key="'sk'+i" class="h-16 bg-gray-100 dark:bg-gray-700 rounded animate-pulse" />
    </div>

    <!-- 空状态 -->
    <div v-else-if="records.length === 0" class="py-16 text-center">
      <el-empty :description="'暂未找到匹配的模型'" />
    </div>

    <!-- 表格 -->
    <el-table
      v-else
      :data="records"
      style="width: 100%"
      border
      stripe
      v-loading="loading"
      :row-class-name="getRowClass"
      @row-click="handleRowClick"
    >
      <!-- 模型基本信息 -->
      <el-table-column type="expand" width="40">
        <template #default="{ row }">
          <div class="px-6 py-4 bg-gray-50 dark:bg-gray-800/50">
            <div class="grid grid-cols-2 gap-6">
              <!-- 官方定价详情 -->
              <div>
                <div class="font-semibold text-sm text-gray-600 dark:text-gray-300 mb-2 flex items-center gap-2">
                  <el-icon><Document /></el-icon>
                  官方参考定价
                  <el-tag v-if="row.linkedExplicitly" size="small" type="success" effect="plain">已关联</el-tag>
                  <el-tag v-else size="small" type="info" effect="plain">自动匹配</el-tag>
                </div>
                <template v-if="row.official">
                  <div class="mb-1 text-xs text-gray-500 dark:text-gray-400">
                    定价模式：{{ translatePricingMode(row.official?.pricingMode) }}，
                    计费模式：{{ translateBillingMode(row.official?.billingMode) }}
                  </div>
                  <div class="mb-2">
                    <span class="text-xs font-semibold text-gray-600 dark:text-gray-400">阶梯明细：</span>
                    <div class="flex flex-wrap gap-1 mt-1">
                      <span
                        v-for="(t, idx) in displayTiersOf(row.official)"
                        :key="'oe-t-'+idx"
                        class="inline-flex items-center gap-1 text-xs px-2 py-0.5 bg-white dark:bg-gray-700 border border-gray-200 dark:border-gray-600 rounded"
                      >
                        <span class="text-gray-500">{{ t.label }}</span>
                        <span class="font-medium text-gray-800 dark:text-gray-200">{{ t.price }}</span>
                        <span v-if="t.cacheReadPrice" class="text-[10px] text-blue-500">
                        缓存读 {{ t.cacheReadPrice }}
                        </span>
                      </span>
                    </div>
                  </div>
                  <div v-if="(row.official?.rateRules?.length ?? 0) > 0" class="mt-2">
                    <span class="text-xs font-semibold text-gray-600 dark:text-gray-400">费率规则：</span>
                    <div class="flex flex-wrap gap-1 mt-1">
                      <span
                        v-for="(r, idx) in displayRulesOf(row.official)"
                        :key="'oe-r-'+idx"
                        class="text-xs px-2 py-0.5 bg-orange-50 dark:bg-orange-900/20 border border-orange-200 dark:border-orange-800 rounded"
                      >
                        {{ r.label }}
                        <span v-if="r.multiplier" class="font-medium text-orange-600 dark:text-orange-400">
                          ×{{ r.multiplier }}
                        </span>
                      </span>
                    </div>
                  </div>
                </template>
                <div v-else class="text-xs text-gray-400">无官方定价数据</div>
              </div>

              <!-- 平台定价详情 -->
              <div>
                <div class="font-semibold text-sm text-gray-600 dark:text-gray-300 mb-2 flex items-center gap-2">
                  <el-icon><Platform /></el-icon>
                  平台定价
                  <el-tag size="small" :type="Number(row.pricingStatus) === 1 ? 'success' : 'info'" effect="plain">
                    {{ Number(row.pricingStatus) === 1 ? '启用' : '停用' }}
                  </el-tag>
                </div>
                <div class="mb-1 text-xs text-gray-500 dark:text-gray-400">
                  定价模式：{{ translatePricingMode(row.pricingMode) }}，
                  计费模式：{{ translateBillingMode(row.billingMode) }}
                </div>
                <div class="mb-2">
                  <span class="text-xs font-semibold text-gray-600 dark:text-gray-400">阶梯明细：</span>
                  <div class="flex flex-wrap gap-1 mt-1">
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
                  </div>
                </div>
                <div v-if="(row.rateRules?.length ?? 0) > 0" class="mt-2">
                  <span class="text-xs font-semibold text-gray-600 dark:text-gray-400">费率规则：</span>
                  <div class="flex flex-wrap gap-1 mt-1">
                    <span
                      v-for="(r, idx) in displayRulesOf(row)"
                      :key="'pl-r-'+idx"
                      class="text-xs px-2 py-0.5 bg-blue-50 dark:bg-blue-900/20 border border-blue-200 dark:border-blue-800 rounded"
                    >
                      {{ r.label }}
                      <span v-if="r.multiplier" class="font-medium text-blue-600 dark:text-blue-400">
                        ×{{ r.multiplier }}
                      </span>
                    </span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 底部差异提示 -->
            <div v-if="row.official" class="mt-4 pt-3 border-t border-gray-200 dark:border-gray-600 flex items-center gap-4">
              <span class="text-xs text-gray-500">平台 vs 官方差异：</span>
              <div class="flex flex-wrap gap-1">
                <template v-for="d in diffTagsOf(row)" :key="d.label">
                  <el-tag size="small" :type="d.type" effect="plain">{{ d.label }}</el-tag>
                </template>
              </div>
              <el-button type="primary" size="small" link @click.stop="handleDetail(row)">
                查看详情
              </el-button>
            </div>
          </div>
        </template>
      </el-table-column>

      <!-- 模型名称 -->
      <el-table-column :label="'模型'" min-width="200">
        <template #default="{ row }">
          <div class="flex items-center gap-2">
            <img
              v-if="row.modelIcon && !logoErrors[row.id]"
              :src="row.modelIcon"
              :alt="row.modelName"
              class="w-8 h-8 rounded-lg object-cover shrink-0"
              @error="() => { logoErrors[row.id] = true }"
            />
            <div v-else class="w-8 h-8 rounded-lg bg-gradient-to-br from-indigo-400 to-violet-500 flex items-center justify-center text-white font-bold text-sm shrink-0">
              {{ (row.modelName ?? 'M').charAt(0).toUpperCase() }}
            </div>
            <div class="min-w-0">
              <div class="font-semibold text-sm text-gray-900 dark:text-white truncate" :title="row.modelName">
                {{ row.modelName }}
              </div>
              <div class="text-xs text-gray-400 truncate font-mono max-w-[160px]" :title="row.modelId">
                {{ row.modelId }}
              </div>
            </div>
          </div>
        </template>
      </el-table-column>

      <!-- 品类 -->
      <el-table-column :label="'品类'" width="80" align="center">
        <template #default="{ row }">
          <el-tag size="small" :type="categoryTagType(row.modelCategory)" effect="plain">
            {{ categoryLabel(row.modelCategory) }}
          </el-tag>
        </template>
      </el-table-column>

      <!-- 官方定价（汇总） -->
      <el-table-column :label="'官方参考定价'" min-width="200">
        <template #default="{ row }">
          <template v-if="row.official">
            <div class="flex flex-col gap-0.5">
              <template v-for="(t, idx) in displayTiersOf(row.official).slice(0, 2)" :key="'ot-'+idx">
                <div class="flex items-center gap-1 text-xs">
                  <span class="text-gray-500">{{ t.label }}</span>
                  <span class="font-medium text-gray-800 dark:text-gray-200">{{ t.price }}
                  </span>
                  <span v-if="t.cacheReadPrice" class="text-[10px] text-blue-500">
                  缓存读 {{ t.cacheReadPrice }}
                  </span>
                </div>
              </template>
              <div v-if="(row.official?.tiers?.length ?? 0) > 2" class="text-[11px] text-gray-400">
                +{{ (row.official?.tiers?.length ?? 0) - 2 }} 条
              </div>
              <div v-if="(row.official?.rateRules?.length ?? 0) > 0" class="text-[11px] text-orange-500 mt-0.5">
                含 {{ row.official.rateRules?.length }} 条费率规则
              </div>
            </div>
          </template>
          <span v-else class="text-xs text-gray-400">—</span>
        </template>
      </el-table-column>

      <!-- 官方费率规则（汇总） -->
      <el-table-column :label="'官方费率规则'" min-width="160">
        <template #default="{ row }">
          <template v-if="row.official && (row.official?.rateRules?.length ?? 0) > 0">
            <div class="flex flex-col gap-0.5">
              <span
                v-for="(r, idx) in displayRulesOf(row.official).slice(0, 2)"
                :key="'or-'+idx"
                class="text-xs text-orange-600 dark:text-orange-400"
              >
                {{ r.label }}<span v-if="r.multiplier"> ×{{ r.multiplier }}</span>
              </span>
              <div v-if="(row.official?.rateRules?.length ?? 0) > 2" class="text-[11px] text-gray-400">
                +{{ (row.official?.rateRules?.length ?? 0) - 2 }} 条
              </div>
            </div>
          </template>
          <span v-else class="text-xs text-gray-400">—</span>
        </template>
      </el-table-column>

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

      <!-- 平台费率规则（汇总） -->
      <el-table-column :label="'平台费率规则'" min-width="160">
        <template #default="{ row }">
          <template v-if="(row.rateRules?.length ?? 0) > 0">
            <div class="flex flex-col gap-0.5">
              <span
                v-for="(r, idx) in displayRulesOf(row).slice(0, 2)"
                :key="'pr-'+idx"
                class="text-xs text-blue-600 dark:text-blue-400"
              >
                {{ r.label }}<span v-if="r.multiplier"> ×{{ r.multiplier }}</span>
              </span>
              <div v-if="(row.rateRules?.length ?? 0) > 2" class="text-[11px] text-gray-400">
                +{{ (row.rateRules?.length ?? 0) - 2 }} 条
              </div>
            </div>
          </template>
          <span v-else class="text-xs text-gray-400">—</span>
        </template>
      </el-table-column>

      <!-- 关联状态 -->
      <el-table-column :label="'关联状态'" width="90" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.linkedExplicitly" type="success" size="small">已关联</el-tag>
          <el-tag v-else-if="row.official" type="info" size="small">已匹配</el-tag>
          <span v-else class="text-xs text-gray-400">—</span>
        </template>
      </el-table-column>

      <!-- 操作 -->
      <el-table-column :label="'操作'" width="80" align="center">
        <template #default="{ row }">
          <el-button type="primary" size="small" link @click.stop="handleDetail(row)">
            {{ '详情' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="mt-4 flex justify-end">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="currentSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        background
        small
        @size-change="(s) => $emit('page-change', { pageNum: 1, pageSize: s })"
        @current-change="(p) => $emit('page-change', { pageNum: p, pageSize: currentSize })"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive } from 'vue';
import { Document, Platform } from '@element-plus/icons-vue';
import type { PlazaCardModel } from '../types';

const props = withDefaults(defineProps<{
  records: PlazaCardModel[];
  loading: boolean;
  total: number;
  pageNum: number;
  pageSize: number;
}>(), { loading: false });

const emit = defineEmits<{
  (e: 'card-click', m: PlazaCardModel): void;
  (e: 'page-change', p: { pageNum: number; pageSize: number }): void;
  (e: 'clear-filters'): void;
}>();

const currentPage = computed({ get: () => props.pageNum, set: () => {} });
const currentSize = computed({ get: () => props.pageSize, set: () => {} });

const logoErrors = reactive<Record<number, boolean>>({});

function fmtNum(n: number, decimals = 4): string {
  return n.toFixed(decimals).replace(/\.?0+$/, '');
}

function translateIoType(raw: string | null | undefined): string {
  if (!raw) return '-';
  const map: Record<string, string> = {
    text_input: '输入价', text_output: '输出价',
    image_input: '图片输入', image_output: '图片输出',
    video_input: '视频输入', video_output: '视频输出',
    audio_input: '音频输入', audio_output: '音频输出',
    embedding_input: '嵌入输入', embedding_output: '嵌入输出',
  };
  return map[raw] ?? raw.replace(/_/g, ' ');
}

function translatePricingMode(mode?: string): string {
  const map: Record<string, string> = { single: '单一价', tiered: '阶梯价', per_call: '按次计费' };
  return map[mode ?? ''] ?? mode ?? '-';
}

function translateBillingMode(mode?: string): string {
  const map: Record<string, string> = { progressive: '分段累进', flat: '全额阶梯' };
  return map[mode ?? ''] ?? mode ?? '-';
}

function categoryLabel(cat?: string): string {
  const map: Record<string, string> = { text: '文本', vision: '视觉', voice: '语音', embedding: '嵌入' };
  return map[cat ?? ''] ?? '-';
}

function categoryTagType(cat?: string): 'info' | 'warning' | 'success' | 'danger' {
  const map: Record<string, 'info' | 'warning' | 'success' | 'danger'> = {
    text: 'info', vision: 'warning', voice: 'success', embedding: 'danger',
  };
  return map[cat ?? ''] ?? 'info';
}

interface TierDisplay {
  label: string;
  price: string;
  cacheReadPrice?: string;
  diffTag?: string;
  diffType?: 'success' | 'danger' | 'warning';
}

function firstTierUnitPrice(tiers: PlazaCardModel['tiers'], tierType: string): number | null {
  const found = (tiers ?? []).find(t => (t.tierType ?? '') === tierType);
  return found?.unitPrice ?? null;
}

function calcDiff(platform: number | null, official: number | null): { diffText: string; diffType: 'success' | 'warning' | 'danger' } | null {
  if (platform == null || official == null || official === 0) return null;
  const pct = ((platform - official) / official) * 100;
  if (Math.abs(pct) < 0.01) return { diffText: '一致', diffType: 'success' };
  const sign = pct > 0 ? '+' : '';
  return { diffText: `${sign}${pct.toFixed(1)}%`, diffType: pct > 0 ? 'danger' : 'success' };
}

function displayTiersOf(m: PlazaCardModel | null | undefined): TierDisplay[] {
  if (!m) return [];
  // 按次计费显示 perCallPrice
  if (m.pricingMode === 'per_call') {
    if (m.perCallPrice == null) return [];
    return [{
      label: '按次单价',
      price: `¥${fmtNum(m.perCallPrice)}/次`,
    }];
  }
  const tiers = m.tiers ?? [];
  // 计价单位不同时不计算价格差异
  const unitSame = m.pricingMode === m.official?.pricingMode;
  const seen = new Set<string>();
  const result: TierDisplay[] = [];
  for (const t of tiers) {
    const tt = t.tierType ?? '';
    if (!tt || seen.has(tt)) continue;
    seen.add(tt);
    const diff = unitSame ? calcDiff(t.unitPrice ?? null, firstTierUnitPrice(m.official?.tiers, tt)) : null;
    result.push({
      label: translateIoType(tt),
      price: `¥${fmtNum(t.unitPrice ?? 0)}/M`,
      cacheReadPrice: t.cacheReadPrice != null ? `¥${fmtNum(t.cacheReadPrice)}/M` : undefined,
      diffTag: diff?.diffText,
      diffType: diff?.diffType,
    });
  }
  return result;
}

interface RuleDisplay {
  label: string;
  multiplier?: string;
}

function ruleTypeLabel(rt?: string): string {
  console.log(rt)
  const map: Record<string, string> = {
    time_slot: '时段', date_priority: '特殊日期', date_regular: '常规日期',
  };
  return map[rt ?? ''] ?? rt ?? '费率';
}

function displayRulesOf(m: PlazaCardModel | null | undefined): RuleDisplay[] {
  if (!m) return [];
  return (m.rateRules ?? []).map(r => ({
    label: ruleTypeLabel(r.ruleType),
    multiplier: r.rateMultiplier != null ? `${fmtNum(r.rateMultiplier)}` : undefined,
  }));
}

interface DiffTag { label: string; type: 'success' | 'warning' | 'danger' | 'info' }

function diffTagsOf(row: PlazaCardModel): DiffTag[] {
  if (!row.official) return [];
  const tags: DiffTag[] = [];
  // 主表差异
  if (row.pricingMode !== row.official.pricingMode) {
    tags.push({ label: '计价单位不同', type: 'warning' });
    // 计价单位不同时，不显示价格差异比较
    return tags.slice(0, 6);
  }
  if (row.billingMode !== row.official.billingMode) tags.push({ label: '计费模式不同', type: 'warning' });
  // tier 差异
  const ptTiers = new Set((row.tiers ?? []).map(t => t.tierType));
  const otTiers = new Set((row.official?.tiers ?? []).map(t => t.tierType));
  const onlyP = [...ptTiers].filter(t => !otTiers.has(t));
  const onlyO = [...otTiers].filter(t => !ptTiers.has(t));
  if (onlyP.length > 0) tags.push({ label: `平台多${onlyP.length}档`, type: 'info' });
  if (onlyO.length > 0) tags.push({ label: `官方多${onlyO.length}档`, type: 'info' });
  // tier 价格差异
  for (const [tt, pu] of (row.tiers ?? []).map(t => [t.tierType, t.unitPrice] as [string, number])) {
    const ou = (row.official?.tiers ?? []).find(t => t.tierType === tt)?.unitPrice;
    if (ou != null && pu != null) {
      const pct = ((pu - ou) / ou) * 100;
      if (Math.abs(pct) >= 0.1) {
        const sign = pct > 0 ? '+' : '';
        tags.push({ label: `${translateIoType(tt)}${sign}${pct.toFixed(1)}%`, type: pct > 0 ? 'danger' : 'success' });
      }
    }
  }
  // rate rule 差异
  const pRuleCount = (row.rateRules?.length ?? 0);
  const oRuleCount = (row.official?.rateRules?.length ?? 0);
  if (pRuleCount !== oRuleCount) {
    tags.push({ label: `费率规则${pRuleCount}vs${oRuleCount}`, type: 'warning' });
  }
  return tags.slice(0, 6);
}

function getRowClass({ row }: { row: PlazaCardModel }) {
  if (row.linkedExplicitly) return 'linked-row';
  if (row.official) return 'matched-row';
  return '';
}

function handleRowClick(row: PlazaCardModel) {
  emit('card-click', row);
}

function handleDetail(row: PlazaCardModel) {
  emit('card-click', row);
}
</script>

<style scoped>
:deep(.linked-row) { background-color: #f0f9eb !important; }
:deep(.matched-row) { background-color: #fafafa !important; }
:deep(.el-table .expanded) .el-table__indent { padding-left: 8px; }
:deep(.el-table__body-wrapper tr) { cursor: pointer; transition: background-color 0.15s; }
:deep(.el-table__body-wrapper tr:hover > td) { background-color: var(--el-table-tr-bg-color) !important; }
</style>
