<template>
  <div class="tiered-pricing-form">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="120px"
      :disabled="disabled"
    >
      <el-tabs v-model="activeTab">
        <el-tab-pane :label="'基础信息'" name="basic">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item
                :label="'关联渠道'"
                prop="channelId"
                :rules="{ required: true, message: '请选择关联渠道', trigger: 'change' }"
              >
                <el-select
                  v-model="formData.channelId"
                  filterable
                  :loading="channelOptionsLoading"
                  :placeholder="channelOptionsLoading ? '渠道列表加载中...' : '选择渠道'"
                  style="width: 100%"
                >
                  <el-option
                    v-for="ch in channelOptions"
                    :key="ch.id"
                    :label="ch.name"
                    :value="ch.id"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item :label="'模型名称'" prop="modelName">
                <el-input v-model="formData.modelName" :placeholder="'模型名称'" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item :label="'模型唯一ID'" prop="modelId">
                <el-input v-model="formData.modelId" :placeholder="'模型唯一ID'" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item :label="'模型品类'" prop="modelCategory">
                <el-select
                  v-model="formData.modelCategory"
                  :placeholder="'模型品类'"
                  style="width: 100%"
                  @change="handleCategoryChange"
                >
                  <el-option :label="'文本模型'" value="text" />
                  <el-option :label="'语音模型'" value="voice" />
                  <el-option :label="'视觉模型'" value="vision" />
                  <el-option :label="'向量模型'" value="embedding" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item :label="'模型版本'" prop="modelVersion">
                <el-input v-model="formData.modelVersion" :placeholder="'模型版本'" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item :label="'适用业务场景'" prop="businessScenario">
                <el-input v-model="formData.businessScenario" :placeholder="'适用业务场景'" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item :label="'供应商名称'" prop="supplierName">
                <div v-loading="supplierLoading" style="width: 100%">
                  <el-select
                    v-model="formData.supplierName"
                    :placeholder="'供应商名称'"
                    filterable
                    allow-create
                    default-first-option
                    clearable
                    style="width: 100%"
                  >
                    <el-option
                      v-for="item in supplierList"
                      :key="item"
                      :label="item"
                      :value="item"
                    />
                  </el-select>
                </div>
              </el-form-item>
            </el-col>
          </el-row>
          <el-divider content-position="left">模型展示与能力配置</el-divider>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="模型 Logo" prop="modelIcon">
                <div class="icon-upload-wrapper">
                  <el-upload
                    class="icon-uploader"
                    :action="uploadUrl"
                    :show-file-list="false"
                    :before-upload="beforeModelIconUpload"
                    :on-success="handleModelIconSuccess"
                    :on-error="handleModelIconError"
                    accept="image/*"
                  >
                    <img v-if="formData.modelIcon" :src="modelIconFullUrl" class="icon-preview" />
                    <el-icon v-else class="icon-uploader-icon"><Plus /></el-icon>
                  </el-upload>
                  <div v-if="formData.modelIcon" style="margin-top: 8px;">
                    <el-button type="danger" size="small" @click="removeModelIcon">移除</el-button>
                  </div>
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="最大上下文长度" prop="contextLength">
                <el-input-number
                  v-model="formData.contextLength"
                  :min="0"
                  :step="1000"
                  controls-position="right"
                  style="width: 100%"
                  placeholder="如 128000（128K）"
                />
                <span style="margin-left: 8px; color: #909399; font-size: 12px;">Tokens</span>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="输入模态" prop="inputModalities">
                <el-select
                  v-model="formData.inputModalities"
                  multiple
                  :multiple-limit="5"
                  placeholder="选择支持的输入模态"
                  style="width: 100%"
                  clearable
                >
                  <el-option label="文本 (text)" value="text" />
                  <el-option label="图片 (image)" value="image" />
                  <el-option label="音频 (audio)" value="audio" />
                  <el-option label="视频 (video)" value="video" />
                  <el-option label="文件 (file)" value="file" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="输出模态" prop="outputModalities">
                <el-select
                  v-model="formData.outputModalities"
                  multiple
                  :multiple-limit="5"
                  placeholder="选择支持的输出模态"
                  style="width: 100%"
                  clearable
                >
                  <el-option label="文本 (text)" value="text" />
                  <el-option label="图片 (image)" value="image" />
                  <el-option label="音频 (audio)" value="audio" />
                  <el-option label="视频 (video)" value="video" />
                  <el-option label="文件 (file)" value="file" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="能力标签" prop="capabilities">
                <el-select
                  v-model="formData.capabilities"
                  multiple
                  filterable
                  allow-create
                  default-first-option
                  placeholder="选择或创建能力标签"
                  style="width: 100%"
                  clearable
                >
                  <el-option label="工具调用 (function_calling)" value="function_calling" />
                  <el-option label="流式输出 (streaming)" value="streaming" />
                  <el-option label="高清识图 (vision)" value="vision" />
                  <el-option label="JSON模式 (json_mode)" value="json_mode" />
                  <el-option label="深度推理 (reasoning)" value="reasoning" />
                  <el-option label="工具链 (tools)" value="tools" />
                  <el-option label="系统提示词 (system_prompt)" value="system_prompt" />
                  <el-option label="联网搜索 (web_search)" value="web_search" />
                  <el-option label="代码解释器 (code_interpreter)" value="code_interpreter" />
                  <el-option label="长对话缓存 (caching)" value="caching" />
                  <el-option label="向量嵌入 (embeddings)" value="embeddings" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="单次批量上限" prop="batchLimit">
                <el-input-number
                  v-model="formData.batchLimit"
                  :min="0"
                  :step="1"
                  controls-position="right"
                  style="width: 100%"
                  placeholder="适用于视觉模型"
                />
                <span style="margin-left: 8px; color: #909399; font-size: 12px;">张/次</span>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item :label="'定价状态'" prop="pricingStatus">
                <el-radio-group v-model="formData.pricingStatus">
                  <el-radio :value="1">{{ '启用' }}</el-radio>
                  <el-radio :value="0">{{ '停用' }}</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item :label="'定价模式'" prop="pricingMode">
                <el-radio-group v-model="formData.pricingMode" @change="handlePricingModeChange">
                  <el-radio value="single">{{ '单一价' }}</el-radio>
                  <el-radio value="tiered">{{ '阶梯价' }}</el-radio>
                  <el-radio value="per_call">{{ '按次收费' }}</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item :label="'计费模式'" prop="billingMode">
                <el-radio-group v-model="formData.billingMode">
                  <el-radio value="progressive">{{ '分段累进' }}</el-radio>
                  <el-radio value="flat">{{ '全额阶梯' }}</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20" v-if="formData.pricingMode === 'per_call'">
            <el-col :span="12">
              <el-form-item :label="'按次单价'" prop="perCallPrice">
                <el-input-number
                  v-model="formData.perCallPrice"
                  :min="0"
                  :precision="6"
                  :step="0.01"
                  style="width: 100%"
                  :placeholder="'按次单价'"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item :label="'生效时间'" prop="effectiveTime">
                <el-date-picker
                  v-model="formData.effectiveTime"
                  type="datetime"
                  :placeholder="'生效时间'"
                  style="width: 100%"
                  value-format="YYYY-MM-DD HH:mm:ss"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item :label="'过期时间'" prop="expireTime">
                <el-date-picker
                  v-model="formData.expireTime"
                  type="datetime"
                  :placeholder="'过期时间'"
                  style="width: 100%"
                  value-format="YYYY-MM-DD HH:mm:ss"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item :label="'备注'" prop="remark">
            <el-input
              v-model="formData.remark"
              type="textarea"
              :rows="3"
              :placeholder="'备注'"
            />
          </el-form-item>
        </el-tab-pane>

        <el-tab-pane :label="'输入侧定价'" name="input" v-if="formData.pricingMode !== 'per_call'">
          <div class="section-title">{{ '文本输入阶梯' }}</div>
          <TierConfigTable
            v-model="textInputTiers"
            tier-type="text_input"
            :disabled="disabled"
            :show-add-button="isTieredMode"
          />

          <template v-if="formData.modelCategory === 'vision'">
            <el-divider />
            <div class="section-title">{{ '视频输入阶梯' }}</div>
            <TierConfigTable
              v-model="videoInputTiers"
              tier-type="video_input"
              :disabled="disabled"
              :show-add-button="isTieredMode"
            />
            <el-divider />
            <div class="section-title">{{ '图片输入（按张）' }}</div>
            <TierConfigTable
              v-model="imageInputTiers"
              tier-type="image_input"
              :disabled="disabled"
              :show-add-button="isTieredMode"
            />
            <el-alert
              type="info"
              :closable="false"
              style="margin-top: 12px;"
              title="按图片张数阶梯收费（输入侧）"
              description="配置 vision-image 输入图（图片理解/看图问答）每张图片在不同累计张数下的单价；单位按张计，minTokens/maxTokens 以&quot;张&quot;为单位；progressive 模式按档累进，flat 按区间匹配一张单价。"
            />
            <el-alert
              type="info"
              :closable="false"
              style="margin-top: 12px;"
              :title="'视频输入Token换算说明'"
              :description="'视频输入按帧计算，每帧转换为对应Token数后计入输入总量。'"
            />
          </template>

          <template v-if="formData.modelCategory === 'embedding'">
            <el-divider />
            <div class="section-title">{{ '向量输入阶梯' }}</div>
            <TierConfigTable
              v-model="embeddingInputTiers"
              tier-type="embedding_input"
              :disabled="disabled"
              :show-add-button="isTieredMode"
            />
          </template>
        </el-tab-pane>

        <el-tab-pane :label="'输出侧定价'" name="output" v-if="formData.pricingMode !== 'per_call'">
          <div class="section-title">{{ '文本输出阶梯' }}</div>
          <TierConfigTable
            v-model="textOutputTiers"
            tier-type="text_output"
            :disabled="disabled"
            :show-add-button="isTieredMode"
          />

          <template v-if="formData.modelCategory === 'voice'">
            <el-divider />
            <div class="section-title">{{ '语音输出阶梯' }}</div>
            <TierConfigTable
              v-model="voiceOutputTiers"
              tier-type="voice_output"
              :disabled="disabled"
              :show-add-button="isTieredMode"
            />
          </template>

          <template v-if="formData.modelCategory === 'vision'">
            <el-divider />
            <div class="section-title">{{ '图片输出' }}</div>
            <TierConfigTable
              v-model="imageOutputTiers"
              tier-type="image_output"
              :disabled="disabled"
              :show-add-button="isTieredMode"
            />
            <div class="sub-section-title" style="margin-top: 16px;">
              {{ '图片输出分辨率' }}
            </div>
            <ResolutionConfigTable
              v-model="imageOutputResolutions"
              resolution-type="image_output"
              :disabled="disabled"
            />

            <el-divider />
            <div class="section-title">{{ '视频输出' }}</div>
            <TierConfigTable
              v-model="videoOutputTiers"
              tier-type="video_output"
              :disabled="disabled"
              :show-add-button="isTieredMode"
            />
            <div class="sub-section-title" style="margin-top: 16px;">
              {{ '视频时长档位' }}
            </div>
            <DurationConfigTable
              v-model="videoOutputDurations"
              duration-type="video_output"
              :disabled="disabled"
            />
            <div class="sub-section-title" style="margin-top: 16px;">
              {{ '视频输出分辨率' }}
            </div>
            <ResolutionConfigTable
              v-model="videoOutputResolutions"
              resolution-type="video_output"
              :disabled="disabled"
            />
          </template>

          <template v-if="formData.modelCategory === 'embedding'">
            <el-divider />
            <div class="section-title">{{ '向量输出阶梯' }}</div>
            <TierConfigTable
              v-model="embeddingOutputTiers"
              tier-type="embedding_output"
              :disabled="disabled"
              :show-add-button="isTieredMode"
            />
          </template>
        </el-tab-pane>

        <el-tab-pane
          :label="'历史版本'"
          name="history"
          v-if="isEdit"
        >
          <TieredPricingHistory :pricing-id="formData.id" />
        </el-tab-pane>

        <el-tab-pane label="费率规则" name="rate-rules">
          <el-alert
            type="info"
            :closable="false"
            style="margin-bottom: 12px;"
            title="动态费率规则（可选）"
            description="按时间段 / 特殊日期 / 常规日期范围对该定价动态调整费率系数：&lt;1 打折，&gt;1 加价。同类型多条规则命中时取优先级最高的生效；特殊日期规则优先于常规日期规则；常规日期规则与时间段规则命中时系数相乘。"
          />
          <RateRuleEditor
            ref="rateRulesEditorRef"
            v-model="rateRules"
            :disabled="disabled"
          />
        </el-tab-pane>
      </el-tabs>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, defineAsyncComponent } from 'vue';
