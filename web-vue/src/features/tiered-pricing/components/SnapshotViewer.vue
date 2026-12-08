<template>
  <div class="snapshot-viewer">
    <el-tabs v-model="activeTab">
      <el-tab-pane :label="'基础信息'" name="basic">
        <el-descriptions :column="2" border>
          <el-descriptions-item :label="'模型名称'">
            {{ snapshot.modelName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="'模型唯一ID'">
            {{ snapshot.modelId || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="'模型品类'">
            {{ formatModelCategory(snapshot.modelCategory) }}
          </el-descriptions-item>
          <el-descriptions-item :label="'模型版本'">
            {{ snapshot.modelVersion || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="'适用业务场景'">
            {{ snapshot.businessScenario || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="'供应商名称'">
            {{ snapshot.supplierName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="'定价状态'">
            <el-tag :type="snapshot.pricingStatus === 1 ? 'success' : 'info'">
              {{ snapshot.pricingStatus === 1 ? '启用' : '停用' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item :label="'定价模式'">
            {{ formatPricingMode(snapshot.pricingMode) }}
          </el-descriptions-item>
          <el-descriptions-item v-if="snapshot.pricingMode === 'tiered'" :label="'计费模式'">
            {{ snapshot.billingMode ? formatBillingMode(snapshot.billingMode) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item v-if="snapshot.pricingMode === 'per_call'" :label="'按次单价'">
            {{ snapshot.perCallPrice ?? '-' }} {{ '元/次' }}
          </el-descriptions-item>
          <el-descriptions-item :label="'生效时间'">
            {{ snapshot.effectiveTime || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="'过期时间'" :span="2">
            {{ snapshot.expireTime || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="'备注'" :span="2">
            {{ snapshot.remark || '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </el-tab-pane>

      <el-tab-pane :label="'输入侧定价'" name="input" v-if="snapshot.pricingMode !== 'per_call'">
        <div v-if="textInputTiers.length > 0">
          <div class="section-title">{{ '文本输入阶梯' }}</div>
          <el-table :data="textInputTiers" border size="small" :empty-text="'暂无数据'">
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
        </div>

        <template v-if="snapshot.modelCategory === 'vision'">
          <el-divider v-if="textInputTiers.length > 0" />
          <div v-if="videoInputTiers.length > 0">
            <div class="section-title">{{ '视频输入阶梯' }}</div>
            <el-table :data="videoInputTiers" border size="small" :empty-text="'暂无数据'">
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
          </div>
        </template>

        <el-empty v-if="!hasInputData" :description="'暂无数据'" />
      </el-tab-pane>

      <el-tab-pane :label="'输出侧定价'" name="output" v-if="snapshot.pricingMode !== 'per_call'">
        <div v-if="textOutputTiers.length > 0">
          <div class="section-title">{{ '文本输出阶梯' }}</div>
          <el-table :data="textOutputTiers" border size="small" :empty-text="'暂无数据'">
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
        </div>

        <template v-if="snapshot.modelCategory === 'voice'">
          <el-divider v-if="textOutputTiers.length > 0" />
          <div v-if="voiceOutputTiers.length > 0">
            <div class="section-title">{{ '语音输出阶梯' }}</div>
            <el-table :data="voiceOutputTiers" border size="small" :empty-text="'暂无数据'">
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
          </div>
        </template>

        <template v-if="snapshot.modelCategory === 'vision'">
          <el-divider v-if="hasPrevOutputSection" />
          <div class="section-title">{{ '图片输出' }}</div>
          <div v-if="imageOutputTiers.length > 0" class="sub-section">
            <div class="sub-section-title">{{ 'Token阶梯' }}</div>
            <el-table :data="imageOutputTiers" border size="small" :empty-text="'暂无数据'">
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
          </div>
          <div v-if="imageOutputResolutions.length > 0" class="sub-section">
            <div class="sub-section-title">{{ '图片输出分辨率' }}</div>
            <el-table :data="imageOutputResolutions" border size="small" :empty-text="'暂无数据'">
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
          </div>

          <el-divider />
          <div class="section-title">{{ '视频输出' }}</div>
          <div v-if="videoOutputTiers.length > 0" class="sub-section">
            <div class="sub-section-title">{{ 'Token阶梯' }}</div>
            <el-table :data="videoOutputTiers" border size="small" :empty-text="'暂无数据'">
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
          </div>
          <div v-if="videoOutputDurations.length > 0" class="sub-section">
            <div class="sub-section-title">{{ '视频时长档位' }}</div>
            <el-table :data="videoOutputDurations" border size="small" :empty-text="'暂无数据'">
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
          </div>
          <div v-if="videoOutputResolutions.length > 0" class="sub-section">
            <div class="sub-section-title">{{ '视频输出分辨率' }}</div>
            <el-table :data="videoOutputResolutions" border size="small" :empty-text="'暂无数据'">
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
          </div>
        </template>

        <template v-if="snapshot.modelCategory === 'embedding'">
          <el-divider v-if="textOutputTiers.length > 0" />
          <div v-if="embeddingOutputTiers.length > 0">
            <div class="section-title">{{ '向量输出阶梯' }}</div>
            <el-table :data="embeddingOutputTiers" border size="small" :empty-text="'暂无数据'">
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
          </div>
        </template>

        <el-empty v-if="!hasOutputData" :description="'暂无数据'" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import type {
  TieredPricingVo,
  TieredPricingTierVo,
  TieredPricingResolutionVo,
  TieredPricingDurationVo,
} from '../types';
import { TierType, ResolutionType, DurationType } from '../types';
const props = defineProps<{
  snapshotData: string;
}>();

const activeTab = ref('basic');
const snapshot = ref<TieredPricingVo>({});

const parseSnapshot = (data: string) => {
  try {
    snapshot.value = JSON.parse(data);
  } catch {
    snapshot.value = {};
  }
};

watch(
  () => props.snapshotData,
  (val) => {
    if (val) {
      parseSnapshot(val);
    } else {
      snapshot.value = {};
    }
  },
  { immediate: true }
);

const filterTiers = (tierType: string): TieredPricingTierVo[] => {
  return (snapshot.value.tiers || [])
    .filter((t) => t.tierType === tierType)
    .sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0));
};

const filterResolutions = (resolutionType: string): TieredPricingResolutionVo[] => {
  return (snapshot.value.resolutions || [])
    .filter((r) => r.resolutionType === resolutionType)
    .sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0));
};

const filterDurations = (durationType: string): TieredPricingDurationVo[] => {
  return (snapshot.value.durations || [])
    .filter((d) => d.durationType === durationType)
    .sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0));
};

const textInputTiers = computed(() => filterTiers(TierType.TEXT_INPUT));
const textOutputTiers = computed(() => filterTiers(TierType.TEXT_OUTPUT));
const videoInputTiers = computed(() => filterTiers(TierType.VIDEO_INPUT));
const voiceOutputTiers = computed(() => filterTiers(TierType.VOICE_OUTPUT));
const imageOutputTiers = computed(() => filterTiers(TierType.IMAGE_OUTPUT));
const videoOutputTiers = computed(() => filterTiers(TierType.VIDEO_OUTPUT));
const embeddingInputTiers = computed(() => filterTiers(TierType.EMBEDDING_INPUT));
const embeddingOutputTiers = computed(() => filterTiers(TierType.EMBEDDING_OUTPUT));

const imageOutputResolutions = computed(() => filterResolutions(ResolutionType.IMAGE_OUTPUT));
const videoOutputResolutions = computed(() => filterResolutions(ResolutionType.VIDEO_OUTPUT));

const videoOutputDurations = computed(() => filterDurations(DurationType.VIDEO_OUTPUT));

const hasInputData = computed(() => {
  return textInputTiers.value.length > 0 || videoInputTiers.value.length > 0;
});

const hasOutputData = computed(() => {
  return (
    textOutputTiers.value.length > 0 ||
    voiceOutputTiers.value.length > 0 ||
    imageOutputTiers.value.length > 0 ||
    videoOutputTiers.value.length > 0 ||
    embeddingOutputTiers.value.length > 0 ||
    imageOutputResolutions.value.length > 0 ||
    videoOutputResolutions.value.length > 0 ||
    videoOutputDurations.value.length > 0
  );
});

const hasPrevOutputSection = computed(() => {
  return textOutputTiers.value.length > 0;
});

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
</script>

<style scoped>
.snapshot-viewer {
  width: 100%;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.sub-section {
  margin-bottom: 16px;
}

.sub-section-title {
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 8px;
}
</style>
