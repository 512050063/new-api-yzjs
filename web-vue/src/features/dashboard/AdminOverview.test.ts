import { mount } from '@vue/test-utils'
import { describe, expect, it, vi } from 'vitest'
import AdminOverview from './AdminOverview.vue'
import { getAdminDashboardOverview } from './api'
import { formatDateTimeForApi } from '@/utils/format'

vi.mock('./api', () => ({
  getAdminDashboardOverview: vi.fn().mockResolvedValue({ success: true, data: {} })
}))

vi.mock('@/utils/axios', () => ({
  isApiSuccess: (response: { success: boolean }) => response.success
}))

vi.mock('@/utils/format', () => ({
  formatDateTimeForApi: () => '2026-07-17 10:02:24'
}))

describe('AdminOverview', () => {
  it('sends epoch milliseconds for the dashboard date range', async () => {
    const start = new Date(2026, 6, 17, 10, 2, 24)
    const end = new Date(2026, 6, 24, 10, 2, 24)

    mount(AdminOverview, {
      props: { dateRange: [start, end] },
      global: {
        stubs: {
          'el-alert': true,
          'el-button': true,
          'el-col': true,
          'el-date-picker': true,
          'el-option': true,
          'el-row': true,
          'el-select': true,
          AdminDetailModal: true,
          AdminMetricCards: true,
          AdminSectionTable: true
        }
      }
    })

    await vi.waitFor(() => {
      expect(getAdminDashboardOverview).toHaveBeenCalledWith({
        startTime: formatDateTimeForApi(start),
        endTime: formatDateTimeForApi(end),
        metric: 'quota'
      })
    })
  })
})
