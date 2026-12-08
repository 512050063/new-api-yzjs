
// ============================================================================
// Usage Logs Constants
// ============================================================================

/**
 * Default log statistics
 */
export const DEFAULT_LOG_STATS = {
  quota: 0,
  rpm: 0,
  tpm: 0,
}

/**
 * Default empty logs data
 */
export const DEFAULT_LOGS_DATA = {
  items: [],
  total: 0,
}

// ============================================================================
// Log Type Constants
// ============================================================================

/**
 * Log type enum
 */
export const LOG_TYPE_ENUM = {
  UNKNOWN: 0,
  TOPUP: 1,
  CONSUME: 2,
  MANAGE: 3,
  SYSTEM: 4,
  ERROR: 5,
  REFUND: 6,
} as const

/**
 * Log types with labels and colors for display
 */
export const LOG_TYPES = [
  { value: 0, label: '未知', color: 'info' as const },
  { value: 1, label: '充值', color: 'success' as const },
  { value: 2, label: '消费', color: 'primary' as const },
  { value: 3, label: '管理', color: 'warning' as const },
  { value: 4, label: '系统', color: 'info' as const },
  { value: 5, label: '错误', color: 'danger' as const },
  { value: 6, label: '退款', color: 'success' as const },
] as const

/**
 * Log types that have detailed information
 */
export const DISPLAYABLE_LOG_TYPES = [0, 2, 5, 6] as const

/**
 * Log types that show timing information
 */
export const TIMING_LOG_TYPES = [2, 5] as const

// ============================================================================
// Midjourney (Drawing) Constants
// ============================================================================

/**
 * Midjourney task types
 */
export const MJ_TASK_TYPES = {
  IMAGINE: 'IMAGINE',
  UPSCALE: 'UPSCALE',
  VIDEO: 'VIDEO',
  EDITS: 'EDITS',
  VARIATION: 'VARIATION',
  HIGH_VARIATION: 'HIGH_VARIATION',
  LOW_VARIATION: 'LOW_VARIATION',
  PAN: 'PAN',
  DESCRIBE: 'DESCRIBE',
  BLEND: 'BLEND',
  UPLOAD: 'UPLOAD',
  SHORTEN: 'SHORTEN',
  REROLL: 'REROLL',
  INPAINT: 'INPAINT',
  SWAP_FACE: 'SWAP_FACE',
  ZOOM: 'ZOOM',
  CUSTOM_ZOOM: 'CUSTOM_ZOOM',
  MODAL: 'MODAL',
} as const

/**
 * Midjourney task statuses
 */
export const MJ_TASK_STATUS = {
  NOT_START: 'NOT_START',
  SUBMITTED: 'SUBMITTED',
  IN_PROGRESS: 'IN_PROGRESS',
  SUCCESS: 'SUCCESS',
  FAILURE: 'FAILURE',
  MODAL: 'MODAL',
} as const

/**
 * Midjourney submit result codes
 */
export const MJ_SUBMIT_RESULT_CODES = {
  NOT_SUBMITTED: 0,
  SUBMITTED: 1,
  WAITING: 21,
  DUPLICATE: 22,
} as const

/**
 * Midjourney task type mappings (label and color)
 */
export const MJ_TASK_TYPE_MAPPINGS: Record<string, { label: string; color: string }> = {
  [MJ_TASK_TYPES.IMAGINE]: { label: '绘图', color: 'primary' },
  [MJ_TASK_TYPES.UPSCALE]: { label: '放大', color: 'warning' },
  [MJ_TASK_TYPES.VIDEO]: { label: '视频', color: 'warning' },
  [MJ_TASK_TYPES.EDITS]: { label: '编辑', color: 'warning' },
  [MJ_TASK_TYPES.VARIATION]: { label: '变换', color: 'purple' },
  [MJ_TASK_TYPES.HIGH_VARIATION]: { label: '强变换', color: 'purple' },
  [MJ_TASK_TYPES.LOW_VARIATION]: { label: '弱变换', color: 'purple' },
  [MJ_TASK_TYPES.PAN]: { label: '平移', color: 'cyan' },
  [MJ_TASK_TYPES.DESCRIBE]: { label: '描述', color: 'yellow' },
  [MJ_TASK_TYPES.BLEND]: { label: '混合', color: 'success' },
  [MJ_TASK_TYPES.UPLOAD]: { label: '上传', color: 'primary' },
  [MJ_TASK_TYPES.SHORTEN]: { label: '缩词', color: 'pink' },
  [MJ_TASK_TYPES.REROLL]: { label: '重绘', color: 'indigo' },
  [MJ_TASK_TYPES.INPAINT]: { label: '局部重绘', color: 'teal' },
  [MJ_TASK_TYPES.SWAP_FACE]: { label: '换脸', color: 'purple' },
  [MJ_TASK_TYPES.ZOOM]: { label: '缩放', color: 'success' },
  [MJ_TASK_TYPES.CUSTOM_ZOOM]: { label: '自定义缩放', color: 'success' },
}

