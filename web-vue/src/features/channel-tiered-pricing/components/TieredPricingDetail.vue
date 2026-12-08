<template>
  <div class="tiered-pricing-detail" v-loading="loading">
    <el-tabs v-model="activeTab">
      <el-tab-pane :label="'基础信息'" name="basic">
        <el-descriptions :title="'模型信息'" :column="2" border>
          <el-descriptions-item :label="'关联渠道'">
            {{ detail.channelName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="'模型名称'">{{ detail.modelName || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="'模型唯一ID'">{{ detail.modelId || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="'模型品类'">{{ formatModelCategory(detail.modelCategory) }}</el-descriptions-item>
          <el-descriptions-item :label="'模型版本'">{{ detail.modelVersion || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-descriptions :title="'定价信息'" :column="2" border style="margin-top: 20px;">
          <el-descriptions-item :label="'适用业务场景'">{{ detail.businessScenario || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="'供应商名称'">{{ detail.supplierName || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="'定价状态'">
            <el-tag :type="detail.pricingStatus === 1 ? 'success' : 'info'">
              {{ detail.pricingStatus === 1 ? '启用' : '停用' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item :label="'定价模式'">{{ formatPricingMode(detail.pricingMode) }}</el-descriptions-item>
          <el-descriptions-item v-if="detail.pricingMode === 'tiered'" :label="'计费模式'">{{ detail.billingMode ? formatBillingMode(detail.billingMode) : '-' }}</el-descriptions-item>
          <el-descriptions-item v-if="detail.pricingMode === 'per_call'" :label="'按次单价'">
            {{ detail.perCallPrice ?? '-' }} {{ '元/次' }}
          </el-descriptions-item>
          <el-descriptions-item :label="'生效时间'">{{ detail.effectiveTime || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="'过期时间'" :span="2">{{ detail.expireTime || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="'备注'" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-descriptions :title="'系统信息'" :column="2" border style="margin-top: 20px;">
          <el-descriptions-item :label="'创建时间'">{{ detail.createdAt || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="'更新时间'">{{ detail.updatedAt || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-tab-pane>

      <el-tab-pane :label="'输入侧定价'" name="input" v-if="detail.pricingMode !== 'per_call'">
        <div class="section-title">{{ '文本输入阶梯' }}</div>
        <el-table :data="textInputTiers" border style="width: 100%" :empty-text="'暂无数据'">
          <el-table-column :label="'序号'" width="80" align="center">
            <template #default="{ $index }">{{ $index + 1 }}</template>
          </el-table-column>
          <el-table-column :label="'区间下限(Token)'" prop="minTokens" min-width="150" />
          <el-table-column :label="'区间上限(Token)'" min-width="180">
            <template #default="{ row }">
              <span v-if="row.maxTokens === -1">∞</span>
              <span v-else>{{ row.maxTokens }}</span>
            </template>
          </el-table-column>
          <el-table-column :label="'单价(元/MToken)'" prop="unitPrice" min-width="180" />
          <el-table-column :label="'缓存写入价(元/MToken)'" min-width="180">
            <template #default="{ row }">{{ row.cacheWritePrice ?? '-' }}</template>
          </el-table-column>
          <el-table-column :label="'缓存读取价(元/MToken)'" min-width="180">
            <template #default="{ row }">{{ row.cacheReadPrice ?? '-' }}</template>
          </el-table-column>
        </el-table>

        <template v-if="detail.modelCategory === 'vision'">
          <el-divider />
          <div class="section-title">{{ '视频输入阶梯' }}</div>
          <el-table :data="videoInputTiers" border style="width: 100%" :empty-text="'暂无数据'">
            <el-table-column :label="'序号'" width="80" align="center">
              <template #default="{ $index }">{{ $index + 1 }}</template>
            </el-table-column>
            <el-table-column :label="'区间下限(Token)'" prop="minTokens" min-width="150" />
            <el-table-column :label="'区间上限(Token)'" min-width="180">
              <template #default="{ row }">
                <span v-if="row.maxTokens === -1">∞</span>
                <span v-else>{{ row.maxTokens }}</span>
              </template>
            </el-table-column>
            <el-table-column :label="'单价(元/MToken)'" prop="unitPrice" min-width="180" />
          </el-table>
          <el-alert
            type="info"
            :closable="false"
            style="margin-top: 12px;"
            :title="'视频输入Token换算说明'"
            :description="'视频输入按帧计算，每帧转换为对应Token数后计入输入总量。'"
          />
        </template>
      </el-tab-pane>

      <el-tab-pane :label="'输出侧定价'" name="output" v-if="detail.pricingMode !== 'per_call'">
        <div class="section-title">{{ '文本输出阶梯' }}</div>
        <el-table :data="textOutputTiers" border style="width: 100%" :empty-text="'暂无数据'">
          <el-table-column :label="'序号'" width="80" align="center">
            <template #default="{ $index }">{{ $index + 1 }}</template>
          </el-table-column>
          <el-table-column :label="'区间下限(Token)'" prop="minTokens" min-width="150" />
          <el-table-column :label="'区间上限(Token)'" min-width="180">
            <template #default="{ row }">
              <span v-if="row.maxTokens === -1">∞</span>
              <span v-else>{{ row.maxTokens }}</span>
            </template>
          </el-table-column>
          <el-table-column :label="'单价(元/MToken)'" prop="unitPrice" min-width="180" />
        </el-table>

        <template v-if="detail.modelCategory === 'voice'">
          <el-divider />
          <div class="section-title">{{ '语音输出阶梯' }}</div>
          <el-table :data="voiceOutputTiers" border style="width: 100%" :empty-text="'暂无数据'">
            <el-table-column :label="'序号'" width="80" align="center">
              <template #default="{ $index }">{{ $index + 1 }}</template>
            </el-table-column>
            <el-table-column :label="'区间下限(Token)'" prop="minTokens" min-width="150" />
            <el-table-column :label="'区间上限(Token)'" min-width="180">
              <template #default="{ row }">
                <span v-if="row.maxTokens === -1">∞</span>
                <span v-else>{{ row.maxTokens }}</span>
              </template>
            </el-table-column>
            <el-table-column :label="'单价(元/MToken)'" prop="unitPrice" min-width="180" />
          </el-table>
        </template>

        <template v-if="detail.modelCategory === 'vision'">
          <el-divider />
          <div class="section-title">{{ '图片输出' }}</div>
          <div class="sub-section-title">{{ 'Token阶梯' }}</div>
          <el-table :data="imageOutputTiers" border style="width: 100%" :empty-text="'暂无数据'">
            <el-table-column :label="'序号'" width="80" align="center">
              <template #default="{ $index }">{{ $index + 1 }}</template>
            </el-table-column>
            <el-table-column :label="'区间下限(Token)'" prop="minTokens" min-width="150" />
            <el-table-column :label="'区间上限(Token)'" min-width="180">
              <template #default="{ row }">
                <span v-if="row.maxTokens === -1">∞</span>
                <span v-else>{{ row.maxTokens }}</span>
              </template>
            </el-table-column>
            <el-table-column :label="'单价(元/MToken)'" prop="unitPrice" min-width="180" />
          </el-table>
          <div class="sub-section-title" style="margin-top: 16px;">{{ '图片输出分辨率' }}</div>
          <el-table :data="imageOutputResolutions" border style="width: 100%" :empty-text="'暂无数据'">
            <el-table-column :label="'序号'" width="80" align="center">
              <template #default="{ $index }">{{ $index + 1 }}</template>
            </el-table-column>
            <el-table-column :label="'档位名称'" prop="tierName" min-width="150" />
            <el-table-column :label="'宽度(px)'" prop="width" width="120" />
            <el-table-column :label="'高度(px)'" prop="height" width="120" />
            <el-table-column :label="'溢价系数'" prop="priceMultiplier" width="120" />
            <el-table-column :label="'固定单价'" prop="fixedPrice" width="140">
              <template #default="{ row }">{{ row.fixedPrice ?? '-' }}</template>
            </el-table-column>
          </el-table>

          <el-divider />
          <div class="section-title">{{ '视频输出' }}</div>
          <div class="sub-section-title">{{ 'Token阶梯' }}</div>
          <el-table :data="videoOutputTiers" border style="width: 100%" :empty-text="'暂无数据'">
            <el-table-column :label="'序号'" width="80" align="center">
              <template #default="{ $index }">{{ $index + 1 }}</template>
            </el-table-column>
            <el-table-column :label="'区间下限(Token)'" prop="minTokens" min-width="150" />
            <el-table-column :label="'区间上限(Token)'" min-width="180">
              <template #default="{ row }">
                <span v-if="row.maxTokens === -1">∞</span>
                <span v-else>{{ row.maxTokens }}</span>
              </template>
            </el-table-column>
            <el-table-column :label="'单价(元/MToken)'" prop="unitPrice" min-width="180" />
          </el-table>
          <div class="sub-section-title" style="margin-top: 16px;">{{ '视频时长档位' }}</div>
          <el-table :data="videoOutputDurations" border style="width: 100%" :empty-text="'暂无数据'">
            <el-table-column :label="'序号'" width="80" align="center">
              <template #default="{ $index }">{{ $index + 1 }}</template>
            </el-table-column>
            <el-table-column :label="'最小时长(秒)'" prop="minSeconds" min-width="150" />
            <el-table-column :label="'最大时长(秒)'" min-width="180">
              <template #default="{ row }">
                <span v-if="row.maxSeconds === -1">∞</span>
                <span v-else>{{ row.maxSeconds }}</span>
              </template>
            </el-table-column>
            <el-table-column :label="'溢价系数'" prop="priceMultiplier" min-width="150" />
          </el-table>
          <div class="sub-section-title" style="margin-top: 16px;">{{ '视频输出分辨率' }}</div>
          <el-table :data="videoOutputResolutions" border style="width: 100%" :empty-text="'暂无数据'">
            <el-table-column :label="'序号'" width="80" align="center">
              <template #default="{ $index }">{{ $index + 1 }}</template>
            </el-table-column>
            <el-table-column :label="'档位名称'" prop="tierName" min-width="150" />
            <el-table-column :label="'宽度(px)'" prop="width" width="120" />
            <el-table-column :label="'高度(px)'" prop="height" width="120" />
            <el-table-column :label="'溢价系数'" prop="priceMultiplier" width="120" />
            <el-table-column :label="'固定单价'" prop="fixedPrice" width="140">
              <template #default="{ row }">{{ row.fixedPrice ?? '-' }}</template>
            </el-table-column>
          </el-table>
        </template>

        <template v-if="detail.modelCategory === 'embedding'">
          <el-divider />
          <div class="section-title">{{ '向量输出阶梯' }}</div>
          <el-table :data="embeddingOutputTiers" border style="width: 100%" :empty-text="'暂无数据'">
            <el-table-column :label="'序号'" width="80" align="center">
              <template #default="{ $index }">{{ $index + 1 }}</template>
            </el-table-column>
            <el-table-column :label="'区间下限(Token)'" prop="minTokens" min-width="150" />
            <el-table-column :label="'区间上限(Token)'" min-width="180">
              <template #default="{ row }">
                <span v-if="row.maxTokens === -1">∞</span>
                <span v-else>{{ row.maxTokens }}</span>
              </template>
            </el-table-column>
            <el-table-column :label="'单价(元/MToken)'" prop="unitPrice" min-width="180" />
          </el-table>
        </template>
      </el-tab-pane>

      <el-tab-pane :label="'费率规则'" name="rateRules">
        <el-table :data="rateRules" border style="width: 100%" :empty-text="'暂无费率规则'">
          <el-table-column :label="'序号'" width="80" align="center">
            <template #default="{ $index }">{{ $index + 1 }}</template>
          </el-table-column>
          <el-table-column :label="'规则类型'" min-width="150">
            <template #default="{ row }">{{ formatRuleType(row.ruleType) }}</template>
          </el-table-column>
          <el-table-column :label="'规则名称'" min-width="140">
            <template #default="{ row }">{{ row.ruleName || '-' }}</template>
          </el-table-column>
          <el-table-column :label="'时间/日期区间'" min-width="180">
            <template #default="{ row }">{{ formatRuleRange(row) }}</template>
          </el-table-column>
          <el-table-column :label="'费率系数'" min-width="120" align="right">
            <template #default="{ row }">{{ row.rateMultiplier != null ? row.rateMultiplier : '-' }}</template>
          </el-table-column>
          <el-table-column :label="'优先级'" min-width="100" align="right">
            <template #default="{ row }">{{ row.priority != null ? row.priority : '-' }}</template>
          </el-table-column>
          <el-table-column :label="'状态'" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">
                {{ row.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column :label="'备注'" min-width="160">
            <template #default="{ row }">{{ row.remark || '-' }}</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane :label="'历史版本'" name="history">
        <div v-loading="historyLoading">
          <el-table :data="historyList" border style="width: 100%" :empty-text="'暂无数据'">
            <el-table-column :label="'版本号'" prop="version" width="150" />
            <el-table-column :label="'修改摘要'" prop="changeSummary" min-width="200" />
            <el-table-column :label="'操作时间'" prop="createdAt" width="180" />
            <el-table-column :label="'操作'" width="120" align="center">
              <template #default="{ row }">
                <el-button type="primary" link @click="toggleHistoryExpand(row)">
                  {{ expandedHistoryId === row.id ? '收起' : '查看快照' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div v-if="expandedHistoryData" class="snapshot-container">
            <div class="snapshot-header">
              <span class="snapshot-title">{{ '版本快照' }}</span>
            </div>
            <SnapshotViewer :snapshot-data="expandedHistoryData" />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { getChannelTieredPricingDetail, getChannelPricingHistory, isApiSuccess } from '../api';
import type {
  ChannelTieredPricingVo,
  TieredPricingTierVo,
  TieredPricingResolutionVo,
  TieredPricingDurationVo,
  TieredPricingHistoryVo,
  TieredPricingRateRuleVo,
} from '../types';
import { TierType, ResolutionType, DurationType, RateRuleType } from '../types';
import SnapshotViewer from './SnapshotViewer.vue';
const props = defineProps<{
  pricingId: number | null;
}>();

const loading = ref(false);
const historyLoading = ref(false);
const activeTab = ref('basic');
const detail = ref<ChannelTieredPricingVo>({});
const historyList = ref<TieredPricingHistoryVo[]>([]);
const expandedHistoryId = ref<number | null>(null);
const expandedHistoryData = ref<string>('');

const fetchDetail = async (id: number) => {
  loading.value = true;
  try {
    const res = await getChannelTieredPricingDetail(id);
    if (isApiSuccess(res) && res.data) {
      detail.value = res.data;
    }
  } catch (error) {
    ElMessage.error('加载详情失败');
    console.error(error);
  } finally {
    loading.value = false;
  }
};

const fetchHistory = async (id: number) => {
  historyLoading.value = true;
  try {
    const res = await getChannelPricingHistory(id);
    if (isApiSuccess(res) && res.data) {
      historyList.value = res.data;
    }
  } catch (error) {
    ElMessage.error('加载历史版本失败');
    console.error(error);
  } finally {
    historyLoading.value = false;
  }
};

const filterTiers = (tierType: string): TieredPricingTierVo[] => {
  return (detail.value.tiers || [])
    .filter((t) => t.tierType === tierType)
    .sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0));
};

const filterResolutions = (resolutionType: string): TieredPricingResolutionVo[] => {
  return (detail.value.resolutions || [])
    .filter((r) => r.resolutionType === resolutionType)
    .sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0));
};

const filterDurations = (durationType: string): TieredPricingDurationVo[] => {
  return (detail.value.durations || [])
    .filter((d) => d.durationType === durationType)
    .sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0));
};

const textInputTiers = computed(() => filterTiers(TierType.TEXT_INPUT));
const textOutputTiers = computed(() => filterTiers(TierType.TEXT_OUTPUT));
const videoInputTiers = computed(() => filterTiers(TierType.VIDEO_INPUT));
const voiceOutputTiers = computed(() => filterTiers(TierType.VOICE_OUTPUT));
const imageOutputTiers = computed(() => filterTiers(TierType.IMAGE_OUTPUT));
const videoOutputTiers = computed(() => filterTiers(TierType.VIDEO_OUTPUT));
const embeddingOutputTiers = computed(() => filterTiers(TierType.EMBEDDING_OUTPUT));

const imageOutputResolutions = computed(() => filterResolutions(ResolutionType.IMAGE_OUTPUT));
const videoOutputResolutions = computed(() => filterResolutions(ResolutionType.VIDEO_OUTPUT));

const videoOutputDurations = computed(() => filterDurations(DurationType.VIDEO_OUTPUT));

const rateRules = computed(() =>
  [...(detail.value.rateRules || [])].sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0))
);

const formatModelCategory = (category?: string) => {
  const map: Record<string, string> = {
    text: '文本模型',
    voice: '语音模型',
    vision: '视觉模型',
    embedding: '向量模型',
  };
  return map[category ?? ''] ?? category ?? '-';
};

const formatPricingMode = (mode?: string) => {
  const map: Record<string, string> = {
    single: '单一价',
    tiered: '阶梯价',
    per_call: '按次收费',
  };
  return map[mode ?? ''] ?? mode ?? '-';
};

const formatBillingMode = (mode?: string) => {
  const map: Record<string, string> = {
    progressive: '分段累进',
    flat: '全额阶梯',
  };
  return map[mode ?? ''] ?? mode ?? '-';
};

const formatRuleType = (ruleType?: string) => {
  const map: Record<string, string> = {
    [RateRuleType.TIME_SLOT]: '时间段费率',
    [RateRuleType.DATE_PRIORITY]: '特殊日期费率',
    [RateRuleType.DATE_REGULAR]: '常规日期范围费率',
  };
  return map[ruleType ?? ''] ?? ruleType ?? '-';
};

const formatRuleRange = (row: TieredPricingRateRuleVo) => {
  if (row.ruleType === RateRuleType.TIME_SLOT) {
    return `${row.startTime ?? '-'} ~ ${row.endTime ?? '-'}`;
  }
  if (row.ruleType === RateRuleType.DATE_PRIORITY || row.ruleType === RateRuleType.DATE_REGULAR) {
    return `${row.startDate ?? '-'} ~ ${row.endDate ?? '-'}`;
  }
  return '-';
};

const toggleHistoryExpand = (row: TieredPricingHistoryVo) => {
  if (expandedHistoryId.value === row.id) {
    expandedHistoryId.value = null;
    expandedHistoryData.value = '';
  } else {
    expandedHistoryId.value = row.id ?? null;
    expandedHistoryData.value = row.snapshotData || '';
  }
};

watch(
  () => props.pricingId,
  (val) => {
    if (val) {
      activeTab.value = 'basic';
      detail.value = {};
      historyList.value = [];
      expandedHistoryId.value = null;
      expandedHistoryData.value = '';
      fetchDetail(val);
      fetchHistory(val);
    }
  },
  { immediate: true }
);
</script>

<style scoped>
.tiered-pricing-detail {
  width: 100%;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.sub-section-title {
  font-size: 14px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 8px;
}

.snapshot-container {
  margin-top: 16px;
  padding: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background: #fafafa;
}

.snapshot-header {
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e4e7ed;
}

.snapshot-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}
</style>
