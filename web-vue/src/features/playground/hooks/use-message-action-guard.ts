
import { ElMessage } from 'element-plus'
import { MESSAGE_ACTION_LABELS } from '../constants'

export function useMessageActionGuard(isGenerating: boolean) {
  function guardAction<T extends (...args: any[]) => any>(
    action: T
  ): (...args: Parameters<T>) => void {
    return (...args: Parameters<T>) => {
      if (isGenerating) {
        ElMessage.warning(MESSAGE_ACTION_LABELS.WAIT_GENERATION)
        return
      }
      action(...args)
    }
  }

  return {
    guardAction,
  }
}

