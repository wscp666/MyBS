import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface UserProfile {
  visitorId?: string
  name?: string
  password?: string
  status?: number
  reason?: string
  createTime?: string
  idType?: string
  idNumber?: string
  department?: string
}

// 定义 Store
export const useMemberStore = defineStore(
  'member',
  () => {
    // 会员信息
    const profile = ref<UserProfile>()

    // 保存会员信息，登录时使用
    const setProfile = (val: UserProfile) => {
      profile.value = val
    }

    // 清理会员信息，退出时使用
    const clearProfile = () => {
      profile.value = undefined
    }

    // 记得 return
    return {
      profile,
      setProfile,
      clearProfile,
    }
  },
  // TODO: 持久化
  {
    persist: true,
  },
)