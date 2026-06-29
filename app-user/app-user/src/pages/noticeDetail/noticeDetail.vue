<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { searchNoticeApi, type Notice } from '@/services/reservation'

const noticeId = ref<number>()
const notice = ref<Notice | null>(null)
const isLoading = ref(false)

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1] as any
  const options = currentPage.options || {}
  noticeId.value = parseInt(options.id)
  
  if (noticeId.value) {
    loadNoticeDetail()
  }
})

const loadNoticeDetail = async () => {
  if (!noticeId.value) {
    return
  }
  
  isLoading.value = true
  
  try {
    const res = await searchNoticeApi()
    if (res.code === '200' && res.data) {
      const found = res.data.find((item: Notice) => item.id === noticeId.value)
      if (found) {
        notice.value = found
      } else {
        uni.showToast({
          title: '公告不存在',
          icon: 'none'
        })
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      }
    }
  } catch (error) {
    console.error('加载公告详情失败：', error)
    uni.showToast({
      title: '加载失败，请稍后重试',
      icon: 'none'
    })
  } finally {
    isLoading.value = false
  }
}

const formatDateTime = (dateStr: string) => {
  try {
    const date = new Date(dateStr.replace(/-/g, '/'))
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}`
  } catch (error) {
    console.error('日期解析失败：', dateStr, error)
    const parts = dateStr.split(' ')
    if (parts.length >= 2) {
      return `${parts[0].replace(/-/g, '/')} ${parts[1].substring(0, 5)}`
    }
    return dateStr.replace(/-/g, '/')
  }
}
</script>

<template>
  <view class="detail-container">
    <view v-if="isLoading" class="loading">
      <text>加载中...</text>
    </view>
    
    <view v-else-if="notice" class="detail-content">
      <view class="title-section">
        <text class="notice-title">{{ notice.title }}</text>
        <text class="notice-time">{{ formatDateTime(notice.createTime) }}</text>
      </view>
      
      <view class="content-section">
        <text class="notice-content">{{ notice.content }}</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.detail-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding: 20rpx;
}

.loading {
  text-align: center;
  padding: 100rpx 0;
  color: #999;
  font-size: 28rpx;
}

.detail-content {
  background: #fff;
  border-radius: 20rpx;
  padding: 40rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.title-section {
  text-align: center;
  margin-bottom: 40rpx;
  padding-bottom: 30rpx;
  border-bottom: 2rpx solid #f0f0f0;
}

.notice-title {
  display: block;
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.notice-time {
  display: block;
  font-size: 26rpx;
  color: #999;
}

.content-section {
  padding: 20rpx 0;
}

.notice-content {
  font-size: 30rpx;
  color: #333;
  line-height: 1.8;
}
</style>