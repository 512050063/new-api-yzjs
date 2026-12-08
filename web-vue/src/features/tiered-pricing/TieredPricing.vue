<template>
  <div class="tiered-pricing-container">
    <div class="content-header">
      <h1 class="page-title">{{ pageTitle }}</h1>
      <div class="header-actions">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          {{ addButtonText }}
        </el-button>
        <el-button v-if="isPlatformScope" type="primary" @click="compareVisible = true">
          💹 {{ '💹 模型价格对比' }}
        </el-button>
      </div>
    </div>

    <div class="filter-section">
      <el-input
        v-model="filters.modelName"
        :placeholder="'请输入模型名称'"
        clearable
        style="width: 250px; margin-right: 12px;"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      />
      <el-select
        v-model="filters.modelCategory"
        :placeholder="'模型品类'"
        clearable
        style="width: 180px; margin-right: 12px;"
      >
        <el-option :label="'全部'" value="" />
        <el-option :label="'文本模型'" value="text" />
        <el-option :label="'语音模型'" value="voice" />
        <el-option :label="'视觉模型'" value="vision" />
        <el-option :label="'向量模型'" value="embedding" />
      </el-select>
      <el-select
        v-model="filters.pricingMode"
        :placeholder="'定价模式'"
        clearable
        style="width: 150px; margin-right: 12px;"
      >
        <el-option :label="'全部'" value="" />
        <el-option :label="'单一价'" value="single" />
        <el-option :label="'阶梯价'" value="tiered" />
        <el-option :label="'按次收费'" value="per_call" />
      </el-select>
      <el-select
        v-model="filters.pricingStatus"
        :placeholder="'定价状态'"
        clearable
        style="width: 150px; margin-right: 12px;"
      >
        <el-option :label="'全部'" :value="undefined" />
        <el-option :label="'启用'" :value="1" />
        <el-option :label="'停用'" :value="0" />
      </el-select>
      <el-button type="primary" @click="handleSearch">{{ '搜索' }}</el-button>
      <el-button @click="handleReset">{{ '重置' }}</el-button>
    </div>

    <div class="table-section">
      <el-table
        :data="pricingList"
        v-loading="loading"
        style="width: 100%"
        border
        stripe
      >
        <el-table-column prop="id" :label="'ID'" width="80" />
        <el-table-column prop="modelName" :label="'模型名称'" min-width="180" />
        <el-table-column prop="modelId" :label="'模型ID'" min-width="280" />
        <el-table-column prop="modelVersion" :label="'模型版本'" width="100" />
        <el-table-column prop="supplierName" :label="'供应商名称'" width="100" />
        <el-table-column prop="modelCategory" :label="'模型品类'" width="120">
          <template #default="{ row }">
            {{ formatModelCategory(row.modelCategory) }}
          </template>
        </el-table-column>
        <el-table-column prop="pricingMode" :label="'定价模式'" width="120">
          <template #default="{ row }">
            {{ formatPricingMode(row.pricingMode) }}
          </template>
        </el-table-column>
        <el-table-column prop="billingMode" :label="'计费模式'" width="120">
          <template #default="{ row }">
            {{ row.billingMode ? formatBillingMode(row.billingMode) : '-' }}
          </template>
        </el-table-column>
        <el-table-column v-if="showPerCallPrice" prop="perCallPrice" :label="'按次单价'" width="100">
          <template #default="{ row }">
            <span v-if="row.pricingMode === 'per_call'">
              {{ row.perCallPrice ?? '-' }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="forwardStrategy" label="转发策略" width="140">
          <template #default="{ row }">
            <el-tag size="small" :type="getStrategyTagType(row.forwardStrategy)">
              {{ formatForwardStrategy(row.forwardStrategy) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="pricingStatus" :label="'状态'" width="100">
          <template #default="{ row }">
            <el-tag :type="Number(row.pricingStatus) === 1 ? 'success' : 'info'">
              {{ Number(row.pricingStatus) === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="isPlatformScope" :label="'关联官方'" width="110">
          <template #default="{ row }">
            <el-tag v-if="row.officialRefId" type="warning" size="small">已关联</el-tag>
            <span v-else style="color: #909399; font-size: 12px;">未关联</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" :label="'创建时间'" width="180" />
        <el-table-column :label="'操作'" :width="isPlatformScope ? 460 : 280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleEdit(row)">
              {{ '编辑' }}
            </el-button>
            <el-button type="info" size="small" link @click="handleDetail(row)">
              {{ '详情' }}
            </el-button>
            <el-button v-if="isPlatformScope" type="success" size="small" link @click="handleGenerateChannel(row)">
              {{ '🔃 生成渠道定价' }}
            </el-button>
            <el-button v-if="isPlatformScope" type="primary" size="small" link @click="openBindOfficial(row)">
              {{ row.officialRefId ? '更换关联' : '关联官方' }}
            </el-button>
            <el-button v-if="isPlatformScope && row.officialRefId" type="warning" size="small" link @click="handleUnbindOfficial(row)">
              {{ '解绑' }}
            </el-button>
            <el-button
              :type="Number(row.pricingStatus) === 1 ? 'warning' : 'success'"
              size="small"
              link
              @click="handleToggleStatus(row)"
            >
              {{ Number(row.pricingStatus) === 1 ? '停用' : '启用' }}
            </el-button>
            <el-button type="danger" size="small" link @click="handleDelete(row)">
              {{ '删除' }}
            </el-button>
          </template>
        </el-table-column>

        <template #empty>
          <el-empty :description="'暂无数据'">
            <el-button type="primary" @click="handleAdd">
              {{ addButtonText }}
            </el-button>
          </el-empty>
        </template>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? editDialogTitle : addDialogTitle"
      width="1000px"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <TieredPricingForm
        ref="formRef"
        v-model="formData"
        :visible="dialogVisible"
        :is-edit="isEdit"
        :disabled="submitLoading"
      />
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="handleCancel" :disabled="submitLoading">{{ '取消' }}</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
            {{ '确定' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-drawer
      v-model="drawerVisible"
      :title="'定价详情'"
      direction="rtl"
      size="60%"
      destroy-on-close
    >
      <TieredPricingDetail :pricing-id="currentId" />
    </el-drawer>

    <el-dialog
      v-model="generateDialogVisible"
      :title="'生成渠道定价'"
      width="500px"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <div v-loading="generateLoading">
        <el-form :model="generateForm" label-width="100px">
          <el-form-item :label="'选择目标渠道'">
            <el-select
              v-model="generateForm.selectedChannelIds"
              multiple
              filterable
              collapse-tags-tooltip
              :placeholder="'请选择要生成定价的渠道（支持多选、搜索）'"
              style="width: 100%"
            >
              <el-option
                v-for="ch in channelOptionsForGenerate"
                :key="ch.id"
                :label="ch.name"
                :value="Number(ch.id)"
              />
            </el-select>
          </el-form-item>
        </el-form>
        <div v-if="generateResult" style="margin-top: 16px; padding: 12px; background: #f5f7fa; border-radius: 4px;">
          <div>{{ '成功生成' }}: {{ generateResult.success }}</div>
          <div>{{ '已跳过（已存在）' }}: {{ generateResult.skipped }}</div>
          <div v-if="generateResult.skippedChannels?.length" style="margin-top: 8px; font-size: 12px; color: #909399;">
            {{ '跳过的渠道' }}: {{ generateResult.skippedChannels.join(', ') }}
          </div>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="generateDialogVisible = false" :disabled="generating">{{ '关闭' }}</el-button>
          <el-button type="primary" :loading="generating" @click="confirmGenerateChannel">
            {{ '确认生成' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="bindDialogVisible"
      :title="'关联官方定价'"
      width="720px"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <div v-loading="bindLoading">
        <div style="margin-bottom: 12px; color: #606266;">
          当前平台定价：<b>{{ currentBindRow?.modelName || '-' }}</b>
          <span v-if="currentBindRow?.modelId" style="margin-left: 8px; color: #909399;">（ID: {{ currentBindRow.modelId }}）</span>
        </div>
        <div v-if="currentBindRow?.officialRefId" style="margin-bottom: 12px; padding: 8px 12px; background: #fdf6ec; border: 1px solid #f5dab1; border-radius: 4px; color: #e6a23c; font-size: 13px;">
          已关联：<b>{{ currentAssociatedOfficial?.modelName || 'ID=' + currentBindRow.officialRefId }}</b>
          <span v-if="currentAssociatedOfficial?.supplierName" style="margin-left: 8px;">（供应商：{{ currentAssociatedOfficial.supplierName }}）</span>
        </div>
        <div style="margin-bottom: 12px;">
          <el-input
            v-model="bindSearch.modelName"
            :placeholder="'搜索官方模型名称'"
            clearable
            style="width: 260px; margin-right: 8px;"
            @keyup.enter="fetchOfficialList"
            @clear="fetchOfficialList"
          />
          <el-button type="primary" @click="fetchOfficialList">{{ '搜索' }}</el-button>
        </div>
        <el-table
          :data="officialList"
          style="width: 100%"
          border
          height="360"
          :row-class-name="getOfficialRowClass"
          @row-click="handleOfficialRowClick"
        >
          <el-table-column :label="''" width="50">
            <template #default="{ row }">
              <el-radio
                v-model="selectedOfficialId"
                :value="row.id"
                @click.stop
              />
            </template>
          </el-table-column>
          <el-table-column prop="modelName" :label="'模型名称'" min-width="160" />
          <el-table-column prop="supplierName" :label="'供应商'" width="120" />
          <el-table-column prop="modelId" :label="'模型ID'" min-width="200" />
          <el-table-column prop="pricingMode" :label="'定价模式'" width="100">
            <template #default="{ row }">
              {{ formatPricingMode(row.pricingMode) }}
            </template>
          </el-table-column>
        </el-table>
        <div v-if="officialList.length === 0 && !bindLoading" style="text-align: center; padding: 40px 0; color: #909399;">
          暂无可关联的官方定价数据
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="bindDialogVisible = false" :disabled="binding">{{ '取消' }}</el-button>
          <el-button type="primary" :loading="binding" :disabled="!selectedOfficialId" @click="confirmBindOfficial">
            {{ '确认关联' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="compareVisible"
      width="92%"
      top="3vh"
      :close-on-click-modal="false"
      destroy-on-close
      class="compare-fullscreen-dialog"
    >
      <template #header>
        <div />
      </template>
      <ChannelTieredCompare :visible="compareVisible" @update:visible="compareVisible = $event" @close="compareVisible = false" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import request from '@/utils/axios';
import {
  getTieredPricingList,
  getTieredPricingDetail,
  createTieredPricing,
  updateTieredPricing,
  deleteTieredPricing,
  togglePricingStatus,
  bindOfficialPricing,
  unbindOfficialPricing,
  isApiSuccess,
} from './api';
import type { TieredPricingVo, TieredPricingDto, TieredPricingRateRuleDto } from './types';
import TieredPricingForm from './TieredPricingForm.vue';
import TieredPricingDetail from './components/TieredPricingDetail.vue';
import ChannelTieredCompare from '@/features/channel-tiered-pricing/components/ChannelTieredCompare.vue';
import { createChannelTieredPricing, getChannelTieredPricingList } from '@/features/channel-tiered-pricing/api';
import type { ChannelTieredPricingDto } from '@/features/channel-tiered-pricing/types';
const props = withDefaults(
  defineProps<{
    scope?: number;
  }>(),
  { scope: 0 }
);

const scope = computed(() => props.scope ?? 0);
const isPlatformScope = computed(() => scope.value === 0);
const pageTitle = computed(() => (scope.value === -1 ? '官方模型定价' : '阶梯定价管理'));
const addButtonText = computed(() => (scope.value === -1 ? '新增官方定价' : '新增阶梯定价'));
const addDialogTitle = computed(() => (scope.value === -1 ? '新增官方定价' : '新增阶梯定价'));
const editDialogTitle = computed(() => (scope.value === -1 ? '编辑官方定价' : '编辑阶梯定价'));

const loading = ref(false);
const submitLoading = ref(false);
const pricingList = ref<TieredPricingVo[]>([]);
const dialogVisible = ref(false);
const drawerVisible = ref(false);
const compareVisible = ref(false);
const isEdit = ref(false);
const currentId = ref<number | null>(null);
const formRef = ref<InstanceType<typeof TieredPricingForm>>();

const generateDialogVisible = ref(false);
const generateLoading = ref(false);
const generating = ref(false);
const channelOptionsForGenerate = ref<Array<{id: number; name: string; status?: number}>>([]);
const currentGenerateRow = ref<TieredPricingVo | null>(null);
const generateForm = reactive({
  selectedChannelIds: [] as number[],
});
const generateResult = ref<{success: number; skipped: number; skippedChannels: string[]} | null>(null);

const bindDialogVisible = ref(false);
const bindLoading = ref(false);
const binding = ref(false);
const officialList = ref<TieredPricingVo[]>([]);
const selectedOfficialId = ref<number | null>(null);
const currentBindRow = ref<TieredPricingVo | null>(null);
const bindSearch = reactive({
  modelName: '',
});

const currentAssociatedOfficial = computed(() =>
  officialList.value.find(o => o.id === currentBindRow.value?.officialRefId) ?? null
);

const formData = ref<TieredPricingDto>({
  modelName: '',
  modelId: '',
  modelCategory: 'text',
  modelVersion: '',
  businessScenario: '',
  pricingStatus: 1,
  pricingMode: 'tiered',
  effectiveTime: '',
  expireTime: '',
  remark: '',
  tiers: [],
  resolutions: [],
  durations: [],
});

const filters = reactive({
  modelName: '',
  modelCategory: '',
  pricingMode: '',
  pricingStatus: undefined as number | undefined,
});

const pagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0,
});

const fetchPricingList = async () => {
  loading.value = true;
  try {
    const res = await getTieredPricingList({
      page: pagination.page,
      pageSize: pagination.pageSize,
      modelName: filters.modelName || undefined,
      modelCategory: filters.modelCategory || undefined,
      pricingMode: filters.pricingMode || undefined,
      pricingStatus: filters.pricingStatus,
      pricingScope: scope.value,
    });
    if (isApiSuccess(res) && res.data) {
      pricingList.value = res.data.records;
      pagination.total = res.data.total;
    }
  } catch (error) {
    ElMessage.error('获取列表失败');
    console.error(error);
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  pagination.page = 1;
  fetchPricingList();
};

const handleReset = () => {
  filters.modelName = '';
  filters.modelCategory = '';
  filters.pricingMode = '';
  filters.pricingStatus = undefined;
  pagination.page = 1;
  fetchPricingList();
};

const handleAdd = () => {
  isEdit.value = false;
  currentId.value = null;
  formData.value = {
    modelName: '',
    modelId: '',
    modelCategory: 'text',
    modelVersion: '',
    businessScenario: '',
    supplierName: '',
    pricingStatus: 1,
    pricingMode: 'tiered',
    billingMode: '',
    effectiveTime: '',
    expireTime: '',
    remark: '',
    tiers: [],
    resolutions: [],
    durations: [],
  };
  dialogVisible.value = true;
};

const handleEdit = async (row: TieredPricingVo) => {
  isEdit.value = true;
  currentId.value = row.id ?? null;
  dialogVisible.value = true;

  if (row.id) {
    try {
      const res = await getTieredPricingDetail(row.id, scope.value);
      if (isApiSuccess(res) && res.data) {
        formData.value = {
          id: res.data.id,
          modelName: res.data.modelName,
          modelId: res.data.modelId,
          modelCategory: res.data.modelCategory,
          modelVersion: res.data.modelVersion,
          businessScenario: res.data.businessScenario,
          supplierName: res.data.supplierName,
          pricingStatus: Number(res.data.pricingStatus ?? 1),
          pricingMode: res.data.pricingMode,
          billingMode: res.data.billingMode || '',
          perCallPrice: res.data.perCallPrice !== undefined && res.data.perCallPrice !== null
            ? Number(res.data.perCallPrice)
            : undefined,
          effectiveTime: res.data.effectiveTime,
          expireTime: res.data.expireTime,
          remark: res.data.remark,
          tiers: res.data.tiers || [],
          resolutions: res.data.resolutions || [],
          durations: res.data.durations || [],
          // 编辑回显带上 rateRules，否则"费率规则"Tab 为空且保存时清空已配置规则
          // Vo.rateRules -> Dto.rateRules（ruleType 由可选 string 转必填 RateRuleType）
          rateRules: (res.data.rateRules || []).map(r => ({
            id: r.id,
            pricingId: r.pricingId,
            ruleType: r.ruleType as TieredPricingRateRuleDto['ruleType'],
            ruleName: r.ruleName,
            startTime: r.startTime,
            endTime: r.endTime,
            startDate: r.startDate,
            endDate: r.endDate,
            rateMultiplier: r.rateMultiplier,
            priority: r.priority,
            status: r.status,
            sortOrder: r.sortOrder,
            remark: r.remark,
          })),
          forwardStrategy: res.data.forwardStrategy || 'smart',
        };
      }
    } catch (error) {
      ElMessage.error('加载详情失败');
      console.error(error);
    }
  }
};

const handleDetail = (row: TieredPricingVo) => {
  currentId.value = row.id ?? null;
  drawerVisible.value = true;
};

const handleCancel = () => {
  dialogVisible.value = false;
};

const handleSubmit = async () => {
  if (!formRef.value) return;

  const valid = await formRef.value.validateForm();
  if (!valid) {
    ElMessage.warning('请完善表单信息');
    return;
  }

  submitLoading.value = true;
  try {
    const data = formRef.value.formData;

    if (isEdit.value && currentId.value) {
      const res = await updateTieredPricing(currentId.value, data, scope.value);
      if (isApiSuccess(res)) {
        ElMessage.success('更新成功');
        dialogVisible.value = false;
        fetchPricingList();
      } else {
        ElMessage.error(res.message ?? '更新失败');
      }
    } else {
      const res = await createTieredPricing(data, scope.value);
      if (isApiSuccess(res)) {
        ElMessage.success('创建成功');
        dialogVisible.value = false;
        fetchPricingList();
      } else {
        ElMessage.error(res.message ?? '创建失败');
      }
    }
  } catch (error) {
    ElMessage.error('提交失败');
    console.error(error);
  } finally {
    submitLoading.value = false;
  }
};

const handleToggleStatus = async (row: TieredPricingVo) => {
  const newStatus = Number(row.pricingStatus) === 1 ? 0 : 1;
  const actionText = newStatus === 1 ? '启用' : '停用';
  try {
    await ElMessageBox.confirm(
      `确定要${actionText}该定价吗？`,
      '确定',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );

    if (!row.id) return;
    const res = await togglePricingStatus(row.id, newStatus);
    if (isApiSuccess(res)) {
      ElMessage.success('操作成功');
      fetchPricingList();
    } else {
      ElMessage.error(res.message ?? '操作失败');
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error);
    }
  }
};

const handleDelete = async (row: TieredPricingVo) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除该定价吗？',
      '确定',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );

    if (!row.id) return;
    const res = await deleteTieredPricing(row.id, scope.value);
    if (isApiSuccess(res)) {
      ElMessage.success('删除成功');
      fetchPricingList();
    } else {
      ElMessage.error(res.message ?? '删除失败');
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error);
    }
  }
};

const handleSizeChange = (size: number) => {
  pagination.pageSize = size;
  pagination.page = 1;
  fetchPricingList();
};

const handlePageChange = (page: number) => {
  pagination.page = page;
  fetchPricingList();
};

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

const formatForwardStrategy = (strategy?: string) => {
  const map: Record<string, string> = {
    smart: '智能加权',
    cost_first: '成本优先',
    latency_first: '延迟优先',
  };
  return map[strategy ?? ''] ?? '智能加权';
};

const getStrategyTagType = (strategy?: string): 'primary' | 'success' | 'warning' | 'info' => {
  const typeMap: Record<string, 'primary' | 'success' | 'warning' | 'info'> = {
    smart: 'primary',
    cost_first: 'success',
    latency_first: 'warning',
  };
  return typeMap[strategy ?? ''] ?? 'info';
};

const showPerCallPrice = computed(() => {
  return pricingList.value.some((row) => row.pricingMode === 'per_call');
});

const fetchChannelOptionsForGenerate = async () => {
  if (channelOptionsForGenerate.value.length > 0) return;
  try {
    const res = await request.post('/api/channel/list', { pageNum: 1, pageSize: 9999 });
    if (res?.data?.records) {
      channelOptionsForGenerate.value = res.data.records;
    }
  } catch (error) {
    console.error('Failed to fetch channel list:', error);
  }
};

const handleGenerateChannel = async (row: TieredPricingVo) => {
  currentGenerateRow.value = row;
  generateForm.selectedChannelIds = [];
  generateResult.value = null;
  generateDialogVisible.value = true;
  await fetchChannelOptionsForGenerate();
};

const confirmGenerateChannel = async () => {
  if (generateForm.selectedChannelIds.length === 0) {
    ElMessage.warning('请至少选择一个渠道');
    return;
  }
  if (!currentGenerateRow.value?.id) return;

  generating.value = true;
  try {
    const detailRes = await getTieredPricingDetail(currentGenerateRow.value.id);
    if (!isApiSuccess(detailRes) || !detailRes.data) {
      ElMessage.error('加载详情失败');
      return;
    }
    const globalPricing = detailRes.data;

    let success = 0;
    let skipped = 0;
    const skippedChannels: string[] = [];

    const existingRes = await getChannelTieredPricingList({ modelId: globalPricing.modelId, pageSize: 9999 });
    const existingPricings = isApiSuccess(existingRes) && existingRes.data?.records
      ? existingRes.data.records
      : [];

    for (const channelId of generateForm.selectedChannelIds) {
      const channel = channelOptionsForGenerate.value.find(c => Number(c.id) === channelId);
      const channelName = channel?.name ?? String(channelId);

      const exists = existingPricings.some(
        p => Number(p.channelId) === channelId && p.modelId === globalPricing.modelId
      );
      if (exists) {
        skipped++;
        skippedChannels.push(channelName);
        continue;
      }

      const channelData: ChannelTieredPricingDto = JSON.parse(JSON.stringify({
        ...globalPricing,
        channelId,
        channelName,
        id: undefined,
        tiers: globalPricing.tiers?.map(t => ({
          ...t,
          id: undefined,
          pricingId: undefined,
        })),
        resolutions: globalPricing.resolutions?.map(r => ({
          ...r,
          id: undefined,
          pricingId: undefined,
        })),
        durations: globalPricing.durations?.map(d => ({
          ...d,
          id: undefined,
          pricingId: undefined,
        })),
        rateRules: globalPricing.rateRules?.map(r => ({
          ...r,
          id: undefined,
          pricingId: undefined,
        })),
      }));

      try {
        const res = await createChannelTieredPricing(channelData);
        if (isApiSuccess(res)) {
          success++;
        } else {
          ElMessage.error(`${channelName}: ${res.message ?? '操作失败'}`);
        }
      } catch (error) {
        console.error(`Failed to create pricing for channel ${channelName}:`, error);
        ElMessage.error(`${channelName}: ${'操作失败'}`);
      }
    }

    generateResult.value = { success, skipped, skippedChannels };
    ElMessage.success(`生成完成！成功 ${success} 条，跳过 ${skipped} 条`);
    fetchPricingList();
  } catch (error) {
    console.error('Generate channel pricing failed:', error);
    ElMessage.error('操作失败');
  } finally {
    generating.value = false;
  }
};

const openBindOfficial = (row: TieredPricingVo) => {
  currentBindRow.value = row;
  selectedOfficialId.value = row.officialRefId ?? null;
  bindSearch.modelName = '';
  bindDialogVisible.value = true;
  fetchOfficialList();
};

const fetchOfficialList = async () => {
  bindLoading.value = true;
  try {
    const res = await getTieredPricingList({
      page: 1,
      pageSize: 100,
      modelName: bindSearch.modelName || undefined,
      pricingScope: -1,
    });
    if (isApiSuccess(res) && res.data) {
      officialList.value = res.data.records;
    } else {
      officialList.value = [];
    }
  } catch (error) {
    console.error('Failed to fetch official pricing list:', error);
    officialList.value = [];
  } finally {
    bindLoading.value = false;
  }
};

const handleOfficialSelect = (row: TieredPricingVo) => {
  selectedOfficialId.value = row.id ?? null;
};

const handleOfficialRowClick = (row: TieredPricingVo) => {
  selectedOfficialId.value = row.id ?? null;
};

const getOfficialRowClass = ({ row }: { row: TieredPricingVo }) => {
  return selectedOfficialId.value === row.id ? 'official-selected-row' : '';
};

const confirmBindOfficial = async () => {
  if (!currentBindRow.value?.id || !selectedOfficialId.value) return;
  binding.value = true;
  try {
    const res = await bindOfficialPricing(currentBindRow.value.id, selectedOfficialId.value);
    if (isApiSuccess(res)) {
      ElMessage.success('关联成功');
      bindDialogVisible.value = false;
      fetchPricingList();
    } else {
      ElMessage.error(res.message ?? '关联失败');
    }
  } catch (error) {
    ElMessage.error('关联失败');
    console.error(error);
  } finally {
    binding.value = false;
  }
};

const handleUnbindOfficial = async (row: TieredPricingVo) => {
  if (!row.id) return;
  try {
    await ElMessageBox.confirm('确定要解除与该官方定价的关联吗？', '确定', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    });
    const res = await unbindOfficialPricing(row.id);
    if (isApiSuccess(res)) {
      ElMessage.success('已解除关联');
      fetchPricingList();
    } else {
      ElMessage.error(res.message ?? '解绑失败');
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error);
    }
  }
};

onMounted(() => {
  fetchPricingList();
});
</script>

<style scoped>
.tiered-pricing-container {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  min-height: 100%;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.filter-section {
  margin-bottom: 20px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.table-section {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

:deep(.compare-fullscreen-dialog .el-dialog__body) { padding: 0; }
:deep(.compare-fullscreen-dialog .el-dialog__header) { display: none; }
:deep(.official-selected-row) { background-color: #ecf5ff !important; }
</style>