import type { FormInstance, FormRules, UploadProps } from 'element-plus';
import { ElMessage } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import request from '@/utils/axios';
import TierConfigTable from './components/TierConfigTable.vue';
import ResolutionConfigTable from './components/ResolutionConfigTable.vue';
import DurationConfigTable from './components/DurationConfigTable.vue';
import RateRuleEditor from '@/features/tiered-pricing/components/RateRuleEditor.vue';
import type {
  ChannelTieredPricingDto,
  TieredPricingTierDto,
  TieredPricingResolutionDto,
  TieredPricingDurationDto,
  TieredPricingRateRuleDto,
} from './types';
import { TierType, ResolutionType, DurationType, ModelCategory } from './types';
import { getSupplierNameList } from './api';

const uploadUrl = '/token-api/minio/upload';
const minioBaseUrl = import.meta.env.VITE_MINIO_BASE_URL || 'http://localhost:9000';

const modelIconFullUrl = computed(() => {
  if (!formData.value.modelIcon) return '';
  if (formData.value.modelIcon.startsWith('http://') || formData.value.modelIcon.startsWith('https://')) {
    return formData.value.modelIcon;
  }
  return `${minioBaseUrl}/${formData.value.modelIcon}`;
});

const TieredPricingHistory = defineAsyncComponent(
  () =>
    import('./components/TieredPricingHistory.vue').catch(
      () => ({ template: '<div>History not available</div>' }) as any
    )
);
const props = defineProps<{
  modelValue: ChannelTieredPricingDto;
  visible: boolean;
  isEdit: boolean;
  disabled?: boolean;
}>();

