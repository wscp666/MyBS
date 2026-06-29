<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useMemberStore } from '@/stores'
import {
  searchFinalStatus0Api,
  searchFinalStatus1Api,
  searchFinalStatus2Api,
  searchFinalStatus3Api,
  cancelFinalStatusApi,
  type ReservationRecord
} from '@/services/reservation'

const memberStore = useMemberStore()

const currentTab = ref(0)
const tabs = ['预约中', '已通过', '已取消', '已驳回']
const recordList = ref<ReservationRecord[]>([])
const isLoading = ref(false)
const showCancelModal = ref(false)
const currentCancelId = ref<number | null>(null)

onMounted(() => {
  console.log('records页面mounted')
  loadRecords()
})

onShow(() => {
  console.log('records页面显示，刷新数据，当前标签:', currentTab.value)
  loadRecords()
})

const loadRecords = async () => {
  console.log('开始加载记录，当前标签:', currentTab.value)
  const visitorId = memberStore.profile?.visitorId
  if (!visitorId) {
    uni.showToast({
      title: '请先登录',
      icon: 'none'
    })
    return
  }
  
  isLoading.value = true
  
  try {
    let res
    switch (currentTab.value) {
      case 0:
        console.log('调用searchFinalStatus0Api')
        res = await searchFinalStatus0Api(visitorId)
        break
      case 1:
        console.log('调用searchFinalStatus1Api')
        res = await searchFinalStatus1Api(visitorId)
        break
      case 2:
        console.log('调用searchFinalStatus2Api')
        res = await searchFinalStatus2Api(visitorId)
        break
      case 3:
        console.log('调用searchFinalStatus3Api')
        res = await searchFinalStatus3Api(visitorId)
        break
    }
    
    console.log('API响应:', res)
    if (res && res.code === '200' && res.data) {
      recordList.value = res.data
      console.log('加载成功，记录数量:', recordList.value.length)
    } else {
      recordList.value = []
      console.log('加载失败或无数据')
    }
  } catch (error) {
    console.error('加载预约记录失败：', error)
    uni.showToast({
      title: '加载失败，请稍后重试',
      icon: 'none'
    })
  } finally {
    isLoading.value = false
  }
}

const handleTabChange = (index: number) => {
  currentTab.value = index
  loadRecords()
}

const getStatusText = (record: ReservationRecord) => {
  if (record.status === 2) {
    return '已驳回'
  }
  
  switch (record.finalStatus) {
    case 0:
      return '预约中'
    case 1:
      return '已通过'
    case 2:
      return '已取消'
    case 3:
      return '已驳回'
    default:
      return '未知'
  }
}

const getStatusClass = (record: ReservationRecord) => {
  if (record.status === 2) {
    return 'status-rejected'
  }
  
  switch (record.finalStatus) {
    case 0:
      return 'status-pending'
    case 1:
      return 'status-approved'
    case 2:
      return 'status-cancelled'
    case 3:
      return 'status-rejected'
    default:
      return ''
  }
}

const handleCardClick = (record: ReservationRecord) => {
  uni.navigateTo({
    url: `/pages/detail/detail?id=${record.id}`
  })
}

const handleCancel = (id: number) => {
  currentCancelId.value = id
  showCancelModal.value = true
}

const confirmCancel = async () => {
  if (!currentCancelId.value) {
    return
  }
  
  try {
    const res = await cancelFinalStatusApi(currentCancelId.value)
    if (res.code === '200') {
      uni.showToast({
        title: '取消成功',
        icon: 'success'
      })
      showCancelModal.value = false
      loadRecords()
    } else {
      uni.showToast({
        title: res.msg || '取消失败',
        icon: 'none'
      })
    }
  } catch (error) {
    console.error('取消预约失败：', error)
    uni.showToast({
      title: '取消失败，请稍后重试',
      icon: 'none'
    })
  }
}

const cancelCancel = () => {
  showCancelModal.value = false
  currentCancelId.value = null
}
</script>

