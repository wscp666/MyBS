<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { searchNoticeApi, type Notice } from '@/services/reservation'

const noticeList = ref<Notice[]>([])
const isLoading = ref(false)

onMounted(() => {
  loadNotices()
})

const loadNotices = async () => {
  isLoading.value = true
  
  try {
    const res = await searchNoticeApi()
    if (res.code === '200' && res.data) {
      noticeList.value = res.data.sort((a, b) => {
        if (a.grade !== b.grade) {
          return a.grade - b.grade
        }
        return new Date(b.createTime).getTime() - new Date(a.createTime).getTime()
      })
    } else {
      noticeList.value = []
    }
  } catch (error) {
    console.error('加载公告失败：', error)
    uni.showToast({
      title: '加载失败，请稍后重试',
      icon: 'none'
    })
  } finally {
    isLoading.value = false
  }
}

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const handleNoticeClick = (notice: Notice) => {
  uni.navigateTo({
    url: `/pages/noticeDetail/noticeDetail?id=${notice.id}`
  })
}

const truncateTitle = (title: string, maxLength: number = 20) => {
  if (title.length <= maxLength) {
    return title
  }
  return title.substring(0, maxLength) + '...'
}
</script>

<template>
  <view class="notices-container">
    <view v-if="isLoading" class="loading">
      <text>加载中...</text>
    </view>
    
    <view v-else-if="noticeList.length === 0" class="empty">
      <text>暂无公告</text>
    </view>
    
    <view 
      v-else
      v-for="notice in noticeList" 
      :key="notice.id" 
      class="notice-item"
      @tap="handleNoticeClick(notice)"
    >
      <view class="notice-left">
        <text class="notice-title">{{ truncateTitle(notice.title) }}</text>
      </view>
      <view class="notice-right">
        <text class="notice-date">{{ formatDate(notice.createTime) }}</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.notices-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding: 20rpx;
}

.loading,
.empty {
  text-align: center;
  padding: 100rpx 0;
  color: #999;
  font-size: 28rpx;
}

.notice-item {
  background: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
  
  &:active {
    background: #f8f8f8;
  }
}

.notice-left {
  flex: 1;
  margin-right: 20rpx;
}

.notice-title {
  font-size: 32rpx;
  color: #333;
  font-weight: bold;
}

.notice-right {
  flex-shrink: 0;
}

.notice-date {
  font-size: 26rpx;
  color: #999;
}
</style>