const emit = defineEmits<{
  'update:modelValue': [value: ChannelTieredPricingDto];
  submit: [];
  cancel: [];
}>();

const formRef = ref<FormInstance>();
const activeTab = ref('basic');
const rateRulesEditorRef = ref<InstanceType<typeof RateRuleEditor>>();
const supplierList = ref<string[]>([]);
const supplierLoading = ref(false);
const channelOptions = ref<Array<{id: number; name: string; status?: number}>>([]);
const channelOptionsLoading = ref(false);

// 费率规则：v-model 透传 formData.rateRules
const rateRules = computed({
  get: () => formData.value.rateRules || [],
  set: (val: TieredPricingRateRuleDto[]) => {
    formData.value.rateRules = val;
    emitUpdate();
  },
});

const loadChannelOptions = async () => {
  // 有缓存直接跳过，避免每次弹 Dialog 都闪一次 loading
  if (channelOptions.value.length > 0) return;
  channelOptionsLoading.value = true;
  try {
    const res = await request.post('/api/channel/list', { pageNum: 1, pageSize: 9999 });
    if (res?.data?.records) {
      channelOptions.value = res.data.records;
    }
  } catch (error) {
    console.error('Failed to fetch channel list:', error);
  } finally {
    channelOptionsLoading.value = false;
  }
};

