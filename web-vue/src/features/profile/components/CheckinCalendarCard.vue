<template>
  <el-card class="checkin-card" shadow="hover">
    <div class="checkin-header">
      <div class="header-left">
        <div class="header-icon">
          <el-icon><Calendar /></el-icon>
        </div>
        <div class="header-info">
          <div class="header-title">
            {{ '每日签到' }}
            <el-tag v-if="checkedToday" type="success" size="small" effect="light">
              <el-icon><Star /></el-icon>
              {{ '已签到' }}
            </el-tag>
          </div>
          <div class="header-desc">
            {{ checkedToday ? '今天已完成签到' : `每日签到获取 ${minQuota}-${maxQuota} 元随机奖励` }}
          </div>
        </div>
      </div>
      <el-button 
        type="primary" 
        @click="handleCheckin" 
        :disabled="checkinLoading || checkedToday"
        :loading="checkinLoading"
        round
      >
        {{ checkedToday ? '已签到' : '立即签到' }}
      </el-button>
    </div>

    <div v-if="!collapsed" class="checkin-content">
      <div class="checkin-stats">
        <div class="stat-item">
          <div class="stat-value">{{ totalCheckins }}</div>
          <div class="stat-label">{{ '本月签到' }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ monthlyQuota }}</div>
          <div class="stat-label">{{ '本月获得' }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ daysInMonth }}</div>
          <div class="stat-label">{{ '本月天数' }}</div>
        </div>
      </div>

      <div class="calendar-section">
        <div class="calendar-header">
          <span class="calendar-month">{{ currentMonthStr }}</span>
          <div class="calendar-nav">
            <el-button size="small" circle @click="prevMonth">
              <el-icon><ArrowLeft /></el-icon>
            </el-button>
            <el-button size="small" circle @click="nextMonth">
              <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </div>

        <div class="calendar-weekdays">
          <span v-for="day in weekDays" :key="day" class="weekday">{{ day }}</span>
        </div>

        <div class="calendar-grid">
          <div 
            v-for="(day, index) in calendarDays" :key="index"
            :class="['calendar-day', { 
              'current-month': day.isCurrentMonth,
              'today': day.isToday,
              'checked': day.isChecked
            }]"
          >
            {{ day.day }}
          </div>
        </div>

        <div class="calendar-footer">
          <p>{{ '每天只能签到一次' }}</p>
        </div>

        <div class="checkin-hints">
          <ul>
            <li>{{ '每日签到获取随机配额奖励' }}</li>
            <li>{{ '奖励将直接添加到您的余额中' }}</li>
            <li>{{ '不要重复签到；每天一次' }}</li>
          </ul>
        </div>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Calendar, Star, ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { getCheckinStatus, performCheckin } from '../api'
import { isApiSuccess } from '@/utils/axios'

const checkinEnabled = ref(true)
const checkedToday = ref(false)
const checkinLoading = ref(false)
const collapsed = ref(false)
const currentMonth = ref(new Date())
const checkinRecords = ref<{ date: string; quota: number }[]>([])
const totalCheckins = ref(0)
const monthlyQuota = ref(0)
const daysInMonth = ref(0)
const minQuota = ref(10)
const maxQuota = ref(50)

const emit = defineEmits<{
  (e: 'update'): void
}>()
const weekDays = computed(() => ['日', '一', '二', '三', '四', '五', '六'])

const currentMonthStr = computed(() => {
  const d = currentMonth.value
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
})