<template>
  <view class="records-container">
    <view class="tabs">
      <view 
        v-for="(tab, index) in tabs" 
        :key="index"
        class="tab-item"
        :class="{ active: currentTab === index }"
        @tap="handleTabChange(index)"
      >
        {{ tab }}
      </view>
    </view>
    
    <view class="records-list">
      <view v-if="isLoading" class="loading">
        <text>加载中...</text>
      </view>
      
      <view v-else-if="recordList.length === 0" class="empty">
        <text>暂无记录</text>
      </view>
      
      <view 
        v-else
        v-for="record in recordList" 
        :key="record.id" 
        class="record-card"
        @tap="handleCardClick(record)"
      >
        <view class="card-header">
          <view :class="['status-badge', getStatusClass(record)]">
            {{ getStatusText(record) }}
          </view>
        </view>
        
        <view class="card-body">
          <view class="info-row">
            <text class="info-label">预约日期：</text>
            <text class="info-value">{{ record.date }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">开始时间：</text>
            <text class="info-value">{{ record.startTime }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">结束时间：</text>
            <text class="info-value">{{ record.endTime }}</text>
          </view>
        </view>
        
        <view v-if="record.finalStatus === 0" class="card-footer">
          <button class="cancel-btn" @click.stop="() => handleCancel(record.id)">取消预约</button>
        </view>
      </view>
    </view>
    
    <view v-if="showCancelModal" class="modal-mask" @tap="cancelCancel">
      <view class="modal-content" @tap.stop>
        <view class="modal-title">确认取消</view>
        <view class="modal-message">确定要取消这条预约吗？</view>
        <view class="modal-buttons">
          <button class="modal-btn cancel" @tap="cancelCancel">取消</button>
          <button class="modal-btn confirm" @tap="confirmCancel">确认</button>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.records-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.tabs {
  display: flex;
  background: #fff;
  padding: 20rpx 0;
  position: sticky;
  top: 0;
  z-index: 10;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 20rpx 0;
  font-size: 28rpx;
  color: #666;
  position: relative;
  
  &.active {
    color: #667eea;
    font-weight: bold;
    
    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 50%;
      transform: translateX(-50%);
      width: 60rpx;
      height: 4rpx;
      background: #667eea;
      border-radius: 2rpx;
    }
  }
}

.records-list {
  padding: 20rpx;
}

.loading,
.empty {
  text-align: center;
  padding: 100rpx 0;
  color: #999;
  font-size: 28rpx;
}

.record-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: flex-start;
  margin-bottom: 20rpx;
}

.status-badge {
  padding: 8rpx 20rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  font-weight: bold;
  
  &.status-pending {
    background: #fff3e0;
    color: #ff9800;
  }
  
  &.status-approved {
    background: #e8f5e9;
    color: #4caf50;
  }
  
  &.status-cancelled {
    background: #f5f5f5;
    color: #999;
  }
  
  &.status-rejected {
    background: #ffebee;
    color: #f44336;
  }
}

.card-body {
  .info-row {
    display: flex;
    margin-bottom: 15rpx;
    
    &:last-child {
      margin-bottom: 0;
    }
  }
  
  .info-label {
    font-size: 28rpx;
    color: #666;
    width: 160rpx;
    flex-shrink: 0;
  }
  
  .info-value {
    font-size: 28rpx;
    color: #333;
    flex: 1;
  }
}

.card-footer {
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #f0f0f0;
  text-align: right;
}

.cancel-btn {
  background: #f44336;
  color: #fff;
  border: none;
  padding: 15rpx 40rpx;
  border-radius: 30rpx;
  font-size: 26rpx;
}

.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: #fff;
  border-radius: 20rpx;
  padding: 40rpx;
  width: 80%;
  max-width: 500rpx;
}

.modal-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  text-align: center;
  margin-bottom: 30rpx;
}

.modal-message {
  font-size: 28rpx;
  color: #666;
  text-align: center;
  margin-bottom: 40rpx;
}

.modal-buttons {
  display: flex;
  gap: 20rpx;
}

.modal-btn {
  flex: 1;
  height: 80rpx;
  border: none;
  border-radius: 40rpx;
  font-size: 28rpx;
  
  &.cancel {
    background: #f0f0f0;
    color: #666;
  }
  
  &.confirm {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
  }
}
</style>