const loadSupplierList = async () => {
  if (supplierList.value.length > 0) return;
  supplierLoading.value = true;
  try {
    const list = await getSupplierNameList();
    supplierList.value = list || [];
  } catch (error) {
    console.error('Failed to load supplier list:', error);
    supplierList.value = [];
  } finally {
    supplierLoading.value = false;
  }
};

const formData = ref<ChannelTieredPricingDto>({
  channelId: undefined,
  modelName: '',
  modelId: '',
  modelCategory: ModelCategory.TEXT,
  modelVersion: '',
  businessScenario: '',
  supplierName: '',
  pricingStatus: 1,
  pricingMode: 'tiered',
  billingMode: '',
  perCallPrice: undefined,
  effectiveTime: '',
  expireTime: '',
  remark: '',
  modelIcon: '',
  contextLength: undefined,
  inputModalities: [],
  outputModalities: [],
  capabilities: [],
  batchLimit: undefined,
  tiers: [],
  resolutions: [],
  durations: [],
  rateRules: [],
});

const rules: FormRules = {
  modelName: [
    { required: true, message: '模型名称不能为空', trigger: 'blur' },
  ],
  modelCategory: [
    { required: true, message: '模型品类不能为空', trigger: 'change' },
  ],
  perCallPrice: [
    {
      validator: (_rule, value, callback) => {
        if (formData.value.pricingMode === 'per_call') {
          if (value === undefined || value === null || value === '') {
            callback(new Error('请输入按次单价'));
          } else if (value < 0) {
            callback(new Error('按次单价不能为负数'));
          } else {
            callback();
          }
        } else {
          callback();
        }
      },
      trigger: 'blur',
    },
  ],
  billingMode: [
    {
      validator: (_rule, value, callback) => {
        if (formData.value.pricingMode === 'tiered' && !value) {
          callback(new Error('请选择计费模式'));
        } else {
          callback();
        }
      },
      trigger: 'change',
    },
  ],
};

