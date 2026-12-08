<template>
  <div class="compare-container" v-loading="loading">
    <div class="compare-header">
      <div class="header-title">
        <div class="title-main">{{ '阶梯定价价格对比 - 全局阶梯 ↔ 渠道阶梯' }}</div>
        <div class="title-sub">{{ '通过 model_id 关联全局阶梯与每个渠道阶梯的配置，快速对账、发现差异、一键同步' }}</div>
      </div>
      <div class="header-close">
        <el-button :icon="Close" circle @click="handleClose" />
      </div>
    </div>

    <div class="compare-filter">
      <el-form inline @submit.prevent="handleSearch">
        <el-form-item :label="'选择渠道'">
          <el-select
            v-model="form.channelIds"
            multiple
            filterable
            collapse-tags-tooltip
            :placeholder="'选择渠道'"
            class="!w-72"
          >
            <el-option
              v-for="ch in channelOptions"
              :key="ch.id"
              :label="ch.name"
              :value="Number(ch.id)"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="'模型品类'">
          <el-input
            v-model="form.modelCategory"
            :placeholder="'模型品类'"
            clearable
            class="!w-44"
          />
        </el-form-item>
        <el-form-item :label="'定价模式'">
          <el-input
            v-model="form.pricingMode"
            :placeholder="'定价模式'"
            clearable
            class="!w-40"
          />
        </el-form-item>
        <el-form-item :label="'关键词（model_id / model_name）'">
          <el-input
            v-model="form.keyword"
            :placeholder="'关键词（model_id / model_name）'"
            clearable
            class="!w-48"
          />
        </el-form-item>
        <el-form-item :label="'对比状态（多选）'">
          <el-select
            v-model="form.statusList"
            multiple
            collapse-tags-tooltip
            :placeholder="'对比状态（多选）'"
            class="!w-72"
          >
            <el-option
              v-for="key in diffStatusKeys"
              :key="key"
              :label="DIFF_STATUS_LABELS[key] || key"
              :value="key"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="form.priceMoreThanGlobal">
            {{ '仅看渠道比全局贵' }}
          </el-checkbox>
          <el-checkbox v-model="form.priceLessThanGlobal" class="ml-2">
            {{ '仅看渠道比全局便宜' }}
          </el-checkbox>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            {{ '搜索' }}
          </el-button>
          <el-button @click="handleReset">{{ '重置' }}</el-button>
          <el-button @click="handleExportCsv">{{ '导出 CSV' }}</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="compare-stat-capsules">
      <div class="capsules-left">
        <el-tag
          size="large"
          effect="plain"
          type="info"
          :round="true"
          class="stat-capsule"
          :class="{ active: !form.statusList?.length }"
          @click="selectCapsule(null)"
        >
          {{ '总匹配行' }}: <b>{{ summary?.totalRows ?? 0 }}</b>
        </el-tag>
        <el-tag
          size="large"
          effect="light"
          type="success"
          :round="true"
          class="stat-capsule"
          :class="{ active: form.statusList?.includes('IDENTICAL') }"
          @click="selectCapsule('IDENTICAL')"
        >
          {{ '✅ 完全一致' }}: <b>{{ summary?.identical ?? 0 }}</b>
        </el-tag>
        <el-tag
          size="large"
          effect="light"
          type="warning"
          :round="true"
          class="stat-capsule"
          :class="{ active: form.statusList?.includes('PARTIAL_DIFF') }"
          @click="selectCapsule('PARTIAL_DIFF')"
        >
          {{ '🟡 部分差异' }}: <b>{{ summary?.partialDiff ?? 0 }}</b>
        </el-tag>
        <el-tag
          size="large"
          effect="light"
          type="danger"
          :round="true"
          class="stat-capsule"
          :class="{ active: form.statusList?.includes('CHANNEL_MISSING') }"
          @click="selectCapsule('CHANNEL_MISSING')"
        >
          {{ '🔴 渠道缺失' }}: <b>{{ summary?.channelMissing ?? 0 }}</b>
        </el-tag>
        <el-tag
          size="large"
          effect="light"
          type="primary"
          :round="true"
          class="stat-capsule"
          :class="{ active: form.statusList?.includes('CHANNEL_PRIVATE') }"
          @click="selectCapsule('CHANNEL_PRIVATE')"
        >
          {{ '🔵 渠道私有' }}: <b>{{ summary?.channelPrivate ?? 0 }}</b>
        </el-tag>
        <el-tag
          size="large"
          effect="light"
          type="info"
          :round="true"
          class="stat-capsule"
          :class="{ active: form.statusList?.includes('GLOBAL_MISSING') }"
          @click="selectCapsule('GLOBAL_MISSING')"
        >
          {{ '❌ 全局缺失' }}: <b>{{ summary?.globalMissing ?? 0 }}</b>
        </el-tag>
      </div>
      <div class="capsules-right">
        <span class="stat-tiny">
          {{ '全局阶梯基准' }}: <b>{{ summary?.globalBenchmarkCount ?? 0 }}</b>
        </span>
        <span class="stat-tiny ml-3">
          {{ '参与渠道数' }}: <b>{{ summary?.involvedChannelCount ?? 0 }}</b>
        </span>
      </div>
    </div>

    <div class="compare-table-wrap">
      <el-table
        :data="rows"
        border
        stripe
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column
          prop="channelName"
          :label="'渠道名称'"
          width="140"
          fixed="left"
          show-overflow-tooltip
        />
        <el-table-column prop="modelId" :label="'模型ID'" width="220">
          <template #default="{ row }">
            <div class="model-id-cell" @click="copyText(row.modelId)">
              <span class="model-id-text" :title="row.modelId">{{ row.modelId }}</span>
              <el-icon class="copy-icon"><DocumentCopy /></el-icon>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="modelName" :label="'模型名称'" width="240">
          <template #default="{ row }">
            <div class="model-name-cell">
              <div class="model-name-main">{{ row.modelName }}</div>
              <div class="model-name-sub text-gray">
                ({{ row.modelCategory || '-' }}{{ row.supplierName ? ' / ' + row.supplierName : '' }})
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          :label="'全局基准（单价/模式/子表计数）'"
          width="200"
        >
          <template #default="{ row }">
            <div class="pricing-block">
              <div class="pricing-price">
                <template v-if="row.globalPerCallPrice !== null && row.globalPerCallPrice !== undefined && row.globalPerCallPrice !== ''">
                  ¥{{ row.globalPerCallPrice }}
                </template>
                <template v-else>—</template>
              </div>
              <div class="pricing-sub text-gray text-xs">
                <template v-if="row.globalPricingMode || row.globalBillingMode">
                  {{ row.globalPricingMode ? formatPricingMode(row.globalPricingMode) : '' }}
                  {{ row.globalBillingMode ? '/' + formatBillingMode(row.globalBillingMode) : '' }}
                </template>
                <template v-if="row.globalTierCount !== undefined || row.globalResolutionCount !== undefined || row.globalDurationCount !== undefined || row.globalRateRuleCount !== undefined">
                  <br/>
                  {{ '阶梯档位' }} {{ row.globalTierCount ?? 0 }}{{ '分组' }}
                  {{ '分辨率' }} {{ row.globalResolutionCount ?? 0 }}
                  {{ '时长' }} {{ row.globalDurationCount ?? 0 }}
                  <br/>
                  {{ '费率规则' }} {{ row.globalRateRuleCount ?? 0 }}
                </template>
                <template v-if="row.globalStatus">
                  <el-tag
                    size="small"
                    :type="row.globalStatus === 'enabled' ? 'success' : 'info'"
                    effect="plain"
                    class="mt-1"
                  >
                    {{ row.globalStatus === 'enabled' ? '启用' : '停用' }}
                  </el-tag>
                </template>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          :label="'渠道配置（单价/模式/子表计数）'"
          width="200"
        >
          <template #default="{ row }">
            <div class="pricing-block">
              <div class="pricing-price">
                <template v-if="row.channelPerCallPrice !== null && row.channelPerCallPrice !== undefined && row.channelPerCallPrice !== ''">
                  ¥{{ row.channelPerCallPrice }}
                </template>
                <template v-else>—</template>
              </div>
              <div class="pricing-sub text-gray text-xs">
                <template v-if="row.channelPricingMode || row.channelBillingMode">
                  {{ row.channelPricingMode ? formatPricingMode(row.channelPricingMode) : '' }}
                  {{ row.channelBillingMode ? '/' + formatBillingMode(row.channelBillingMode) : '' }}
                </template>
                <template v-if="row.channelTierCount !== undefined || row.channelResolutionCount !== undefined || row.channelDurationCount !== undefined || row.channelRateRuleCount !== undefined">
                  <br/>
                  {{ '阶梯档位' }} {{ row.channelTierCount ?? 0 }}{{ '分组' }}
                  {{ '分辨率' }} {{ row.channelResolutionCount ?? 0 }}
                  {{ '时长' }} {{ row.channelDurationCount ?? 0 }}
                  <br/>
                  {{ '费率规则' }} {{ row.channelRateRuleCount ?? 0 }}
                </template>
                <template v-if="row.channelStatus">
                  <el-tag
                    size="small"
                    :type="row.channelStatus === 'enabled' ? 'success' : 'info'"
                    effect="plain"
                    class="mt-1"
                  >
                    {{ row.channelStatus === 'enabled' ? '启用' : '停用' }}
                  </el-tag>
                </template>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="priceDiff" :label="'单价差（渠道 - 全局）'" width="120">
          <template #default="{ row }">
            <span v-if="row.priceDiff === null || row.priceDiff === undefined || row.priceDiff === ''">—</span>
            <span v-else-if="Number(row.priceDiff) === 0" class="diff-zero">0 —</span>
            <span v-else-if="Number(row.priceDiff) > 0" class="diff-pct-up">
              +{{ row.priceDiff }} ↑
            </span>
            <span v-else class="diff-pct-down">
              {{ row.priceDiff }} ↓
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="priceDiffPct" :label="'差价 Δ %'" width="110">
          <template #default="{ row }">
            <span v-if="row.priceDiffPct === null || row.priceDiffPct === undefined || row.priceDiffPct === ''">—</span>
            <span v-else-if="Number(row.priceDiffPct) === 0" class="diff-zero">0%</span>
            <span v-else-if="Number(row.priceDiffPct) > 0" class="diff-pct-up">
              +{{ row.priceDiffPct }}%
            </span>
            <span v-else class="diff-pct-down">
              {{ row.priceDiffPct }}%
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="diffSummary" :label="'对比状态'" min-width="220">
          <template #default="{ row }">
            <div class="diff-cell">
              <el-tag
                :type="diffStatusTagType(row.diffStatus)"
                effect="light"
                size="small"
                round
              >
                {{ DIFF_STATUS_LABELS[row.diffStatus] || row.diffStatus }}
              </el-tag>
              <div class="diff-summary-sub text-gray text-xs mt-1" v-if="row.diffSummary">
                {{ row.diffSummary }}
              </div>
              <div class="diff-tags mt-1" v-if="row.diffTags?.length">
                <el-tag
                  v-for="(tag, idx) in row.diffTags.slice(0, 3)"
                  :key="idx"
                  type="info"
                  effect="plain"
                  size="small"
                  class="mr-1 mb-1"
                >
                  {{ tag }}
                </el-tag>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          :label="'操作'"
          width="220"
          fixed="right"
        >
          <template #default="{ row }">
            <el-button type="primary" link @click="openDetail(row)">
              {{ '🔍 查看明细' }}
            </el-button>
          </template>
        </el-table-column>

        <template #empty>
          <el-empty :description="'暂无数据'" />
        </template>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[20, 50, 100, 200]"
          v-model:current-page="form.pageNo"
          v-model:page-size="form.pageSize"
          :total="summary?.totalRows ?? 0"
          @size-change="handlePageSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <el-drawer
      v-model="detailDrawerVisible"
      size="960px"
      direction="rtl"
      :with-header="false"
      destroy-on-close
      v-loading="detailLoading"
    >
      <div class="detail-drawer-inner">
        <div class="detail-drawer-header">
          <div class="detail-breadcrumb">
            <span class="crumb-model">{{ detailData?.modelName ?? '' }}</span>
            <span class="crumb-sep">@</span>
            <span class="crumb-channel">{{ detailData?.channelName ?? '' }}</span>
            <span class="crumb-sep">/</span>
            <el-tag
              v-if="detailData"
              :type="diffStatusTagType(detailData.diffStatus)"
              effect="light"
              size="small"
              round
            >
              {{ DIFF_STATUS_LABELS[detailData.diffStatus] || detailData.diffStatus }}
            </el-tag>
            <span class="crumb-summary text-gray text-sm ml-2" v-if="detailData?.diffSummary">
              {{ detailData.diffSummary }}
            </span>
          </div>
          <div class="detail-close">
            <el-button :icon="Close" circle @click="detailDrawerVisible = false" />
          </div>
        </div>

        <el-tabs v-model="detailActiveTab" class="detail-tabs">
          <el-tab-pane
            :label="`主表字段（${detailData?.mainFields?.length ?? 0}）`"
            name="main"
          >
            <el-table :data="detailData?.mainFields ?? []" border stripe>
              <el-table-column prop="fieldLabel" :label="'字段'" width="180" />
              <el-table-column prop="globalVal" :label="'全局（基准）'" min-width="200" />
              <el-table-column prop="channelVal" :label="'渠道'" min-width="200" />
              <el-table-column prop="priceDeltaPct" :label="'Δ %'" width="120">
                <template #default="{ row }">
                  <span v-if="row.priceDeltaPct === undefined || row.priceDeltaPct === null || row.priceDeltaPct === ''">—</span>
                  <span v-else-if="Number(row.priceDeltaPct) > 0" class="diff-pct-up">+{{ row.priceDeltaPct }}%</span>
                  <span v-else-if="Number(row.priceDeltaPct) < 0" class="diff-pct-down">{{ row.priceDeltaPct }}%</span>
                  <span v-else>0%</span>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane
            :label="'阶梯 Tier 分组'"
            name="tier"
          >
            <div v-if="!detailData?.tierGroups?.length" class="tab-empty">
              <el-empty :description="'暂无数据'" />
            </div>
            <div v-for="(tg, gi) in (detailData?.tierGroups ?? [])" :key="gi" class="tier-group-block">
              <div class="tier-group-title">
                <b>{{ tg.tierTypeLabel || tg.tierType }}</b>
              </div>
              <el-table :data="tg.rows" border stripe>
                <el-table-column prop="tierKey" :label="'档位（Token）'" width="140" />
                <el-table-column :label="'区间（min ~ max）'" width="200">
                  <template #default="{ row }">
                    {{ (row.minTokens ?? 0) + ' ~ ' + (row.maxTokens ?? '∞') }}
                  </template>
                </el-table-column>
                <el-table-column prop="globalUnitPrice" :label="'全局单价（¥/M）'" min-width="150" />
                <el-table-column prop="channelUnitPrice" :label="'渠道单价（¥/M）'" min-width="150" />
                <el-table-column prop="deltaPct" :label="'Δ %'" width="120">
                  <template #default="{ row }">
                    <span v-if="row.deltaPct === undefined || row.deltaPct === null || row.deltaPct === ''">—</span>
                    <span v-else-if="Number(row.deltaPct) > 0" class="diff-pct-up">+{{ row.deltaPct }}%</span>
                    <span v-else-if="Number(row.deltaPct) < 0" class="diff-pct-down">{{ row.deltaPct }}%</span>
                    <span v-else>0%</span>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-tab-pane>

          <el-tab-pane
            :label="'分辨率档位'"
            name="res"
          >
            <el-table :data="detailData?.resolutions ?? []" border stripe>
              <el-table-column prop="tierName" :label="'分辨率'" width="140" />
              <el-table-column :label="'尺寸 W×H'" width="180">
                <template #default="{ row }">
                  {{ (row.width ?? '-') + ' x ' + (row.height ?? '-') }}
                </template>
              </el-table-column>
              <el-table-column prop="globalPrice" :label="'全局价'" min-width="150" />
              <el-table-column prop="channelPrice" :label="'渠道价'" min-width="150" />
              <el-table-column prop="deltaPct" :label="'Δ %'" width="120">
                <template #default="{ row }">
                  <span v-if="row.deltaPct === undefined || row.deltaPct === null || row.deltaPct === ''">—</span>
                  <span v-else-if="Number(row.deltaPct) > 0" class="diff-pct-up">+{{ row.deltaPct }}%</span>
                  <span v-else-if="Number(row.deltaPct) < 0" class="diff-pct-down">{{ row.deltaPct }}%</span>
                  <span v-else>0%</span>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane
            :label="'视频时长档位'"
            name="dur"
          >
            <el-table :data="detailData?.durations ?? []" border stripe>
              <el-table-column :label="'区间（秒）'" width="220">
                <template #default="{ row }">
                  {{ (row.minSeconds ?? 0) + ' ~ ' + (row.maxSeconds ?? '∞') + ' s' }}
                </template>
              </el-table-column>
              <el-table-column prop="globalMultiplier" :label="'全局倍率'" min-width="200" />
              <el-table-column prop="channelMultiplier" :label="'渠道倍率'" min-width="200" />
              <el-table-column prop="deltaPct" :label="'Δ %'" width="120">
                <template #default="{ row }">
                  <span v-if="row.deltaPct === undefined || row.deltaPct === null || row.deltaPct === ''">—</span>
                  <span v-else-if="Number(row.deltaPct) > 0" class="diff-pct-up">+{{ row.deltaPct }}%</span>
                  <span v-else-if="Number(row.deltaPct) < 0" class="diff-pct-down">{{ row.deltaPct }}%</span>
                  <span v-else>0%</span>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane
            :label="'费率规则'"
            name="rule"
          >
            <el-table :data="detailData?.rateRules ?? []" border stripe>
              <el-table-column prop="ruleName" :label="'规则名称'" width="150">
                <template #default="{ row }">
                  <div class="rule-cell">
                    <div class="rule-name">{{ row.ruleName || '-' }}</div>
                    <div class="rule-type text-gray">{{ formatRuleType(row.ruleType) }}</div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="spec" :label="'时间/日期区间'" width="220" />
              <el-table-column :label="'全局倍率'" min-width="140">
                <template #default="{ row }">
                  <span v-if="row.globalMultiplier === undefined || row.globalMultiplier === null">—</span>
                  <span v-else>{{ row.globalMultiplier }}</span>
                </template>
              </el-table-column>
              <el-table-column :label="'渠道倍率'" min-width="140">
                <template #default="{ row }">
                  <span v-if="row.channelMultiplier === undefined || row.channelMultiplier === null">—</span>
                  <span v-else>{{ row.channelMultiplier }}</span>
                </template>
              </el-table-column>
              <el-table-column :label="'优先级'" width="100">
                <template #default="{ row }">
                  <span v-if="row.globalPriority === undefined || row.globalPriority === null">—</span>
                  <span v-else>{{ row.globalPriority }}</span>
                </template>
              </el-table-column>
              <el-table-column :label="'优先级'" width="100">
                <template #default="{ row }">
                  <span v-if="row.channelPriority === undefined || row.channelPriority === null">—</span>
                  <span v-else>{{ row.channelPriority }}</span>
                </template>
              </el-table-column>
              <el-table-column :label="'状态'" width="110">
                <template #default="{ row }">
                  <el-tag v-if="row.globalStatus" size="small" effect="plain" :type="row.globalStatus === '启用' ? 'success' : 'info'">
                    {{ row.globalStatus }}
                  </el-tag>
                  <span v-else>—</span>
                </template>
              </el-table-column>
              <el-table-column :label="'状态'" width="110">
                <template #default="{ row }">
                  <el-tag v-if="row.channelStatus" size="small" effect="plain" :type="row.channelStatus === '启用' ? 'success' : 'info'">
                    {{ row.channelStatus }}
                  </el-tag>
                  <span v-else>—</span>
                </template>
              </el-table-column>
              <el-table-column prop="deltaPct" :label="'Δ %'" width="120">
                <template #default="{ row }">
                  <span v-if="row.deltaPct === undefined || row.deltaPct === null || row.deltaPct === ''">—</span>
                  <span v-else-if="Number(row.deltaPct) > 0" class="diff-pct-up">+{{ row.deltaPct }}%</span>
                  <span v-else-if="Number(row.deltaPct) < 0" class="diff-pct-down">{{ row.deltaPct }}%</span>
                  <span v-else>0%</span>
                </template>
              </el-table-column>
              <el-table-column :label="'差异标记'" width="110">
                <template #default="{ row }">
                  <el-tag size="small" :type="row.diffFlag === '=' ? 'success' : (row.diffFlag === '≠' ? 'danger' : 'warning')">
                    {{ row.diffFlag }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>

      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Close, DocumentCopy } from '@element-plus/icons-vue'
