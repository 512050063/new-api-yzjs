<template>
  <el-drawer
    :model-value="props.modelValue"
    @update:model-value="(v) => emit('update:modelValue', v)"
    size="680px"
    direction="rtl"
    :destroy-on-close="true"
    title=""
  >
    <template #header>
      <div class="flex flex-col gap-3 pr-8">
        <div class="flex items-start justify-between gap-4">
          <div class="flex items-start gap-3 min-w-0 flex-1">
            <img
              v-if="innerCurrent?.modelIcon"
              :src="innerCurrent.modelIcon"
              :alt="innerCurrent.modelName"
              class="w-16 h-16 rounded-xl object-cover bg-white shadow-sm border border-gray-100"
            />
            <div
              v-else
              class="w-16 h-16 rounded-xl bg-gradient-to-br from-indigo-400 to-violet-500 text-white flex items-center justify-center font-bold text-2xl shadow-sm shrink-0"
            >{{ fallbackLetter }}</div>
            <div class="flex-1 min-w-0">
              <h2
                class="text-xl font-bold truncate"
                :title="innerCurrent?.modelName"
              >{{ innerCurrent?.modelName ?? '-' }}</h2>
              <div class="mt-2">
                <span
                  class="font-mono text-xs bg-gray-100/700 rounded px-2 py-1"
                  :title="innerCurrent?.modelId"
                >{{ innerCurrent?.modelId ?? '-' }}</span>
              </div>
            </div>
          </div>
          <div class="flex items-center gap-2 shrink-0">
            <el-button size="small" @click="handleCopyId" :disabled="detailLoading">
              <el-icon style="margin-right: 4px"><DocumentCopy /></el-icon>
              {{ '复制 model_id' }}
            </el-button>
            <el-button size="small" type="primary" @click="handleCopyCurl" :disabled="detailLoading">
              <el-icon style="margin-right: 4px"><Link /></el-icon>
              {{ '复制 cURL' }}
            </el-button>
          </div>
        </div>
        <div class="flex items-center gap-2 text-sm text-gray-500">
          <span class="inline-flex items-center gap-1">
            <el-icon size="12"><OfficeBuilding /></el-icon>
            <span>{{ innerCurrent?.supplierName ?? '-' }}</span>
          </span>
          <template v-if="innerCurrent?.modelVersion">
            <span class="text-gray-300">|</span>
            <span>v{{ innerCurrent.modelVersion }}</span>
          </template>
          <span class="text-gray-300">|</span>
          <span>{{ fmtDateTime(innerCurrent?.updatedAt ?? innerCurrent?.createdAt) }}</span>
        </div>
      </div>
    </template>

    <div class="pt-2" v-loading="detailLoading" element-loading-text="Loading...">
      <el-tabs v-model="activeTab" default-active="compare">
        <el-tab-pane :label="'官方对比'" name="compare">
          <el-alert
            v-if="!officialCurrent"
            type="info"
            :closable="false"
            class="mb-4"
            :title="'暂无官方参考定价'"
            :description="'可在「阶梯定价管理」中为该模型关联官方定价，或在「官方模型定价」中补充官方数据。'"
            show-icon
          />
          <template v-else>
            <el-alert
              v-if="pricingUnitDiff"
              type="info"
              :closable="false"
              class="mb-4"
              title="计价单位不同"
              description="官方定价按量（/M Token），平台定价按次（/次），价格不可直接比较。"
              show-icon
            />
            <el-alert
              v-else
              :type="linkedExplicitly ? 'success' : 'warning'"
              :closable="false"
              class="mb-4"
              :title="linkedExplicitly ? '已显式关联官方定价' : '按 model_id / model_name 自动匹配官方定价'"
              :description="linkedExplicitly ? '平台定价通过 official_ref_id 指向该官方定价记录。' : '未显式关联，当前官方列为自动匹配结果。'"
              show-icon
            />
            <div class="text-sm font-medium mb-3">主字段对比</div>
            <el-table :data="compareMainRows" size="small" border>
              <el-table-column :label="'对比项'" min-width="120">
                <template #default="{ row }">{{ row.label }}</template>
              </el-table-column>
              <el-table-column :label="'平台定价'" min-width="160">
                <template #default="{ row }">
                  <span :class="row.changed ? 'text-orange-600 font-medium' : ''">{{ row.platform }}</span>
                </template>
              </el-table-column>
              <el-table-column :label="'官方定价'" min-width="160">
                <template #default="{ row }">
                  <span :class="row.changed ? 'text-orange-600 font-medium' : ''">{{ row.official }}</span>
                </template>
              </el-table-column>
            </el-table>
            <template v-if="compareTierRows.length > 0">
              <div class="text-sm font-medium mb-3 mt-6">阶梯单价对比</div>
              <el-table :data="compareTierRows" size="small" border>
                <el-table-column :label="'阶梯'" min-width="120">
                  <template #default="{ row }">{{ row.label }}</template>
                </el-table-column>
                <el-table-column :label="'平台单价'" min-width="160">
                  <template #default="{ row }">
                    <span :class="row.changed ? 'text-orange-600 font-medium' : ''">{{ row.platform }}</span>
                  </template>
                </el-table-column>
                <el-table-column :label="'官方单价'" min-width="160">
                  <template #default="{ row }">
                    <span :class="row.changed ? 'text-orange-600 font-medium' : ''">{{ row.official }}</span>
                  </template>
                </el-table-column>
              </el-table>
            </template>
            <template v-if="compareRuleRows.length > 0">
              <div class="text-sm font-medium mb-3 mt-6">费率规则对比</div>
              <el-table :data="compareRuleRows" size="small" border>
                <el-table-column :label="'规则类型'" min-width="120">
                  <template #default="{ row }">{{ row.label }}</template>
                </el-table-column>
                <el-table-column :label="'规则范围'" min-width="180">
                  <template #default="{ row }">{{ row.spec }}</template>
                </el-table-column>
                <el-table-column :label="'平台费率系数'" min-width="140">
                  <template #default="{ row }">
                    <span :class="row.changed ? 'text-orange-600 font-medium' : ''">{{ row.platform }}</span>
                  </template>
                </el-table-column>
                <el-table-column :label="'官方费率系数'" min-width="140">
                  <template #default="{ row }">
                    <span :class="row.changed ? 'text-orange-600 font-medium' : ''">{{ row.official }}</span>
                  </template>
                </el-table-column>
              </el-table>
            </template>
          </template>
        </el-tab-pane>

        <el-tab-pane :label="'阶梯定价'" name="tiers">
          <template v-if="tierGroupsKeys.length > 0">
            <div v-for="(tierType, idx) in tierGroupsKeys" :key="'tier-group-' + idx" class="mb-6 last:mb-0">
              <div class="text-sm font-medium mb-3" :title="tierType">{{ translateIoType(tierType) }}</div>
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
            </div>
          </template>
          <el-empty v-else :description="'暂无数据'" :image-size="80" />
        </el-tab-pane>

        <el-tab-pane :label="'分辨率档位'" name="resolutions">
          <template v-if="hasAnyResolutions">
            <template v-if="resolutionGroups.image_output.length > 0">
              <div class="mb-6">
                <div class="text-sm font-medium mb-3">{{ translateIoType('image_output') }}</div>
                <el-table :data="resolutionGroups.image_output" size="small" border stripe>
                  <el-table-column :label="'档位名称'">
                    <template #default="{ row }">
                      {{ row.tierName ?? '-' }}
                    </template>
                  </el-table-column>
                  <el-table-column :label="'分辨率'" width="160">
                    <template #default="{ row }">
                      {{ (row.width != null && row.height != null) ? (row.width + '×' + row.height) : '-' }}
                    </template>
                  </el-table-column>
                  <el-table-column :label="'溢价系数'" width="120">
                    <template #default="{ row }">
                      {{ row.priceMultiplier != null ? '×' + fmtNum(row.priceMultiplier, 2) : '-' }}
                    </template>
                  </el-table-column>
                  <el-table-column :label="'固定单价'">
                    <template #default="{ row }">
                      {{ row.fixedPrice != null ? '¥' + fmtNum(row.fixedPrice, 4) : '-' }}
                    </template>
                  </el-table-column>
                  <el-table-column :label="'单张价格'">
                    <template #default="{ row }">
                      {{ row.pricePerImage != null ? '¥' + fmtNum(row.pricePerImage, 4) + '/张' : '-' }}
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </template>
            <template v-if="resolutionGroups.video_input.length > 0">
              <div class="mb-6">
                <div class="text-sm font-medium mb-3">{{ translateIoType('video_input') }}</div>
                <el-table :data="resolutionGroups.video_input" size="small" border stripe>
                  <el-table-column :label="'档位名称'">
                    <template #default="{ row }">
                      {{ row.tierName ?? '-' }}
                    </template>
                  </el-table-column>
                  <el-table-column :label="'分辨率'" width="160">
                    <template #default="{ row }">
                      {{ (row.width != null && row.height != null) ? (row.width + '×' + row.height) : '-' }}
                    </template>
                  </el-table-column>
                  <el-table-column :label="'溢价系数'" width="120">
                    <template #default="{ row }">
                      {{ row.priceMultiplier != null ? '×' + fmtNum(row.priceMultiplier, 2) : '-' }}
                    </template>
                  </el-table-column>
                  <el-table-column :label="'固定单价'">
                    <template #default="{ row }">
                      {{ row.fixedPrice != null ? '¥' + fmtNum(row.fixedPrice, 4) : '-' }}
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </template>
            <template v-if="resolutionGroups.video_output.length > 0">
              <div>
                <div class="text-sm font-medium mb-3">{{ translateIoType('video_output') }}</div>
                <el-table :data="resolutionGroups.video_output" size="small" border stripe>
                  <el-table-column :label="'档位名称'">
                    <template #default="{ row }">
                      {{ row.tierName ?? '-' }}
                    </template>
                  </el-table-column>
                  <el-table-column :label="'分辨率'" width="160">
                    <template #default="{ row }">
                      {{ (row.width != null && row.height != null) ? (row.width + '×' + row.height) : '-' }}
                    </template>
                  </el-table-column>
                  <el-table-column :label="'溢价系数'" width="120">
                    <template #default="{ row }">
                      {{ row.priceMultiplier != null ? '×' + fmtNum(row.priceMultiplier, 2) : '-' }}
                    </template>
                  </el-table-column>
                  <el-table-column :label="'固定单价'">
                    <template #default="{ row }">
                      {{ row.fixedPrice != null ? '¥' + fmtNum(row.fixedPrice, 4) : '-' }}
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </template>
          </template>
          <el-empty v-else :description="'暂无数据'" :image-size="80" />
        </el-tab-pane>

        <el-tab-pane :label="'时长档位'" name="durations">
          <template v-if="hasAnyDurations">
            <template v-if="durationGroups.video_input.length > 0">
              <div class="mb-6">
                <div class="text-sm font-medium mb-3">{{ translateIoType('video_input') }}</div>
                <el-table :data="durationGroups.video_input" size="small" border stripe>
                  <el-table-column :label="'区间 (秒)'" width="180">
                    <template #default="{ row }">
                      <template v-if="row.minSeconds != null || row.maxSeconds != null">
                        <template v-if="row.maxSeconds === -1">
                          >{{ row.minSeconds }}s
                        </template>
                        <template v-else>
                          {{ row.minSeconds }}s ~ {{ row.maxSeconds }}s
                        </template>
                      </template>
                      <span v-else>-</span>
                    </template>
                  </el-table-column>
                  <el-table-column :label="'溢价系数'" width="120">
                    <template #default="{ row }">
                      {{ row.priceMultiplier != null ? '×' + fmtNum(row.priceMultiplier, 2) : '-' }}
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </template>
            <template v-if="durationGroups.video_output.length > 0">
              <div>
                <div class="text-sm font-medium mb-3">{{ translateIoType('video_output') }}</div>
                <el-table :data="durationGroups.video_output" size="small" border stripe>
                  <el-table-column :label="'区间 (秒)'" width="180">
                    <template #default="{ row }">
                      <template v-if="row.minSeconds != null || row.maxSeconds != null">
                        <template v-if="row.maxSeconds === -1">
                          >{{ row.minSeconds }}s
                        </template>
                        <template v-else>
                          {{ row.minSeconds }}s ~ {{ row.maxSeconds }}s
                        </template>
                      </template>
                      <span v-else>-</span>
                    </template>
                  </el-table-column>
                  <el-table-column :label="'溢价系数'" width="120">
                    <template #default="{ row }">
                      {{ row.priceMultiplier != null ? '×' + fmtNum(row.priceMultiplier, 2) : '-' }}
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </template>
          </template>
          <el-empty v-else :description="'暂无数据'" :image-size="80" />
        </el-tab-pane>

        <el-tab-pane :label="'费率规则'" name="rateRules">
          <el-alert
            type="info"
            :closable="false"
            class="mb-4"
            :title="'动态费率'"
            :description="'命中时间/日期规则时，在基础费率上乘以对应系数；日期优先规则命中时，仅按其系数计算。'"
            show-icon
          />
          <el-table v-if="rateRules.length > 0" :data="rateRules" size="small" border stripe>
            <el-table-column :label="'序号'" width="60" align="center">
              <template #default="{ $index }">{{ $index + 1 }}</template>
            </el-table-column>
            <el-table-column :label="'规则类型'" min-width="140">
              <template #default="{ row }">{{ formatRuleType(row.ruleType) }}</template>
            </el-table-column>
            <el-table-column :label="'规则名称'" min-width="130">
              <template #default="{ row }">{{ row.ruleName || '-' }}</template>
            </el-table-column>
            <el-table-column :label="'时间/日期区间'" min-width="180">
              <template #default="{ row }">{{ formatRuleRange(row) }}</template>
            </el-table-column>
            <el-table-column :label="'费率系数'" width="120" align="right">
              <template #default="{ row }">{{ row.rateMultiplier != null ? '×' + fmtNum(row.rateMultiplier, 4) : '-' }}</template>
            </el-table-column>
            <el-table-column :label="'优先级'" width="90" align="right">
              <template #default="{ row }">{{ row.priority != null ? row.priority : '-' }}</template>
            </el-table-column>
            <el-table-column :label="'状态'" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '启用' : '停用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column :label="'备注'" min-width="150">
              <template #default="{ row }">{{ row.remark || '-' }}</template>
            </el-table-column>
          </el-table>
          <el-empty v-else :description="'暂无费率规则'" :image-size="80" />
        </el-tab-pane>

        <el-tab-pane :label="'基础信息'" name="basic">
          <el-descriptions class="plaza-basic-desc" :column="1" border size="small">
            <el-descriptions-item :label="'定价ID'">
              {{ innerCurrent?.id != null ? innerCurrent.id : '-' }}
            </el-descriptions-item>
            <el-descriptions-item :label="'模型名称'">
              {{ innerCurrent?.modelName ?? '-' }}
            </el-descriptions-item>
            <el-descriptions-item :label="'模型ID'">
              <code class="font-mono bg-gray-100/700 px-1.5 py-0.5 rounded">{{ innerCurrent?.modelId ?? '-' }}</code>
            </el-descriptions-item>
            <el-descriptions-item :label="'模型品类'">
              {{ translateCategory(innerCurrent?.modelCategory) }}
            </el-descriptions-item>
            <el-descriptions-item :label="'模型版本'">
              {{ innerCurrent?.modelVersion ?? '-' }}
            </el-descriptions-item>
            <el-descriptions-item :label="'业务场景'">
              <span class="whitespace-pre-wrap">{{ innerCurrent?.businessScenario ?? '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item :label="'供应商名称'">
              {{ innerCurrent?.supplierName ?? '-' }}
            </el-descriptions-item>
            <el-descriptions-item :label="'定价状态'">
              <template v-if="innerCurrent?.pricingStatus != null">
                <el-tag v-if="innerCurrent.pricingStatus === '1' || innerCurrent.pricingStatus === 1" type="success">
                  {{ '启用' }}
                </el-tag>
                <el-tag v-else type="info">
                  {{ '停用' }}
                </el-tag>
              </template>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item :label="'定价模式'">
              {{ translatePricingMode(innerCurrent?.pricingMode) }}
            </el-descriptions-item>
            <el-descriptions-item :label="'计费模式'">
              <template v-if="innerCurrent?.billingMode">
                {{ translateBillingMode(innerCurrent.billingMode) }}
              </template>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item :label="'按次单价'">
              <template v-if="innerCurrent?.perCallPrice != null">
                ¥{{ fmtNum(innerCurrent.perCallPrice, 4) }}
              </template>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item :label="'生效时间'">
              {{ fmtDateTime(innerCurrent?.effectiveTime) }}
            </el-descriptions-item>
            <el-descriptions-item :label="'失效时间'">
              {{ fmtDateTime(innerCurrent?.expireTime) }}
            </el-descriptions-item>
            <el-descriptions-item :label="'模型Logo'">
              <a v-if="innerCurrent?.modelIcon" :href="innerCurrent.modelIcon" target="_blank">
                <img
                  :src="innerCurrent.modelIcon"
                  :alt="innerCurrent.modelName"
                  class="w-[100px] h-[100px] rounded-lg object-cover bg-white border border-gray-200 cursor-pointer hover:opacity-80 transition-opacity"
                />
              </a>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item :label="'上下文长度'">
              <template v-if="innerCurrent?.contextLength != null">
                {{ fmtM(innerCurrent.contextLength) }}
              </template>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item :label="'输入模态'">
              <template v-if="splitModalities(innerCurrent?.inputModalities).length > 0">
                <el-tag
                  v-for="(m, idx) in splitModalities(innerCurrent?.inputModalities)"
                  :key="'input-mod-' + idx"
                  size="small"
                  class="mr-1 mb-1"
                  :title="m"
                >{{ translateModality(m) }}</el-tag>
              </template>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item :label="'输出模态'">
              <template v-if="splitModalities(innerCurrent?.outputModalities).length > 0">
                <el-tag
                  v-for="(m, idx) in splitModalities(innerCurrent?.outputModalities)"
                  :key="'output-mod-' + idx"
                  size="small"
                  class="mr-1 mb-1"
                  :title="m"
                >{{ translateModality(m) }}</el-tag>
              </template>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item :label="'能力标签'">
              <template v-if="splitModalities(innerCurrent?.capabilities).length > 0">
                <el-tag
                  v-for="(c, idx) in splitModalities(innerCurrent?.capabilities)"
                  :key="'cap-' + idx"
                  size="small"
                  class="mr-1 mb-1"
                  :title="c"
                >{{ translateCapability(c) }}</el-tag>
              </template>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item :label="'单次批量上限'">
              <template v-if="Number(innerCurrent?.batchLimit) > 0">
                {{ innerCurrent?.batchLimit }}
              </template>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item :label="'创建时间'">
              {{ fmtDateTime(innerCurrent?.createdAt) }}
            </el-descriptions-item>
            <el-descriptions-item :label="'更新时间'">
              {{ fmtDateTime(innerCurrent?.updatedAt) }}
            </el-descriptions-item>
            <el-descriptions-item :label="'备注'">
              <span class="whitespace-pre-wrap basic-remark-text">{{ innerCurrent?.remark ?? '-' }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
      </el-tabs>
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import { ElMessage, ElIcon } from 'element-plus';
import { DocumentCopy, OfficeBuilding, Link } from '@element-plus/icons-vue';
import type { PlazaCardModel, TieredPricingRateRuleVo, TieredPricingVo } from '../types';
import { RateRuleType } from '../types';
import { getPlazaDetail } from '../api';
import {
  fmtNum,
  fmtM,
  fmtDateTime,
  splitModalities,
  fmtTokensRange,
} from '../lib';
function snakeToCamel(s: string): string {
  return s
    .replace(/[-_]+([a-zA-Z0-9])/g, (_, c: string) => c.toUpperCase())
    .replace(/^([A-Z])/, (_, c: string) => c.toLowerCase());
}

const IO_TYPE_MAP: Record<string, string> = {
  textInput: '文本输入', textOutput: '文本输出',
  imageInput: '图片输入', imageOutput: '图片输出',
  videoInput: '视频输入', videoOutput: '视频输出',
  audioInput: '音频输入', audioOutput: '音频输出',
  fileInput: '文件输入', fileOutput: '文件输出',
  promptTokens: '提示词 Tokens', completionTokens: '生成 Tokens',
  cachedTokens: '缓存 Tokens',
};

const MODALITY_MAP: Record<string, string> = {
  text: '文本', image: '图片', audio: '音频',
  video: '视频', file: '文件',
};

const CAPABILITY_MAP: Record<string, string> = {
  functionCalling: '函数调用', tools: '工具调用', vision: '视觉理解',
  audio: '音频理解', embeddings: '嵌入向量', streaming: '流式输出',
  search: '联网搜索', retrieval: '知识库检索', codeInterpreter: '代码解释器',
  reasoning: '深度推理', longContext: '长上下文', webSearch: '网页搜索',
  imageGeneration: '图片生成', voiceSynthesis: '语音合成',
  speechRecognition: '语音识别', textModeration: '文本审核', imageModeration: '图片审核',
};

function translateIoType(raw: string | null | undefined): string {
  if (!raw) return '-';
  const key = snakeToCamel(raw);
  return IO_TYPE_MAP[key] ?? raw.replace(/_/g, ' ');
}

function translateModality(raw: string | null | undefined): string {
  if (!raw) return '-';
  return MODALITY_MAP[raw.toLowerCase()] ?? raw;
}

function translateCapability(raw: string | null | undefined): string {
  if (!raw) return '-';
  const key = snakeToCamel(raw);
  return CAPABILITY_MAP[key] ?? raw.replace(/_/g, ' ');
}

const props = defineProps<{
  modelValue: boolean;
  current: PlazaCardModel | null;
}>();
const emit = defineEmits<{
  (e: 'update:modelValue', v: boolean): void;
}>();

const activeTab = ref('compare');
const detailLoading = ref(false);
const innerCurrent = ref<PlazaCardModel | null>(null);

const CATEGORY_MAP: Record<string, string> = {
  text: '文本', vision: '视觉', voice: '语音', embedding: '嵌入',
};

const PRICING_MODE_MAP: Record<string, string> = {
  single: '单一价', tiered: '阶梯价', per_call: '按次计费',
};

const BILLING_MODE_MAP: Record<string, string> = {
  progressive: '分段累进', flat: '全额阶梯',
};

const fallbackLetter = computed(() =>
  (innerCurrent.value?.modelName ?? innerCurrent.value?.modelId ?? props.current?.modelName ?? props.current?.modelId ?? 'M').charAt(0).toUpperCase());

const tierGroups = computed<Record<string, PlazaCardModel['tiers']>>(() => {
  const groups: Record<string, PlazaCardModel['tiers']> = {};
  const tiers = innerCurrent.value?.tiers ?? [];
  for (const t of tiers) {
    const key = t.tierType ?? 'unknown';
    if (!groups[key]) groups[key] = [];
    groups[key]!.push(t);
  }
  for (const key of Object.keys(groups)) {
    groups[key]!.sort((a, b) => {
      const sa = a.sortOrder ?? 0;
      const sb = b.sortOrder ?? 0;
      return sa - sb;
    });
  }
  return groups;
});

const tierGroupsKeys = computed<string[]>(() => Object.keys(tierGroups.value));

const resolutionGroups = computed<{
  image_output: NonNullable<PlazaCardModel['resolutions']>;
  video_input: NonNullable<PlazaCardModel['resolutions']>;
  video_output: NonNullable<PlazaCardModel['resolutions']>;
}>(() => {
  const resolutions = innerCurrent.value?.resolutions ?? [];
  return {
    image_output: resolutions.filter(r => (r.resolutionType ?? '').toLowerCase() === 'image_output'),
    video_input: resolutions.filter(r => (r.resolutionType ?? '').toLowerCase() === 'video_input'),
    video_output: resolutions.filter(r => (r.resolutionType ?? '').toLowerCase() === 'video_output'),
  };
});

const hasAnyResolutions = computed(() =>
  resolutionGroups.value.image_output.length > 0 ||
  resolutionGroups.value.video_input.length > 0 ||
  resolutionGroups.value.video_output.length > 0);

const durationGroups = computed<{
  video_input: NonNullable<PlazaCardModel['durations']>;
  video_output: NonNullable<PlazaCardModel['durations']>;
}>(() => {
  const durations = innerCurrent.value?.durations ?? [];
  return {
    video_input: durations.filter(d => (d.durationType ?? '').toLowerCase() === 'video_input'),
    video_output: durations.filter(d => (d.durationType ?? '').toLowerCase() === 'video_output'),
  };
});

const hasAnyDurations = computed(() =>
  durationGroups.value.video_input.length > 0 ||
  durationGroups.value.video_output.length > 0);

const rateRules = computed(() =>
  [...(innerCurrent.value?.rateRules ?? [])].sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0))
);

const officialCurrent = computed<TieredPricingVo | null>(() =>
  innerCurrent.value?.official ?? null
);

const linkedExplicitly = computed<boolean>(() =>
  innerCurrent.value?.linkedExplicitly ?? false
);

// 计价单位是否不同（按量 vs 按次）
const pricingUnitDiff = computed<boolean>(() => {
  const p = innerCurrent.value;
  const o = officialCurrent.value;
  if (!p || !o) return false;
  return p.pricingMode !== o.pricingMode;
});

interface CompareRow {
  label: string;
  platform: string;
  official: string;
  changed: boolean;
}

const compareMainRows = computed<CompareRow[]>(() => {
  const p = innerCurrent.value;
  const o = officialCurrent.value;
  const rows: CompareRow[] = [];
  const add = (label: string, platform: string, official: string) => {
    rows.push({ label, platform, official, changed: platform !== official });
  };

  add('定价模式', translatePricingMode(p?.pricingMode), translatePricingMode(o?.pricingMode));
  add('计费模式', translateBillingMode(p?.billingMode), translateBillingMode(o?.billingMode));
  add(
    '按次单价',
    p?.perCallPrice != null ? `¥${fmtNum(p.perCallPrice, 4)} /次` : '-',
    o?.perCallPrice != null ? `¥${fmtNum(o.perCallPrice, 4)} /次` : '-'
  );
  add(
    '上下文长度',
    p?.contextLength != null ? fmtM(p.contextLength) : '-',
    o?.contextLength != null ? fmtM(o.contextLength) : '-'
  );
  add('供应商', p?.supplierName ?? '-', o?.supplierName ?? '-');
  add('模型品类', translateCategory(p?.modelCategory), translateCategory(o?.modelCategory));

  return rows;
});

const compareTierRows = computed<CompareRow[]>(() => {
  const p = innerCurrent.value;
  const o = officialCurrent.value;
  if (!o) return [];
  
  // 计价单位不同时，不显示价格对比
  if (p?.pricingMode !== o.pricingMode) return [];

  const merged = new Map<string, { platform: number | null; official: number | null }>();
  for (const t of p?.tiers ?? []) {
    const tt = t.tierType ?? '';
    if (!tt) continue;
    const entry = merged.get(tt) ?? { platform: null, official: null };
    if (entry.platform == null) entry.platform = t.unitPrice ?? null;
    merged.set(tt, entry);
  }
  for (const t of o.tiers ?? []) {
    const tt = t.tierType ?? '';
    if (!tt) continue;
    const entry = merged.get(tt) ?? { platform: null, official: null };
    if (entry.official == null) entry.official = t.unitPrice ?? null;
    merged.set(tt, entry);
  }

  const priority = (tt: string) => (tt === 'text_input' ? 0 : tt === 'text_output' ? 1 : 999);
  const keys = [...merged.keys()].sort((a, b) => {
    const pa = priority(a);
    const pb = priority(b);
    if (pa !== pb) return pa - pb;
    return a.localeCompare(b);
  });

  return keys.map(tt => {
    const e = merged.get(tt)!;
    return {
      label: translateIoType(tt),
      platform: e.platform != null ? `¥${fmtNum(e.platform, 4)} /M` : '-',
      official: e.official != null ? `¥${fmtNum(e.official, 4)} /M` : '-',
      changed: e.platform !== e.official,
    };
  });
});

interface CompareRuleRow {
  label: string;
  spec: string;
  platform: string;
  official: string;
  changed: boolean;
}

function buildRuleKey(r: TieredPricingRateRuleVo): string {
  const rt = r.ruleType ?? '';
  let range = '';
  if (rt === RateRuleType.TIME_SLOT) {
    range = `${r.startTime ?? ''}-${r.endTime ?? ''}`;
  } else if (rt === RateRuleType.DATE_PRIORITY || rt === RateRuleType.DATE_REGULAR) {
    range = `${r.startDate ?? ''}-${r.endDate ?? ''}`;
  }
  return `${rt}__${range}`;
}

const compareRuleRows = computed<CompareRuleRow[]>(() => {
  const p = innerCurrent.value;
  const o = officialCurrent.value;
  if (!o) return [];

  const merged = new Map<string, { platform: TieredPricingRateRuleVo | null; official: TieredPricingRateRuleVo | null }>();
  for (const r of p?.rateRules ?? []) {
    const key = buildRuleKey(r);
    const entry = merged.get(key) ?? { platform: null, official: null };
    if (entry.platform == null) entry.platform = r;
    merged.set(key, entry);
  }
  for (const r of o.rateRules ?? []) {
    const key = buildRuleKey(r);
    const entry = merged.get(key) ?? { platform: null, official: null };
    if (entry.official == null) entry.official = r;
    merged.set(key, entry);
  }

  const priority = (rt: string | undefined) => {
    if (rt === RateRuleType.TIME_SLOT) return 0;
    if (rt === RateRuleType.DATE_PRIORITY) return 1;
    if (rt === RateRuleType.DATE_REGULAR) return 2;
    return 999;
  };
  const keys = [...merged.keys()].sort((a, b) => {
    const ka = a.split('__')[0];
    const kb = b.split('__')[0];
    const pa = priority(ka);
    const pb = priority(kb);
    if (pa !== pb) return pa - pb;
    return a.localeCompare(b);
  });

  return keys.map(key => {
    const e = merged.get(key)!;
    const rt = e.platform?.ruleType ?? e.official?.ruleType ?? null;
    return {
      label: formatRuleType(rt),
      spec: formatRuleRange(e.platform ?? e.official)!,
      platform: e.platform?.rateMultiplier != null ? `×${fmtNum(e.platform.rateMultiplier, 4)}` : '-',
      official: e.official?.rateMultiplier != null ? `×${fmtNum(e.official.rateMultiplier, 4)}` : '-',
      changed: e.platform?.rateMultiplier !== e.official?.rateMultiplier,
    };
  });
});

async function fetchDetail(id: number) {
  detailLoading.value = true;
  try {
    const res = await getPlazaDetail(id);
    if (res?.data) {
      innerCurrent.value = {
        ...res.data,
        official: props.current?.official ?? null,
        linkedExplicitly: props.current?.linkedExplicitly ?? false,
      } as PlazaCardModel;
    }
  } catch (e: unknown) {
    console.error('[ModelPlazaDrawer] getPricingById 失败:', e);
    ElMessage.error('获取列表失败');
  } finally {
    detailLoading.value = false;
  }
}

watch(
  [() => props.modelValue, () => props.current?.id],
  ([visible, id]) => {
    if (visible && id != null) {
      innerCurrent.value = props.current;
      fetchDetail(Number(id));
    } else if (!visible) {
      innerCurrent.value = null;
      detailLoading.value = false;
    }
  },
  { immediate: true }
);

function translateCategory(category: string | null | undefined): string {
  const key = CATEGORY_MAP[category?.toLowerCase() ?? ''];
  return key ? key : (category ?? '-');
}

function translatePricingMode(mode: string | null | undefined): string {
  const key = PRICING_MODE_MAP[mode?.toLowerCase() ?? ''];
  return key ? key : (mode ?? '-');
}

function translateBillingMode(mode: string | null | undefined): string {
  const key = BILLING_MODE_MAP[mode?.toLowerCase() ?? ''];
  return key ? key : (mode ?? '-');
}

function formatRuleType(ruleType: string | null | undefined): string {
  const map: Record<string, string> = {
    [RateRuleType.TIME_SLOT]: '时间段费率',
    [RateRuleType.DATE_PRIORITY]: '特殊日期费率',
    [RateRuleType.DATE_REGULAR]: '常规日期范围费率',
  };
  return map[ruleType ?? ''] ?? ruleType ?? '-';
}

function formatRuleRange(row: TieredPricingRateRuleVo): string {
  if (row.ruleType === RateRuleType.TIME_SLOT) {
    return `${row.startTime ?? '-'} ~ ${row.endTime ?? '-'}`;
  }
  if (row.ruleType === RateRuleType.DATE_PRIORITY || row.ruleType === RateRuleType.DATE_REGULAR) {
    return `${row.startDate ?? '-'} ~ ${row.endDate ?? '-'}`;
  }
  return '-';
}

function buildCurl(m: PlazaCardModel | null): string {
  if (!m) return '';
  const category = (m.modelCategory ?? 'text').toLowerCase();
  const origin = typeof window !== 'undefined' ? window.location.origin : 'https://example.com';
  const baseUrl = `${origin}/v1`;
  let endpoint = '/chat/completions';
  let body: Record<string, unknown> = { model: m.modelId };
  if (category === 'embedding') {
    endpoint = '/embeddings';
    body = { model: m.modelId, input: 'Hello world' };
  } else if (category === 'vision') {
    endpoint = '/chat/completions';
    body = {
      model: m.modelId,
      messages: [{
        role: 'user',
        content: [
          { type: 'text', text: '描述这张图片' },
          { type: 'image_url', image_url: { url: 'https://example.com/demo.jpg' } },
        ],
      }],
    };
  } else if (category === 'voice' || category === 'audio') {
    endpoint = '/audio/transcriptions';
    body = { model: m.modelId, file: '@/path/to/audio.mp3' };
  } else {
    body = {
      model: m.modelId,
      messages: [{ role: 'user', content: 'Hello' }],
    };
  }
  const curl = `curl -X POST ${baseUrl}${endpoint} \\
  -H "Authorization: Bearer YOUR_API_KEY" \\
  -H "Content-Type: application/json" \\
  -d '${JSON.stringify(body, null, 2).replace(/'/g, "'\\''")}'`;
  return curl;
}

function fallbackCopy(text: string) {
  const ta = document.createElement('textarea');
  ta.value = text;
  ta.style.position = 'fixed';
  ta.style.opacity = '0';
  document.body.appendChild(ta);
  ta.select();
  try {
    const ok = document.execCommand('copy');
    if (!ok) throw new Error('execCommand failed');
  } finally {
    document.body.removeChild(ta);
  }
}

async function handleCopyId() {
  const id = innerCurrent.value?.modelId ?? '';
  if (!id) {
    ElMessage.warning('modelId 为空');
    return;
  }
  try {
    if (navigator.clipboard && window.isSecureContext) {
      await navigator.clipboard.writeText(id);
    } else {
      fallbackCopy(id);
    }
    ElMessage.success('已复制 model_id');
  } catch {
    try {
      fallbackCopy(id);
      ElMessage.success('已复制 model_id');
    } catch {
      ElMessage.error('复制失败');
    }
  }
}

async function handleCopyCurl() {
  const curl = buildCurl(innerCurrent.value);
  if (!curl) {
    ElMessage.warning('生成 cURL 失败');
    return;
  }
  try {
    if (navigator.clipboard && window.isSecureContext) {
      await navigator.clipboard.writeText(curl);
    } else {
      fallbackCopy(curl);
    }
    ElMessage.success('已复制 cURL');
  } catch {
    try {
      fallbackCopy(curl);
      ElMessage.success('已复制 cURL');
    } catch {
      ElMessage.error('复制失败');
    }
  }
}
</script>

<style scoped>
.plaza-basic-desc {
  width: 100%;
  table-layout: fixed;
}

.plaza-basic-desc :deep(.el-descriptions__body) {
  table-layout: fixed;
  width: 100%;
}

.plaza-basic-desc :deep(.el-descriptions__label) {
  width: 140px !important;
  min-width: 140px !important;
  max-width: 140px !important;
  background-color: var(--el-fill-color-light, #f5f7fa);
  color: var(--el-text-color-regular, #606266);
  font-weight: 500;
  text-align: left;
  vertical-align: top;
  white-space: normal !important;
  word-break: break-word;
  line-height: 1.6;
  padding: 10px 12px !important;
}

.plaza-basic-desc :deep(.el-descriptions__content) {
  white-space: normal !important;
  word-break: break-word !important;
  overflow-wrap: anywhere;
  vertical-align: top;
  line-height: 1.6;
  padding: 10px 12px !important;
  min-height: 24px;
}

.plaza-basic-desc :deep(.el-descriptions__cell) {
  vertical-align: top;
}

.basic-remark-text {
  display: block;
  max-width: 100%;
  overflow-wrap: anywhere;
  word-break: break-word;
  white-space: pre-wrap;
  line-height: 1.6;
}
</style>
