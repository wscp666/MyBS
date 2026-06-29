<script setup lang="ts">
import { ref } from 'vue'
import { findPasswordApi } from '@/services/login'

const formData = ref({
  visitorId: '',
  idType: '身份证',
  idNumber: '',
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

const idTypeOptions = ['身份证', '护照']

const validatePhone = (phone: string) => {
  const phoneRegex = /^1[3-9]\d{9}$/
  return phoneRegex.test(phone)
}

const validateIdNumber = (idNumber: string, idType: string) => {
  if (!idNumber) return false
  
  if (idType === '身份证') {
    const idCardRegex = /^[1-9]\d{5}(18|19|20)\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$/
    return idCardRegex.test(idNumber)
  } else if (idType === '护照') {
    const passportRegex = /^[A-Za-z0-9]{8,20}$/
    return passportRegex.test(idNumber)
  }
  
  return false
}

const validatePassword = (password: string) => {
  const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,18}$/
  return passwordRegex.test(password)
}

const handleResetPassword = async () => {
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
  
  if (!formData.value.idType) {
    uni.showToast({
      title: '请选择证件类型',
      icon: 'none'
    })
    return
  }
  
  if (!formData.value.idNumber) {
    uni.showToast({
      title: '请输入证件号码',
      icon: 'none'
    })
    return
  }
  
  if (!validateIdNumber(formData.value.idNumber, formData.value.idType)) {
    uni.showToast({
      title: '证件号码格式不正确',
      icon: 'none'
    })
    return
  }
  
  if (!formData.value.password) {
    uni.showToast({
      title: '请输入新密码',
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
      title: '请确认新密码',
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
    const res = await findPasswordApi({
      visitorId: formData.value.visitorId,
      idType: formData.value.idType,
      idNumber: formData.value.idNumber,
      password: formData.value.password
    })
    
    console.log('重置密码响应：', res)
    
    if (res.code === '200') {
      uni.showToast({
        title: '密码重置成功',
        icon: 'success'
      })
      
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    } else {
      uni.showToast({
        title: res.msg || '密码重置失败',
        icon: 'none',
        duration: 3000
      })
    }
  } catch (error) {
    console.error('重置密码失败：', error)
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

const handleIdTypeChange = (e: any) => {
  const index = e.detail.value
  if (index !== undefined && idTypeOptions[index]) {
    formData.value.idType = idTypeOptions[index]
  }
}
</script>

<template>
  <view class="forget-password-container">
    <view class="forget-password-content">
      <view class="forget-password-title">重置密码</view>
      
      <view class="form-item">
        <input 
          class="form-input" 
          type="number" 
          v-model="formData.visitorId" 
          placeholder="请输入手机号" 
          :maxlength="11"
        />
      </view>
      
      <view class="form-item">
        <picker 
          mode="selector" 
          :range="idTypeOptions"
          @change="handleIdTypeChange"
        >
          <view class="picker-input">
            {{ formData.idType || '请选择证件类型' }}
          </view>
        </picker>
      </view>
      
      <view class="form-item">
        <input 
          class="form-input" 
          type="text" 
          v-model="formData.idNumber" 
          placeholder="请输入证件号码" 
          :maxlength="18"
        />
      </view>
      
      <view class="form-item password-item">
        <input 
          class="form-input password-input" 
          type="text" 
          v-model="formData.password" 
          placeholder="请输入新密码（8-18位，字母+数字）" 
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
          placeholder="请确认新密码" 
          :password="!showConfirmPassword"
          :maxlength="18"
        />
        <text class="password-toggle" @tap="toggleConfirmPassword">
          {{ showConfirmPassword ? '👁️' : '👁️‍🗨️' }}
        </text>
      </view>
      
      <button 
        class="reset-btn" 
        @tap="handleResetPassword" 
        :disabled="isLoading"
      >
        {{ isLoading ? '重置中...' : '重置密码' }}
      </button>
      
      <view class="back-to-login" @tap="handleBackToLogin">
        <text class="back-text">返回登录</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.forget-password-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40rpx;
}

.forget-password-content {
  width: 100%;
  max-width: 600rpx;
}

.forget-password-title {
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

.picker-input {
  width: 100%;
  height: 100rpx;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 50rpx;
  padding: 0 40rpx;
  font-size: 32rpx;
  color: #333;
  box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  
  &:empty::before {
    content: '请选择证件类型';
    color: #999;
  }
}

.reset-btn {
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