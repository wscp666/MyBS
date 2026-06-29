<script setup lang="ts">
import { useMemberStore } from '@/stores'
import { computed } from 'vue'

const memberStore = useMemberStore()

const userInfo = computed(() => memberStore.profile || {})

const handleVehicleInfo = () => {
  uni.navigateTo({
    url: '/pages/vehicle/vehicle'
  })
}

const handleReservationRecords = () => {
  uni.navigateTo({
    url: '/pages/records/records'
  })
}

const handlePersonalInfo = () => {
  uni.navigateTo({
    url: '/pages/profile/profile'
  })
}

const handleLogout = () => {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        memberStore.clearProfile()
        uni.showToast({
          title: '已退出登录',
          icon: 'success'
        })
        setTimeout(() => {
          uni.reLaunch({
            url: '/pages/login/login'
          })
        }, 1500)
      }
    }
  })
}
</script>

<template>
  <view class="my-container">
    <view class="user-info-section">
      <view class="user-avatar">
        <text class="avatar-text">{{ userInfo.name ? userInfo.name.charAt(0) : '用' }}</text>
      </view>
      <view class="user-details">
        <view class="user-name">{{ userInfo.name || '未登录' }}</view>
        <view class="user-phone">{{ userInfo.visitorId || '' }}</view>
      </view>
    </view>
    
    <view class="menu-section">
      <view class="menu-item" @tap="handleVehicleInfo">
        <view class="menu-left">
          <text class="menu-icon">🚗</text>
          <text class="menu-text">车辆信息</text>
        </view>
        <image class="menu-arrow" src="/static/images/右箭头.png" mode="aspectFit" />
      </view>
      
      <view class="menu-item" @tap="handleReservationRecords">
        <view class="menu-left">
          <text class="menu-icon">📋</text>
          <text class="menu-text">预约记录</text>
        </view>
         <image class="menu-arrow" src="/static/images/右箭头.png" mode="aspectFit" />
      </view>
      
      <view class="menu-item" @tap="handlePersonalInfo">
        <view class="menu-left">
          <text class="menu-icon">👤</text>
          <text class="menu-text">个人信息</text>
        </view>
         <image class="menu-arrow" src="/static/images/右箭头.png" mode="aspectFit" />
      </view>
    </view>
    
    <view class="logout-section">
      <button class="logout-btn" @tap="handleLogout">退出登录</button>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.my-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
}

.user-info-section {
  height: 25vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  padding: 0 40rpx;
}

.user-avatar {
  width: 120rpx;
  height: 120rpx;
  background: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 30rpx;
}

.avatar-text {
  font-size: 48rpx;
  font-weight: bold;
  color: #667eea;
}

.user-details {
  flex: 1;
}

.user-name {
  font-size: 40rpx;
  font-weight: bold;
  color: #fff;
  margin-bottom: 10rpx;
}

.user-phone {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.8);
}

.menu-section {
  flex: 1;
  padding: 40rpx;
}

.menu-item {
  background: #fff;
  border-radius: 20rpx;
  padding: 30rpx 40rpx;
  margin-bottom: 20rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
  
  &:active {
    background: #f8f8f8;
  }
}

.menu-left {
  display: flex;
  align-items: center;
}

.menu-icon {
  font-size: 40rpx;
  margin-right: 20rpx;
}

.menu-text {
  font-size: 32rpx;
  color: #333;
}

.menu-arrow {
  width: 24rpx;
  height: 24rpx;
  color: #999;
}

.logout-section {
  height: 20vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40rpx;
}

.logout-btn {
  width: 80%;
  height: 90rpx;
  background: #fff;
  color: #ff4d4f;
  border: 2rpx solid #ff4d4f;
  border-radius: 45rpx;
  font-size: 36rpx;
  font-weight: bold;
  
  &:active {
    background: #fff1f0;
  }
}
</style>