watch(
  () => props.modelValue,
  (val) => {
    if (val) {
      formData.value = { ...val };
      if (!formData.value.tiers) formData.value.tiers = [];
      if (!formData.value.resolutions) formData.value.resolutions = [];
      if (!formData.value.durations) formData.value.durations = [];
      // 费率规则回显：后端 BigDecimal/整数可能序列化为字符串，统一转 Number
      if (!formData.value.rateRules) {
        formData.value.rateRules = [];
      } else {
        formData.value.rateRules = formData.value.rateRules.map((r) => ({
          ...r,
          rateMultiplier: r.rateMultiplier !== undefined && r.rateMultiplier !== null ? Number(r.rateMultiplier) : undefined,
          priority: r.priority !== undefined && r.priority !== null ? Number(r.priority) : undefined,
          status: r.status !== undefined && r.status !== null ? Number(r.status) : undefined,
          sortOrder: r.sortOrder !== undefined && r.sortOrder !== null ? Number(r.sortOrder) : undefined,
        }));
      }
      if (!formData.value.inputModalities) formData.value.inputModalities = [];
      if (!formData.value.outputModalities) formData.value.outputModalities = [];
      if (!formData.value.capabilities) formData.value.capabilities = [];
      if (!formData.value.modelIcon) formData.value.modelIcon = '';
      // 【编辑回显关键修复】统一把 channelId 转 Number，与 el-option :value="ch.id" 的类型一致，
      // 否则后端返回 string 型 bigint 时，v-model 与 options 对不上 → 看上去就是“没选中 / 空”
      if (formData.value.channelId !== undefined && formData.value.channelId !== null) {
        formData.value.channelId = Number(formData.value.channelId);
      } else {
        formData.value.channelId = undefined;
      }
      if (formData.value.perCallPrice !== undefined && formData.value.perCallPrice !== null) {
        formData.value.perCallPrice = Number(formData.value.perCallPrice);
      } else {
        formData.value.perCallPrice = undefined;
      }
      if (formData.value.contextLength !== undefined && formData.value.contextLength !== null) {
        formData.value.contextLength = Number(formData.value.contextLength);
      } else {
        formData.value.contextLength = undefined;
      }
      if (formData.value.batchLimit !== undefined && formData.value.batchLimit !== null) {
        formData.value.batchLimit = Number(formData.value.batchLimit);
      } else {
        formData.value.batchLimit = undefined;
      }
    }
  },
  { immediate: true, deep: true }
);

watch(
  () => props.visible,
  (val) => {
    if (val) {
      activeTab.value = 'basic';
      loadChannelOptions();
      loadSupplierList();
      setTimeout(() => {
        formRef.value?.clearValidate();
      }, 0);
    }
  },
  { immediate: true }
);

const filterTiers = (tierType: string): TieredPricingTierDto[] => {
  return (formData.value.tiers || []).filter((t) => t.tierType === tierType);
};

const updateTiers = (tierType: string, tiers: TieredPricingTierDto[]) => {
  const otherTiers = (formData.value.tiers || []).filter((t) => t.tierType !== tierType);
  formData.value.tiers = [...otherTiers, ...tiers];
  emitUpdate();
};

const isTieredMode = computed(() => formData.value.pricingMode === 'tiered');

const handlePricingModeChange = () => {
  formRef.value?.clearValidate(['billingMode', 'perCallPrice']);
};

const textInputTiers = computed({
  get: () => filterTiers(TierType.TEXT_INPUT),
  set: (val: TieredPricingTierDto[]) => updateTiers(TierType.TEXT_INPUT, val),
});

const textOutputTiers = computed({
  get: () => filterTiers(TierType.TEXT_OUTPUT),
  set: (val: TieredPricingTierDto[]) => updateTiers(TierType.TEXT_OUTPUT, val),
});

const videoInputTiers = computed({
  get: () => filterTiers(TierType.VIDEO_INPUT),
  set: (val: TieredPricingTierDto[]) => updateTiers(TierType.VIDEO_INPUT, val),
});

const imageInputTiers = computed({
  get: () => filterTiers(TierType.IMAGE_INPUT),
  set: (val: TieredPricingTierDto[]) => updateTiers(TierType.IMAGE_INPUT, val),
});

const voiceOutputTiers = computed({
  get: () => filterTiers(TierType.VOICE_OUTPUT),
  set: (val: TieredPricingTierDto[]) => updateTiers(TierType.VOICE_OUTPUT, val),
});