/**
 * Midjourney status mappings
 */
export const MJ_STATUS_MAPPINGS: Record<string, { label: string; color: string }> = {
  [MJ_TASK_STATUS.SUCCESS]: { label: '成功', color: 'success' },
  [MJ_TASK_STATUS.NOT_START]: { label: '未启动', color: 'info' },
  [MJ_TASK_STATUS.SUBMITTED]: { label: '已提交', color: 'warning' },
  [MJ_TASK_STATUS.IN_PROGRESS]: { label: '处理中', color: 'primary' },
  [MJ_TASK_STATUS.FAILURE]: { label: '失败', color: 'danger' },
  [MJ_TASK_STATUS.MODAL]: { label: '等待中', color: 'warning' },
}

// ============================================================================
// Task Log Constants
// ============================================================================

/**
 * Task action types
 */
export const TASK_ACTIONS = {
  MUSIC: 'MUSIC',
  LYRICS: 'LYRICS',
  GENERATE: 'generate',
  TEXT_GENERATE: 'textGenerate',
  FIRST_TAIL_GENERATE: 'firstTailGenerate',
  REFERENCE_GENERATE: 'referenceGenerate',
  REMIX_GENERATE: 'remixGenerate',
} as const

/**
 * Task statuses
 */
export const TASK_STATUS = {
  NOT_START: 'NOT_START',
  SUBMITTED: 'SUBMITTED',
  IN_PROGRESS: 'IN_PROGRESS',
  SUCCESS: 'SUCCESS',
  FAILURE: 'FAILURE',
  QUEUED: 'QUEUED',
  UNKNOWN: 'UNKNOWN',
} as const

/**
 * Task platforms
 */
export const TASK_PLATFORMS = {
  SUNO: 'suno',
  KLING: 'kling',
  RUNWAY: 'runway',
  LUMA: 'luma',
  VIGGLE: 'viggle',
} as const

/**
 * Task action type mappings
 */
export const TASK_ACTION_MAPPINGS: Record<string, { label: string; color: string }> = {
  [TASK_ACTIONS.MUSIC]: { label: '生成音乐', color: 'info' },
  [TASK_ACTIONS.LYRICS]: { label: '生成歌词', color: 'pink' },
  [TASK_ACTIONS.GENERATE]: { label: '图生视频', color: 'primary' },
  [TASK_ACTIONS.TEXT_GENERATE]: { label: '文生视频', color: 'primary' },
  [TASK_ACTIONS.FIRST_TAIL_GENERATE]: { label: '首尾生视频', color: 'primary' },
  [TASK_ACTIONS.REFERENCE_GENERATE]: { label: '参照生视频', color: 'primary' },
  [TASK_ACTIONS.REMIX_GENERATE]: { label: '视频Remix', color: 'primary' },
}

/**
 * Task status mappings
 */
export const TASK_STATUS_MAPPINGS: Record<string, { label: string; color: string }> = {
  [TASK_STATUS.SUCCESS]: { label: '成功', color: 'success' },
  [TASK_STATUS.NOT_START]: { label: '未启动', color: 'info' },
  [TASK_STATUS.SUBMITTED]: { label: '已提交', color: 'warning' },
  [TASK_STATUS.IN_PROGRESS]: { label: '处理中', color: 'primary' },
  [TASK_STATUS.FAILURE]: { label: '失败', color: 'danger' },
  [TASK_STATUS.QUEUED]: { label: '排队中', color: 'warning' },
  [TASK_STATUS.UNKNOWN]: { label: '未知', color: 'info' },
}

/**
 * Task platform mappings
 */
export const TASK_PLATFORM_MAPPINGS: Record<string, { label: string; color: string }> = {
  [TASK_PLATFORMS.SUNO]: { label: 'Suno', color: 'success' },
  [TASK_PLATFORMS.KLING]: { label: 'Kling', color: 'primary' },
  [TASK_PLATFORMS.RUNWAY]: { label: 'Runway', color: 'purple' },
  [TASK_PLATFORMS.LUMA]: { label: 'Luma', color: 'warning' },
  [TASK_PLATFORMS.VIGGLE]: { label: 'Viggle', color: 'pink' },
}

// ============================================================================
// Time Range Presets
// ============================================================================

export const TIME_RANGE_PRESETS = [
  { days: 1, label: '24小时' },
  { days: 7, label: '7天' },
  { days: 14, label: '14天' },
  { days: 30, label: '30天' },
] as const

// ============================================================================
// Pagination
// ============================================================================

export const DEFAULT_PAGE_SIZE = 20
export const PAGE_SIZE_OPTIONS = [10, 20, 50, 100] as const

