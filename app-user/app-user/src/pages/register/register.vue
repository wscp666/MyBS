<script setup lang="ts">
import { ref } from 'vue'
import { registerApi } from '@/services/login'

const formData = ref({
  visitorId: '',
  password: '',
  confirmPassword: ''
})

const isLoading = ref(false)
const showPassword = ref(false)
const showConfirmPassword = ref(false)

const togglePassword = () => {
  showPassword.value = !showPassword.value
}

const toggleConfirmPassword = () => {
  showConfirmPassword.value = !showConfirmPassword.value
}

const validatePhone = (phone: string) => {
  const phoneRegex = /^1[3-9]\d{9}$/
  return phoneRegex.test(phone)
}

const validatePassword = (password: string) => {
  const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,18}$/
  return passwordRegex.test(password)
}

const handleRegister = async () => {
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
  
  if (!validatePassword(formData.value.password)) {
    uni.showToast({
      title: '密码长度8-18位，需包含字母和数字',
      icon: 'none'
    })
    return
  }
  
  if (!formData.value.confirmPassword) {
    uni.showToast({
      title: '请确认密码',
      icon: 'none'
    })
    return
  }
  
  if (formData.value.password !== formData.value.confirmPassword) {
    uni.showToast({
      title: '两次密码输入不一致',
      icon: 'none'
    })
    return
  }
  
  isLoading.value = true
  
  try {
    const res = await registerApi({
      visitorId: formData.value.visitorId,
      password: formData.value.password
    })
    
    console.log('注册响应：', res)
    
    if (res.code === '200') {
      uni.showToast({
        title: '注册成功',
        icon: 'success'
      })
      
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    } else {
      uni.showToast({
        title: res.msg || '注册失败',
        icon: 'none',
        duration: 3000
      })
    }
  } catch (error) {
    console.error('注册失败：', error)
    uni.showToast({
      title: '网络请求失败，请稍后重试',
      icon: 'none'
    })
  } finally {
    isLoading.value = false
  }
}

const handleBackToLogin = () => {
  uni.navigateBack()
}
</script>

<template>
  <view class="register-container">
    <view class="register-content">
      <view class="register-title">用户注册</view>
      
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
          placeholder="请输入密码（8-18位，字母+数字）" 
          :password="!showPassword"
          :maxlength="18"
        />
        <text class="password-toggle" @tap="togglePassword">
          {{ showPassword ? '👁️' : '👁️‍🗨️' }}
        </text>
      </view>
      
      <view class="form-item password-item">
        <input 
          class="form-input password-input" 
          type="text" 
          v-model="formData.confirmPassword" 
          placeholder="请确认密码" 
          :password="!showConfirmPassword"
          :maxlength="18"
        />
        <text class="password-toggle" @tap="toggleConfirmPassword">
          {{ showConfirmPassword ? '👁️' : '👁️‍🗨️' }}
        </text>
      </view>
      
      <button 
        class="register-btn" 
        @tap="handleRegister" 
        :disabled="isLoading"
      >
        {{ isLoading ? '注册中...' : '注册' }}
      </button>
      
      <view class="back-to-login" @tap="handleBackToLogin">
        <text class="back-text">返回登录</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.register-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40rpx;
}

.register-content {
  width: 100%;
  max-width: 600rpx;
}

.register-title {
  font-size: 48rpx;
  font-weight: bold;
  color: #fff;
  text-align: center;
  margin-bottom: 80rpx;
}

.form-item {
  margin-bottom: 30rpx;
}

.form-input {
  width: 100%;
  height: 100rpx;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 50rpx;
  padding: 0 40rpx;
  font-size: 32rpx;
  color: #333;
  box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.1);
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

.register-btn {
  width: 100%;
  height: 100rpx;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  border: none;
  border-radius: 50rpx;
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
  margin-top: 40rpx;
  box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.2);
  
  &[disabled] {
    opacity: 0.6;
  }
}

.back-to-login {
  text-align: center;
  margin-top: 40rpx;
}

.back-text {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.9);
  text-decoration: underline;
}
</style>