import request from '@/utils/axios'
import {
  compareTieredPricing,
  getCompareDetail,
  isApiSuccess,
} from '../api'
import type {
  CompareQo,
  CompareRowVo,
  CompareSummaryVo,
  CompareDetailVo,
  DiffStatusEnum,
} from '../types'

const props = defineProps<{ visible: boolean }>()
const emit = defineEmits<{ 'update:visible': [v: boolean]; 'close': [] }>()
const DIFF_STATUS_LABELS: Record<string, string> = {
  ALL: '全部',
  IDENTICAL: '✅ 完全一致',
  PARTIAL_DIFF: '🟡 部分差异',
  CHANNEL_MISSING: '🔴 渠道缺失',
  CHANNEL_PRIVATE: '🔵 渠道私有',
  GLOBAL_MISSING: '❌ 全局缺失',
}

const diffStatusKeys: DiffStatusEnum[] = [
  'IDENTICAL',
  'PARTIAL_DIFF',
  'CHANNEL_MISSING',
  'CHANNEL_PRIVATE',
  'GLOBAL_MISSING',
]

const loading = ref(false)
const detailLoading = ref(false)

const channelOptions = ref<Array<{ id: number; name: string; status?: number }>>([])
const summary = ref<CompareSummaryVo | null>(null)
const rows = ref<CompareRowVo[]>([])

