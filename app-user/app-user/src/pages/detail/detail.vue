<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useMemberStore } from '@/stores'
import {
  searchFinalStatus0Api,
  searchFinalStatus1Api,
  searchFinalStatus2Api,
  searchFinalStatus3Api,
  cancelFinalStatusApi,
  enterCampusApi,
  leaveCampusApi,
  payParkingFeeApi,
  type ReservationRecord
} from '@/services/reservation'

const memberStore = useMemberStore()

const recordId = ref<number>()
const record = ref<ReservationRecord | null>(null)
const isLoading = ref(false)
const showCancelModal = ref(false)
const showPaymentModal = ref(false)
const showLeaveModal = ref(false)
const paymentInfo = ref<{ duration: string; money: number } | null>(null)
const isProcessing = ref(false)

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1] as any
  const options = currentPage.options || {}
  recordId.value = parseInt(options.id)
  
  if (recordId.value) {
    loadRecordDetail()
  }
})

const loadRecordDetail = async () => {
  if (!recordId.value) {
    return
  }
  
  isLoading.value = true
  
  try {
    const visitorId = memberStore.profile?.visitorId
    if (!visitorId) {
      uni.showToast({
        title: '请先登录',
        icon: 'none'
      })
      return
    }
    
    let res
    const apis = [searchFinalStatus0Api, searchFinalStatus1Api, searchFinalStatus2Api, searchFinalStatus3Api]
    
    for (const api of apis) {
      res = await api(visitorId)
      if (res.code === '200' && res.data) {
        const found = res.data.find((item: ReservationRecord) => item.id === recordId.value)
        if (found) {
          record.value = found
          break
        }
      }
    }
    
    if (!record.value) {
      uni.showToast({
        title: '记录不存在',
        icon: 'none'
      })
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    }
  } catch (error) {
    console.error('加载记录详情失败：', error)
    uni.showToast({
      title: '加载失败，请稍后重试',
      icon: 'none'
    })
  } finally {
    isLoading.value = false
  }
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

const maskIdNumber = (idNumber: string) => {
  if (!idNumber || idNumber.length < 4) {
    return idNumber
  }
  return idNumber.substring(0, 3) + '********' + idNumber.substring(idNumber.length - 4)
}

const handleCancel = () => {
  if (!record.value || record.value.finalStatus !== 0) {
    return
  }
  showCancelModal.value = true
}

const confirmCancel = async () => {
  if (!recordId.value) {
    return
  }
  
  try {
    const res = await cancelFinalStatusApi(recordId.value)
    if (res.code === '200') {
      console.log('取消预约成功')
      uni.showToast({
        title: '取消成功',
        icon: 'success'
      })
      showCancelModal.value = false
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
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
}

const handleEnterCampus = async () => {
  if (!recordId.value || isProcessing.value) {
    return
  }
  
  isProcessing.value = true
  
  try {
    const res = await enterCampusApi(recordId.value)
    if (res.code === '200') {
      uni.showToast({
        title: '成功入校',
        icon: 'success'
      })
      await loadRecordDetail()
    } else {
      uni.showToast({
        title: res.msg || '入校失败',
        icon: 'none'
      })
    }
  } catch (error) {
    console.error('入校失败：', error)
    uni.showToast({
      title: '入校失败，请稍后重试',
      icon: 'none'
    })
  } finally {
    isProcessing.value = false
  }
}

const handleLeaveCampus = () => {
  if (!recordId.value || isProcessing.value) {
    return
  }
  showLeaveModal.value = true
}

const confirmLeaveCampus = async () => {
  if (!recordId.value || isProcessing.value) {
    return
  }
  
  isProcessing.value = true
  
  try {
    const res = await leaveCampusApi(recordId.value)
    if (res.code === '200') {
      paymentInfo.value = {
        duration: res.data.duration,
        money: res.data.money
      }
      showLeaveModal.value = false
      showPaymentModal.value = true
      await loadRecordDetail()
    } else {
      uni.showToast({
        title: res.msg || '出校失败',
        icon: 'none'
      })
    }
  } catch (error) {
    console.error('出校失败：', error)
    uni.showToast({
      title: '出校失败，请稍后重试',
      icon: 'none'
    })
  } finally {
    isProcessing.value = false
  }
}

const cancelLeaveCampus = () => {
  showLeaveModal.value = false
}

const handlePayment = async () => {
  if (!recordId.value || !paymentInfo.value || isProcessing.value) {
    return
  }
  
  isProcessing.value = true
  
  try {
    const res = await payParkingFeeApi(recordId.value, paymentInfo.value.money)
    if (res.code === '200') {
      uni.showToast({
        title: '付款成功，出校成功',
        icon: 'success'
      })
      showPaymentModal.value = false
      paymentInfo.value = null
      await loadRecordDetail()
    } else {
      uni.showToast({
        title: res.msg || '付款失败',
        icon: 'none'
      })
    }
  } catch (error) {
    console.error('付款失败：', error)
    uni.showToast({
      title: '付款失败，请稍后重试',
      icon: 'none'
    })
  } finally {
    isProcessing.value = false
  }
}

const closePaymentModal = () => {
  showPaymentModal.value = false
  paymentInfo.value = null
}
</script>

<template>
  <view class="detail-container">
    <view v-if="isLoading" class="loading">
      <text>加载中...</text>
    </view>
    
    <view v-else-if="record" class="detail-content">
      <view class="status-section">
        <view :class="['status-badge', getStatusClass(record)]">
          {{ getStatusText(record) }}
        </view>
      </view>
      
      <view class="info-section">
        <view class="section-title">预约信息</view>
        
        <view class="info-item">
          <text class="info-label">预约日期</text>
          <text class="info-value">{{ record.date }}</text>
        </view>
        
        <view class="info-item">
          <text class="info-label">开始时间</text>
          <text class="info-value">{{ record.startTime }}</text>
        </view>
        
        <view class="info-item">
          <text class="info-label">结束时间</text>
          <text class="info-value">{{ record.endTime }}</text>
        </view>
        
        <view class="info-item">
          <text class="info-label">到访校区</text>
          <text class="info-value">{{ record.campus }}</text>
        </view>
        
        <view class="info-item">
          <text class="info-label">被访人姓名</text>
          <text class="info-value">{{ record.name }}</text>
        </view>
      </view>
      
      <view class="info-section">
        <view class="section-title">访客信息</view>
        
        <view class="info-item">
          <text class="info-label">访客姓名</text>
          <text class="info-value">{{ record.visitorName }}</text>
        </view>
        
        <view class="info-item">
          <text class="info-label">访客电话</text>
          <text class="info-value">{{ record.visitorId }}</text>
        </view>
        
        <view class="info-item">
          <text class="info-label">证件类型</text>
          <text class="info-value">{{ record.idType }}</text>
        </view>
        
        <view class="info-item">
          <text class="info-label">证件号码</text>
          <text class="info-value">{{ maskIdNumber(record.idNumber) }}</text>
        </view>
        
        <view class="info-item">
          <text class="info-label">车牌号</text>
          <text class="info-value">{{ record.plateNumber }}</text>
        </view>
        
        <view class="info-item">
          <text class="info-label">入校原因</text>
          <text class="info-value">{{ record.reason }}</text>
        </view>
      </view>

      <view v-if="record.finalStatus === 1 && record.passTime && record.leftTime" class="info-section">
        <view class="section-title">入校信息</view>
        
        <view class="info-item">
          <text class="info-label">入校时间</text>
          <text class="info-value">{{ record.passTime }}</text>
        </view>
        
        <view class="info-item">
          <text class="info-label">出校时间</text>
          <text class="info-value">{{ record.leftTime }}</text>
        </view>
        
        <view class="info-item">
          <text class="info-label">校内车辆停放费用</text>
          <text class="info-value">{{ record.money ? '¥' + record.money.toFixed(2) : '未产生费用' }}</text>
        </view>
      </view>

      <view v-if="(record.finalStatus === 3 || record.status === 2) && record.feedback" class="info-section">
        <view class="section-title">驳回信息</view>
        
        <view class="info-item">
          <text class="info-label">驳回原因</text>
          <text class="info-value">{{ record.feedback }}</text>
        </view>
      </view>
      
      <view v-if="record.finalStatus === 1 && !record.passTime" class="action-section">
        <button class="action-btn enter-btn" @tap="handleEnterCampus" :disabled="isProcessing">
          {{ isProcessing ? '处理中...' : '现在入校' }}
        </button>
      </view>
      
      <view v-if="record.finalStatus === 1 && record.passTime && !record.leftTime" class="action-section">
        <button class="action-btn leave-btn" @tap="handleLeaveCampus" :disabled="isProcessing">
          {{ isProcessing ? '处理中...' : '现在出校' }}
        </button>
      </view>
      
      <view v-if="record.finalStatus === 0" class="cancel-section">
        <button class="cancel-btn" @tap="handleCancel">取消预约</button>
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
    
    <view v-if="showLeaveModal" class="modal-mask" @tap="cancelLeaveCampus">
      <view class="modal-content" @tap.stop>
        <view class="modal-title">确认出校</view>
        <view class="modal-message">确定要现在出校吗？</view>
        <view class="modal-buttons">
          <button class="modal-btn cancel" @tap="cancelLeaveCampus">取消</button>
          <button class="modal-btn confirm" @tap="confirmLeaveCampus" :disabled="isProcessing">
            {{ isProcessing ? '处理中...' : '确认' }}
          </button>
        </view>
      </view>
    </view>
    
    <view v-if="showPaymentModal" class="modal-mask">
      <view class="modal-content payment-modal" @tap.stop>
        <view class="modal-title">停车费用</view>
        <view class="payment-info">
          <view class="payment-item">
            <text class="payment-label">停留时间</text>
            <text class="payment-value">{{ paymentInfo?.duration }}</text>
          </view>
          <view class="payment-item">
            <text class="payment-label">应付金额</text>
            <text class="payment-value amount">¥{{ paymentInfo?.money?.toFixed(2) }}</text>
          </view>
        </view>
        <view class="modal-buttons single-button">
          <button class="modal-btn confirm" @tap="handlePayment" :disabled="isProcessing">
            {{ isProcessing ? '处理中...' : '确认付款' }}
          </button>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.detail-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 120rpx;
}

.loading {
  text-align: center;
  padding: 100rpx 0;
  color: #999;
  font-size: 28rpx;
}

.detail-content {
  padding: 20rpx;
}

.status-section {
  background: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  text-align: center;
}

.status-badge {
  display: inline-block;
  padding: 15rpx 40rpx;
  border-radius: 40rpx;
  font-size: 28rpx;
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

.info-section {
  background: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 30rpx;
  padding-bottom: 20rpx;
  border-bottom: 2rpx solid #f0f0f0;
}

.info-item {
  display: flex;
  margin-bottom: 25rpx;
  
  &:last-child {
    margin-bottom: 0;
  }
}

.info-label {
  font-size: 28rpx;
  color: #666;
  width: 180rpx;
  flex-shrink: 0;
}

.info-value {
  font-size: 28rpx;
  color: #333;
  flex: 1;
}

.action-section {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  padding: 20rpx 40rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-shadow: 0 -4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.action-btn {
  width: 100%;
  height: 90rpx;
  color: #fff;
  border: none;
  border-radius: 45rpx;
  font-size: 36rpx;
  font-weight: bold;
  
  &:disabled {
    opacity: 0.6;
  }
}

.enter-btn {
  background: linear-gradient(135deg, #4caf50 0%, #45a049 100%);
}

.leave-btn {
  background: linear-gradient(135deg, #ff9800 0%, #f57c00 100%);
}

.cancel-section {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  padding: 20rpx 40rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-shadow: 0 -4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.cancel-btn {
  width: 100%;
  height: 90rpx;
  background: #f44336;
  color: #fff;
  border: none;
  border-radius: 45rpx;
  font-size: 36rpx;
  font-weight: bold;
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
  
  &.single-button {
    justify-content: center;
  }
}

.modal-btn {
  flex: 1;
  height: 80rpx;
  border: none;
  border-radius: 40rpx;
  font-size: 28rpx;
  
  &:disabled {
    opacity: 0.6;
  }
  
  &.cancel {
    background: #f0f0f0;
    color: #666;
  }
  
  &.confirm {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
  }
}

.payment-modal {
  .payment-info {
    margin-bottom: 40rpx;
  }
  
  .payment-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;
    
    &:last-child {
      margin-bottom: 0;
    }
  }
  
  .payment-label {
    font-size: 28rpx;
    color: #666;
  }
  
  .payment-value {
    font-size: 32rpx;
    color: #333;
    font-weight: bold;
    
    &.amount {
      font-size: 40rpx;
      color: #ff5722;
    }
  }
}
</style>