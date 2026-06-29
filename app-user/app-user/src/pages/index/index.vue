<script setup lang="ts">
const handleReservation = () => {
  uni.navigateTo({
    url: '/pages/reservation/reservation'
  })
}

const handleRecords = () => {
  uni.navigateTo({
    url: '/pages/records/records'
  })
}

const handleNotices = () => {
  uni.navigateTo({
    url: '/pages/notices/notices'
  })
}
</script>

<template>
  <view class="index-container">
    <image class="top-image" src="/static/images/shouye.png" mode="aspectFill" />
    
    <view class="buttons-container">
      <button class="function-btn" @tap="handleReservation">
        <text class="btn-icon">🚗</text>
        <text class="btn-text">入校预约</text>
      </button>
      
      <button class="function-btn" @tap="handleRecords">
        <text class="btn-icon">📋</text>
        <text class="btn-text">预约记录</text>
      </button>
      
      <button class="function-btn" @tap="handleNotices">
        <text class="btn-icon">📢</text>
        <text class="btn-text">公告通告</text>
      </button>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.index-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.top-image {
  width: 100%;
  height: 25vh;
  display: block;
}

.buttons-container {
  padding: 40rpx;
}

.function-btn {
  width: 80%;
  height: 120rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 60rpx;
  margin: 0 auto 30rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 20rpx rgba(102, 126, 234, 0.3);
  
  &:active {
    transform: scale(0.98);
  }
}

.btn-icon {
  font-size: 48rpx;
  margin-right: 20rpx;
}

.btn-text {
  font-size: 36rpx;
  color: #fff;
  font-weight: bold;
}
</style>