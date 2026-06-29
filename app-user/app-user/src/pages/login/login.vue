<script setup lang="ts">
import { ref } from 'vue'
import { useMemberStore } from '@/stores'
import { loginApi } from '@/services/login'

const memberStore = useMemberStore()

const formData = ref({
  visitorId: '',
  password: ''
})

const isLoading = ref(false)
const showPassword = ref(false)

const togglePassword = () => {
  showPassword.value = !showPassword.value
}

const validatePhone = (phone: string) => {
  const phoneRegex = /^1[3-9]\d{9}$/
  return phoneRegex.test(phone)
}

const handleLogin = async () => {
  if (!formData.value.visitorId) {
    uni.showToast({
      title: '请输入手机号',
      icon: 'none'
    })
    return
  }
  
  if (!validatePhone(formData.value.visitorId)) {
    uni.showToast({
      title: '请输入正确的手机号',
      icon: 'none'
    })
    return
  }
  
  if (!formData.value.password) {
    uni.showToast({
      title: '请输入密码',
      icon: 'none'
    })
    return
  }
  
  isLoading.value = true
  
  try {
    const res = await loginApi({
      visitorId: formData.value.visitorId,
      password: formData.value.password
    })
    
    console.log('登录响应：', res)
    console.log('响应code类型：', typeof res.code, '值：', res.code)
    console.log('响应data：', res.data)
    
    if (res.code !== '200') {
      console.log('code不等于200，显示后端返回的错误信息：', res.msg)
      uni.showToast({
        title: res.msg || '登录失败',
        icon: 'none',
        duration: 3000
      })
      return
    }
    
    console.log('code等于200，登录成功')
    const userInfo = res.data
    console.log('userInfo：', userInfo)
    
    if (userInfo.status === 1) {
      memberStore.setProfile({
        visitorId: formData.value.visitorId,
        name: userInfo.name,
        password: userInfo.password,
        status: userInfo.status,
        reason: userInfo.reason,
        createTime: userInfo.createTime,
        idType: userInfo.idType,
        idNumber: userInfo.idNumber,
        department: userInfo.department
      })
      
      console.log('登录成功，用户信息：', memberStore.profile)
      console.log('访客ID（手机号）：', memberStore.profile?.visitorId)
      console.log('姓名：', memberStore.profile?.name)
      
      uni.showToast({
        title: '登录成功',
        icon: 'success'
      })
      
      setTimeout(() => {
        uni.switchTab({
          url: '/pages/index/index'
        })
      }, 1500)
    }
  } catch (error) {
    console.error('登录失败：', error)
    uni.showToast({
      title: '网络请求失败，请稍后重试',
      icon: 'none'
    })
  } finally {
    isLoading.value = false
  }
}

const handleRegister = () => {
  uni.navigateTo({
    url: '/pages/register/register'
  })
}

const handleForgotPassword = () => {
  uni.showModal({
    title: '重置密码',
    content: '若账号信息完善则根据证件类型和证件号码重新修改登录密码，否则请拨打电话：012-123456重置密码',
    confirmText: '确认',
    cancelText: '取消',
    success: (res) => {
      if (res.confirm) {
        uni.navigateTo({
          url: '/pages/forgetPassword/forgetPassword'
        })
      }
    }
  })
}
</script>

<template>
  <view class="login-container">
    <view class="login-content">
      <view class="login-title">车辆预约入校管理系统</view>
      
      <view class="form-item">
        <input 
          class="form-input" 
          type="number" 
          v-model="formData.visitorId" 
          placeholder="请输入手机号" 
          :maxlength="11"
        />
      </view>
      
      <view class="form-item password-item">
        <input 
          class="form-input password-input" 
          type="text" 
          v-model="formData.password" 
          placeholder="请输入密码" 
          :password="!showPassword"
        />
        <text class="password-toggle" @tap="togglePassword">
          {{ showPassword ? '👁️' : '👁️‍🗨️' }}
        </text>
      </view>
      
      <button class="login-btn" @tap="handleLogin" :disabled="isLoading">
        {{ isLoading ? '登录中...' : '登录' }}
      </button>
      
      <view class="action-buttons">
        <text class="action-btn" @tap="handleRegister">注册</text>
        <text class="action-btn" @tap="handleForgotPassword">忘记密码</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40rpx;
}

.login-content {
  width: 100%;
  max-width: 600rpx;
}

.login-title {
  text-align: center;
  font-size: 48rpx;
  font-weight: bold;
  color: #fff;
  margin-bottom: 80rpx;
}

.form-item {
  margin-bottom: 30rpx;
}

.form-input {
  width: 100%;
  height: 90rpx;
  background: #fff;
  border-radius: 45rpx;
  padding: 0 40rpx;
  font-size: 32rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.password-item {
  position: relative;
}

.password-input {
  padding-right: 100rpx;
}

.password-toggle {
  position: absolute;
  right: 30rpx;
  top: 50%;
  transform: translateY(-50%);
  font-size: 40rpx;
  cursor: pointer;
}

.login-btn {
  width: 100%;
  height: 90rpx;
  background: #fff;
  color: #667eea;
  border: none;
  border-radius: 45rpx;
  font-size: 36rpx;
  font-weight: bold;
  margin-top: 40rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.action-buttons {
  display: flex;
  justify-content: space-between;
  margin-top: 40rpx;
  padding: 0 20rpx;
}

.action-btn {
  color: #fff;
  font-size: 28rpx;
  text-decoration: underline;
}
</style>