const calendarDays = computed(() => {
  const days: any[] = []
  const year = currentMonth.value.getFullYear()
  const month = currentMonth.value.getMonth()
  const firstDay = new Date(year, month, 1)
  const lastDay = new Date(year, month + 1, 0)
  const today = new Date()
  
  // Previous month padding
  for (let i = 0; i < firstDay.getDay(); i++) {
    const d = new Date(year, month, -firstDay.getDay() + i + 1)
    days.push({ day: d.getDate(), isCurrentMonth: false, isToday: false, isChecked: false })
  }
  
  // Current month days
  for (let i = 1; i <= lastDay.getDate(); i++) {
    const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(i).padStart(2, '0')}`
    const isToday = today.getFullYear() === year && today.getMonth() === month && today.getDate() === i
    const checkinRecord = checkinRecords.value.find(r => r.date === dateStr)
    days.push({ day: i, isCurrentMonth: true, isToday, isChecked: !!checkinRecord })
  }
  
  // Next month padding
  const remaining = 7 - (days.length % 7)
  if (remaining < 7) {
    for (let i = 1; i <= remaining; i++) {
      days.push({ day: i, isCurrentMonth: false, isToday: false, isChecked: false })
    }
  }
  return days
})

function prevMonth() {
  currentMonth.value = new Date(currentMonth.value.getFullYear(), currentMonth.value.getMonth() - 1, 1)
  loadCheckinStatus()
}

function nextMonth() {
  currentMonth.value = new Date(currentMonth.value.getFullYear(), currentMonth.value.getMonth() + 1, 1)
  loadCheckinStatus()
}

async function handleCheckin() {
  checkinLoading.value = true
  try {
    const response = await performCheckin()
    if (!isApiSuccess(response)) {
      ElMessage.error(response.message || '签到失败')
      return
    }
    const quotaAwarded = response.data?.quota_awarded ?? 0
    ElMessage.success(`签到成功，获得 ${quotaAwarded} 元`)
    await loadCheckinStatus()
    emit('update')
  } catch (error: any) {
    ElMessage.error(error?.response?.data?.message || '签到失败')
  } finally {
    checkinLoading.value = false
  }
}

async function loadCheckinStatus() {
  checkinLoading.value = true
  try {
    const response = await getCheckinStatus(currentMonthStr.value)
    if (!isApiSuccess(response) || !response.data) {
      ElMessage.error(response.message || '加载签到状态失败')
      return
    }
    const data = response.data
    const stats = data.stats || {}
    checkinEnabled.value = data.enabled !== false
    minQuota.value = data.min_quota ?? minQuota.value
    maxQuota.value = data.max_quota ?? maxQuota.value
    const checkedDates = stats.checked_dates || []
    checkinRecords.value = checkedDates.map(date => ({ date, quota: 0 }))
    checkedToday.value = Boolean(stats.checked_today ?? stats.checked_in_today)
    totalCheckins.value = Number(stats.checkin_count || 0)
    monthlyQuota.value = Number(stats.total_quota || 0)
    daysInMonth.value = Number(stats.days_in_month || 0)
  } catch (error: any) {
    ElMessage.error(error?.response?.data?.message || '加载签到状态失败')
  } finally {
    checkinLoading.value = false
  }
}

onMounted(() => {
  loadCheckinStatus()
})
</script>

<style scoped lang="scss">
.checkin-card {
  border-radius: 12px;
  overflow: hidden;

  :deep(.el-card__body) {
    padding: 0;
  }
}

.checkin-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  padding: 20px;
  border-bottom: 1px solid #e5e7eb;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;

  .el-icon {
    font-size: 24px;
  }
}

.header-info {
  flex: 1;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.header-desc {
  font-size: 14px;
  color: #6b7280;
}

.checkin-content {
  padding: 0 20px 20px;
}

.checkin-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  border-bottom: 1px solid #e5e7eb;
  margin: 0 -20px;
}

.stat-item {
  text-align: center;
  padding: 16px 20px;
  border-right: 1px solid #e5e7eb;

  &:last-child {
    border-right: none;
  }
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
}

.stat-label {
  font-size: 12px;
  color: #6b7280;
  margin-top: 4px;
}

.calendar-section {
  margin-top: 20px;
}

.calendar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.calendar-month {
  font-size: 14px;
  font-weight: 600;
}

.calendar-nav {
  display: flex;
  gap: 4px;
}

.calendar-weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
  margin-bottom: 8px;
}

.weekday {
  text-align: center;
  font-size: 12px;
  color: #6b7280;
  font-weight: 600;
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
}

.calendar-day {
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  border-radius: 8px;
  color: #9ca3af;

  &.current-month {
    color: #4b5563;
  }

  &.today {
    background: #667eea;
    color: white;
    font-weight: 600;
  }

  &.checked {
    position: relative;
    font-weight: 600;

    &::after {
      content: '';
      position: absolute;
      bottom: 6px;
      width: 6px;
      height: 6px;
      background: #10b981;
      border-radius: 50%;
    }
  }
}

.calendar-footer {
  text-align: center;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e5e7eb;

  p {
    font-size: 12px;
    color: #6b7280;
    margin: 0;
  }
}

.checkin-hints {
  margin-top: 16px;
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
  border: 1px solid #e5e7eb;

  ul {
    margin: 0;
    padding-left: 18px;
    font-size: 12px;
    color: #4b5563;

    li {
      margin-bottom: 4px;

      &:last-child {
        margin-bottom: 0;
      }
    }
  }
}
</style>
