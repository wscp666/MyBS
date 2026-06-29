import { ref } from 'vue'

const pendingCount = ref(0)
const refreshCallback = ref(null)

export function useAuditStore() {
  const setPendingCount = (count) => {
    pendingCount.value = count
  }

  const getPendingCount = () => {
    return pendingCount.value
  }

  const setRefreshCallback = (callback) => {
    refreshCallback.value = callback
  }

  const refreshPendingCount = () => {
    if (refreshCallback.value) {
      refreshCallback.value()
    }
  }

  return {
    pendingCount,
    setPendingCount,
    getPendingCount,
    setRefreshCallback,
    refreshPendingCount
  }
}