const form = reactive<CompareQo>({
  channelIds: [],
  modelCategory: '',
  pricingMode: '',
  keyword: '',
  statusList: [],
  priceMoreThanGlobal: false,
  priceLessThanGlobal: false,
  pageNo: 1,
  pageSize: 20,
})

const detailDrawerVisible = ref(false)
const detailActiveTab = ref('main')
const detailData = ref<CompareDetailVo | null>(null)
const currentDetailRow = ref<CompareRowVo | null>(null)

const fetchChannelOptions = async () => {
  try {
    const res = await request.post('/api/channel/list', { pageNum: 1, pageSize: 9999 })
    if (res?.data?.records) {
      channelOptions.value = res.data.records
    }
  } catch (error) {
    console.error('Failed to fetch channel list:', error)
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await compareTieredPricing({ ...form })
    if (isApiSuccess(res) && res.data) {
      summary.value = res.data
      rows.value = res.data.rows ?? []
    } else {
      ElMessage.error(res?.message || '获取列表失败')
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '获取列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  form.pageNo = 1
  fetchData()
}

const handleReset = () => {
  form.channelIds = []
  form.modelCategory = ''
  form.pricingMode = ''
  form.keyword = ''
  form.statusList = []
  form.priceMoreThanGlobal = false
  form.priceLessThanGlobal = false
  form.pageNo = 1
  form.pageSize = 20
  fetchData()
}

const handleExportCsv = () => {
  if (typeof (window as any).exportCsv === 'function') {
    ;(window as any).exportCsv(rows.value)
  } else {
    console.log('Export CSV', rows.value)
  }
}

const handlePageSizeChange = (size: number) => {
  form.pageSize = size
  form.pageNo = 1
  fetchData()
}

const handlePageChange = (page: number) => {
  form.pageNo = page
  fetchData()
}

const selectCapsule = (status: DiffStatusEnum | null) => {
  if (status === null) {
    form.statusList = []
  } else {
    form.statusList = [status]
  }
  form.pageNo = 1
  fetchData()
}

const diffStatusTagType = (s: DiffStatusEnum) => {
  switch (s) {
    case 'IDENTICAL': return 'success'
    case 'PARTIAL_DIFF': return 'warning'
    case 'CHANNEL_MISSING': return 'danger'
    case 'CHANNEL_PRIVATE': return 'primary'
    case 'GLOBAL_MISSING': return 'info'
    default: return 'info'
  }
}

const copyText = async (text: string) => {
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('复制成功')
  } catch {
    const ta = document.createElement('textarea')
    ta.value = text
    document.body.appendChild(ta)
    ta.select()
    document.execCommand('copy')
    document.body.removeChild(ta)
    ElMessage.success('复制成功')
  }
}

const handleClose = () => {
  emit('update:visible', false)
  emit('close')
}

const openDetail = async (row: CompareRowVo) => {
  currentDetailRow.value = row
  detailDrawerVisible.value = true
  detailActiveTab.value = 'main'
  detailLoading.value = true
  try {
    const res = await getCompareDetail(row.modelId, row.channelId)
    if (isApiSuccess(res) && res.data) {
      detailData.value = res.data
    } else {
      ElMessage.error(res?.message || '加载详情失败')
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '加载详情失败')
  } finally {
    detailLoading.value = false
  }
}

const formatPricingMode = (mode?: string) => {
  const map: Record<string, string> = {
    single: '单一价',
    tiered: '阶梯价',
    per_call: '按次收费',
  }
  return map[mode ?? ''] ?? mode ?? '-'
}

const formatBillingMode = (mode?: string) => {
  const map: Record<string, string> = {
    progressive: '分段累进',
    flat: '全额阶梯',
  }
  return map[mode ?? ''] ?? mode ?? '-'
}

const formatRuleType = (ruleType?: string) => {
  const map: Record<string, string> = {
    time_slot: '时间段费率',
    date_priority: '特殊日期费率',
    date_regular: '常规日期范围费率',
  }
  return map[ruleType ?? ''] ?? ruleType ?? '-'
}

watch(
  () => props.visible,
  (newVal, oldVal) => {
    if (newVal && !oldVal) {
      if (!channelOptions.value.length) {
        fetchChannelOptions()
      }
      fetchData()
    }
  }
)

onMounted(() => {
  if (!channelOptions.value.length) {
    fetchChannelOptions()
  }
})
</script>

<style scoped>
.compare-container {
  display: flex;
  flex-direction: column;
  height: 94vh;
  overflow: hidden;
  background: #fff;
}

.compare-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  border-bottom: 1px solid #ebeef5;
  flex-shrink: 0;
}