const imageOutputTiers = computed({
  get: () => filterTiers(TierType.IMAGE_OUTPUT),
  set: (val: TieredPricingTierDto[]) => updateTiers(TierType.IMAGE_OUTPUT, val),
});

const videoOutputTiers = computed({
  get: () => filterTiers(TierType.VIDEO_OUTPUT),
  set: (val: TieredPricingTierDto[]) => updateTiers(TierType.VIDEO_OUTPUT, val),
});

const embeddingInputTiers = computed({
  get: () => filterTiers(TierType.EMBEDDING_INPUT),
  set: (val: TieredPricingTierDto[]) => updateTiers(TierType.EMBEDDING_INPUT, val),
});

const embeddingOutputTiers = computed({
  get: () => filterTiers(TierType.EMBEDDING_OUTPUT),
  set: (val: TieredPricingTierDto[]) => updateTiers(TierType.EMBEDDING_OUTPUT, val),
});

const filterResolutions = (resolutionType: string): TieredPricingResolutionDto[] => {
  return (formData.value.resolutions || []).filter((r) => r.resolutionType === resolutionType);
};

const updateResolutions = (
  resolutionType: string,
  resolutions: TieredPricingResolutionDto[]
) => {
  const others = (formData.value.resolutions || []).filter(
    (r) => r.resolutionType !== resolutionType
  );
  formData.value.resolutions = [...others, ...resolutions];
  emitUpdate();
};

const imageOutputResolutions = computed({
  get: () => filterResolutions(ResolutionType.IMAGE_OUTPUT),
  set: (val: TieredPricingResolutionDto[]) =>
    updateResolutions(ResolutionType.IMAGE_OUTPUT, val),
});

const videoOutputResolutions = computed({
  get: () => filterResolutions(ResolutionType.VIDEO_OUTPUT),
  set: (val: TieredPricingResolutionDto[]) =>
    updateResolutions(ResolutionType.VIDEO_OUTPUT, val),
});

const filterDurations = (durationType: string): TieredPricingDurationDto[] => {
  return (formData.value.durations || []).filter((d) => d.durationType === durationType);
};

const updateDurations = (durationType: string, durations: TieredPricingDurationDto[]) => {
  const others = (formData.value.durations || []).filter(
    (d) => d.durationType !== durationType
  );
  formData.value.durations = [...others, ...durations];
  emitUpdate();
};

const videoOutputDurations = computed({
  get: () => filterDurations(DurationType.VIDEO_OUTPUT),
  set: (val: TieredPricingDurationDto[]) =>
    updateDurations(DurationType.VIDEO_OUTPUT, val),
});

const emitUpdate = () => {
  emit('update:modelValue', { ...formData.value });
};

const handleCategoryChange = () => {
  emitUpdate();
};

const beforeModelIconUpload: UploadProps['beforeUpload'] = (rawFile) => {
  const isImage = rawFile.type.startsWith('image/');
  const isLt2M = rawFile.size / 1024 / 1024 < 2;

  if (!isImage) {
    ElMessage.error('只能上传图片文件');
    return false;
  }
  if (!isLt2M) {
    ElMessage.error('图片不能超过 2MB');
    return false;
  }
  return true;
};

const handleModelIconSuccess: UploadProps['onSuccess'] = (response) => {
  if (response.success && response.data) {
    formData.value.modelIcon = response.data;
    ElMessage.success('Logo 上传成功');
    emitUpdate();
  } else {
    ElMessage.error(response.message || 'Logo 上传失败');
  }
};

const handleModelIconError = () => {
  ElMessage.error('Logo 上传失败');
};

const removeModelIcon = () => {
  formData.value.modelIcon = '';
  emitUpdate();
};

const validateForm = async (): Promise<boolean> => {
  if (!formRef.value) return false;
  try {
    await formRef.value.validate();
  } catch {
    return false;
  }
  // 费率规则行级校验
  const rateRulesValid = rateRulesEditorRef.value?.validate() ?? true;
  if (!rateRulesValid) {
    ElMessage.warning('费率规则校验未通过，请检查标红项');
    return false;
  }
  return true;
};

defineExpose({
  validateForm,
  formData,
});
</script>

<style scoped>
.tiered-pricing-form {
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

.icon-upload-wrapper {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.icon-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-uploader :deep(.el-upload:hover) {
  border-color: var(--el-color-primary);
}

.icon-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.icon-preview {
  width: 100px;
  height: 100px;
  object-fit: contain;
  display: block;
}
</style>