.header-title .title-main {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
  line-height: 1.3;
}

.header-title .title-sub {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.header-close {
  display: flex;
  align-items: center;
}

.compare-filter {
  padding: 16px 24px;
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
  flex-shrink: 0;
}

.compare-filter :deep(.el-form-item) {
  margin-bottom: 8px;
  margin-right: 12px;
}

.compare-stat-capsules {
  padding: 14px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #ebeef5;
  gap: 16px;
  flex-shrink: 0;
  overflow-x: auto;
}

.capsules-left {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.stat-capsule {
  cursor: pointer;
  user-select: none;
  padding: 6px 14px !important;
  transition: all 0.15s ease;
}

.stat-capsule.active {
  outline: 2px solid #409eff;
  outline-offset: 1px;
}

.capsules-right {
  flex-shrink: 0;
  white-space: nowrap;
}

.stat-tiny {
  font-size: 12px;
  color: #606266;
}

.stat-tiny b {
  color: #303133;
  font-size: 13px;
}

.compare-table-wrap {
  flex: 1;
  overflow: auto;
  padding: 16px 24px 24px;
}

.model-id-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}

.model-id-text {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-family: 'SF Mono', Menlo, Consolas, monospace;
  font-size: 12px;
  color: #606266;
}

.copy-icon {
  color: #909399;
  font-size: 14px;
}

.copy-icon:hover {
  color: #409eff;
}

.model-name-cell .model-name-main {
  font-weight: 600;
  color: #303133;
  line-height: 1.4;
}

.model-name-cell .model-name-sub {
  font-size: 12px;
  margin-top: 2px;
}

.pricing-block {
  line-height: 1.4;
}

.pricing-price {
  font-weight: 700;
  color: #303133;
  font-size: 14px;
  margin-bottom: 4px;
}

.pricing-sub {
  line-height: 1.5;
}

.text-gray {
  color: #909399;
}

.text-xs {
  font-size: 12px;
}

.text-sm {
  font-size: 13px;
}

.diff-zero {
  color: #909399;
}

.diff-pct-up {
  color: #f56c6c;
  font-weight: 600;
}

.diff-pct-down {
  color: #67c23a;
  font-weight: 600;
}

.diff-cell {
  line-height: 1.4;
}

.diff-summary-sub {
  line-height: 1.5;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.detail-drawer-inner {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  padding: 0 20px;
}

.detail-drawer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid #ebeef5;
  flex-shrink: 0;
  position: sticky;
  top: 0;
  background: #fff;
  z-index: 10;
}

.detail-breadcrumb {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.crumb-model {
  font-weight: 700;
  color: #303133;
  font-size: 16px;
}

.crumb-channel {
  font-weight: 600;
  color: #409eff;
  font-size: 14px;
}

.crumb-sep {
  color: #909399;
}

.detail-tabs {
  flex: 1;
  overflow: auto;
  margin-top: 12px;
}

.detail-drawer-footer {
  padding: 16px 0;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  flex-shrink: 0;
  position: sticky;
  bottom: 0;
  background: #fff;
  z-index: 10;
}

.tier-group-block {
  margin-bottom: 20px;
}

.rule-cell {
  line-height: 1.4;
}

.rule-cell .rule-name {
  font-weight: 600;
  color: #303133;
}

.rule-cell .rule-type {
  font-size: 12px;
  margin-top: 2px;
}

.tier-group-title {
  padding: 8px 0;
  font-size: 14px;
  color: #303133;
}

.tab-empty {
  padding: 40px 0;
}

.ml-2 { margin-left: 8px; }
.ml-3 { margin-left: 12px; }
.mt-1 { margin-top: 4px; }
.mr-1 { margin-right: 4px; }
.mb-1 { margin-bottom: 4px; }

:deep(.diff-row-ne) {
  background: #fffbeb;
}

:deep(.el-table .diff-row-ne td) {
  background: #fffbeb;
}
</style>
