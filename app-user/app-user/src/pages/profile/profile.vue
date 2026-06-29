<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useMemberStore } from '@/stores'
import { searchMyInfApi, updateMyInfApi, type VisitorInfo } from '@/services/reservation'

const memberStore = useMemberStore()

const personalInfo = ref({
  visitorId: '',
  name: '',
  idType: '',
  idNumber: '',
  department: '',
  password: ''
})

const isLoading = ref(false)
const showEditModal = ref(false)
const currentEditField = ref('')
const editValue = ref('')
const showPassword = ref(false)

const togglePassword = () => {
  showPassword.value = !showPassword.value
}

const idTypeOptions = ['身份证', '护照']

onMounted(() => {
  const visitorId = memberStore.profile?.visitorId
  if (visitorId) {
    personalInfo.value.visitorId = visitorId
    loadPersonalInfo()
  }
})

const loadPersonalInfo = async () => {
  const visitorId = memberStore.profile?.visitorId
  if (!visitorId) {
    return
  }
  
  console.log('开始加载个人信息')
  try {
    const res = await searchMyInfApi(visitorId)
    console.log('个人信息API响应：', res)
    if (res.code === '200' && res.data) {
      personalInfo.value = {
        visitorId: res.data.visitorId || visitorId,
        name: res.data.name || '',
        idType: res.data.idType || '',
        idNumber: res.data.idNumber || '',
        department: res.data.department || '',
        password: res.data.password || ''
      }
      console.log('个人信息加载成功')
    } else {
      console.log('个人信息加载失败，响应码：', res?.code)
      uni.showToast({
        title: res?.msg || '加载个人信息失败',
        icon: 'none'
      })
    }
  } catch (error) {
    console.error('加载个人信息失败：', error)
    uni.showToast({
      title: '加载个人信息失败，请稍后重试',
      icon: 'none'
    })
  }
}

const handleEditClick = (field: string) => {
  currentEditField.value = field
  if (field === 'idType') {
    editValue.value = personalInfo.value.idType || '身份证'
  } else if (field === 'password') {
    editValue.value = ''
  } else {
    editValue.value = personalInfo.value[field as keyof typeof personalInfo.value] || ''
  }
  showEditModal.value = true
}

const handleSave = async () => {
  if (!editValue.value.trim()) {
    uni.showToast({
      title: '请输入内容',
      icon: 'none'
    })
    return
  }
  
  if (currentEditField.value === 'idNumber') {
    if (!validateIdNumber(editValue.value)) {
      uni.showToast({
        title: '证件号码格式不正确',
        icon: 'none'
      })
      return
    }
  }
  
  if (currentEditField.value === 'password') {
    if (!validatePassword(editValue.value)) {
      uni.showToast({
        title: '密码长度8-18位，需包含字母和数字',
        icon: 'none'
      })
      return
    }
  }
  
  isLoading.value = true
  
  try {
    const data: any = {
      visitorId: personalInfo.value.visitorId
    }
    
    if (currentEditField.value === 'name') {
      data.name = editValue.value
    } else if (currentEditField.value === 'idType') {
      data.idType = editValue.value
    } else if (currentEditField.value === 'idNumber') {
      data.idNumber = editValue.value
    } else if (currentEditField.value === 'department') {
      data.department = editValue.value
    } else if (currentEditField.value === 'password') {
      data.password = editValue.value
    }
    
    const res = await updateMyInfApi(data)
    if (res.code === '200') {
      uni.showToast({
        title: '保存成功',
        icon: 'success'
      })
      
      if (currentEditField.value === 'name') {
        personalInfo.value.name = editValue.value
      } else if (currentEditField.value === 'idType') {
        personalInfo.value.idType = editValue.value
      } else if (currentEditField.value === 'idNumber') {
        personalInfo.value.idNumber = editValue.value
      } else if (currentEditField.value === 'department') {
        personalInfo.value.department = editValue.value
      } else if (currentEditField.value === 'password') {
        personalInfo.value.password = editValue.value
      }
      
      showEditModal.value = false
    } else {
      uni.showToast({
        title: res.msg || '保存失败',
        icon: 'none'
      })
    }
  } catch (error) {
    console.error('保存失败：', error)
    uni.showToast({
      title: '网络请求失败，请稍后重试',
      icon: 'none'
    })
  } finally {
    isLoading.value = false
  }
}

const handleCancel = () => {
  showEditModal.value = false
}

const validateIdNumber = (idNumber: string) => {
  if (!idNumber) return false
  
  const idType = personalInfo.value.idType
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

const maskPassword = (password: string) => {
  if (!password) return '未设置'
  return '••••••••'
}

const maskIdNumber = (idNumber: string, idType: string) => {
  if (!idNumber) return '未设置'
  
  if (idType === '身份证') {
    if (idNumber.length >= 7) {
      return idNumber.substring(0, 3) + '......' + idNumber.substring(idNumber.length - 4)
    }
    return idNumber
  } else if (idType === '护照') {
    if (idNumber.length >= 5) {
      return idNumber.substring(0, 2) + '......' + idNumber.substring(idNumber.length - 2)
    }
    return idNumber
  }
  
  return idNumber
}
</script>

<template>
  <view class="profile-container">
    <view class="header">
      <text class="header-title">个人信息</text>
    </view>
    
    <view class="info-section">
      <view class="account-title">
        <text class="title-text">当前账号</text>
        <text class="account-value">{{ personalInfo.visitorId }}</text>
      </view>
      
      <view class="info-item" @tap="handleEditClick('name')">
        <text class="info-label">姓名</text>
        <text class="info-value">{{ personalInfo.name || '未设置' }}</text>
        <text class="edit-icon">✎</text>
      </view>
      
      <view class="info-item" @tap="handleEditClick('idType')">
        <text class="info-label">证件类型</text>
        <text class="info-value">{{ personalInfo.idType || '未设置' }}</text>
        <text class="edit-icon">✎</text>
      </view>
      
      <view class="info-item" @tap="handleEditClick('idNumber')">
        <text class="info-label">证件号码</text>
        <text class="info-value">{{ maskIdNumber(personalInfo.idNumber, personalInfo.idType) }}</text>
        <text class="edit-icon">✎</text>
      </view>
      
      <view class="info-item" @tap="handleEditClick('department')">
        <text class="info-label">所在单位</text>
        <text class="info-value">{{ personalInfo.department || '未设置' }}</text>
        <text class="edit-icon">✎</text>
      </view>
      
      <view class="info-item" @tap="handleEditClick('password')">
        <text class="info-label">密码</text>
        <text class="info-value">{{ maskPassword(personalInfo.password) }}</text>
        <text class="edit-icon">✎</text>
      </view>
    </view>
    
    <view v-if="showEditModal" class="modal-mask" @tap="handleCancel">
      <view class="modal-content" @tap.stop>
        <view class="modal-title">
          {{ currentEditField === 'name' ? '修改姓名' : 
             currentEditField === 'idType' ? '修改证件类型' : 
             currentEditField === 'idNumber' ? '修改证件号码' : 
             currentEditField === 'department' ? '修改所在单位' : '修改密码' }}
        </view>
        
        <view v-if="currentEditField === 'idType'" class="modal-body">
          <picker 
            mode="selector" 
            :range="idTypeOptions"
            @change="(e: any) => {
              const index = e.detail.value
              if (index !== undefined && idTypeOptions[index]) {
                editValue = idTypeOptions[index]
              }
            }"
          >
            <view class="picker-input">{{ editValue || '请选择' }}</view>
          </picker>
        </view>
        
        <view v-else class="modal-body">
          <view v-if="currentEditField === 'password'" class="password-item">
            <input 
              class="modal-input password-input" 
              v-model="editValue" 
              placeholder="请输入新密码" 
              :password="!showPassword"
              :maxlength="18"
            />
            <text class="password-toggle" @tap="togglePassword">
              {{ showPassword ? '👁️' : '👁️‍🗨️' }}
            </text>
          </view>
          <input 
            v-else
            class="modal-input" 
            v-model="editValue" 
            :placeholder="currentEditField === 'name' ? '请输入姓名' : 
                         currentEditField === 'idNumber' ? '请输入证件号码' : 
                         currentEditField === 'department' ? '请输入所在单位' : '请输入内容'" 
            :maxlength="currentEditField === 'idNumber' ? 18 : 50"
          />
        </view>
        
        <view class="modal-buttons">
          <button class="modal-btn cancel" @tap="handleCancel">取消</button>
          <button class="modal-btn save" @tap="handleSave" :disabled="isLoading">
            {{ isLoading ? '保存中...' : '保存' }}
          </button>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.profile-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40rpx;
  text-align: center;
}

.header-title {
  font-size: 40rpx;
  font-weight: bold;
  color: #fff;
}

.info-section {
  padding: 40rpx;
}

.account-title {
  background: #fff;
  padding: 30rpx 40rpx;
  border-radius: 20rpx;
  margin-bottom: 30rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.title-text {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.account-value {
  font-size: 32rpx;
  color: #333;
}

.info-item {
  background: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
  
  &:active {
    background: #f8f8f8;
  }
}

.info-label {
  font-size: 32rpx;
  color: #666;
  width: 200rpx;
}

.info-value {
  font-size: 32rpx;
  color: #333;
  flex: 1;
}

.edit-icon {
  font-size: 32rpx;
  color: #999;
  margin-left: 20rpx;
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
  max-width: 600rpx;
}

.modal-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  text-align: center;
  margin-bottom: 30rpx;
}

.modal-body {
  margin-bottom: 30rpx;
}

.picker-input {
  height: 80rpx;
  background: #f8f8f8;
  border-radius: 10rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
  color: #333;
  display: flex;
  align-items: center;
  
  &:empty::before {
    content: '请选择';
    color: #999;
  }
}

.modal-input {
  width: 100%;
  height: 80rpx;
  background: #f8f8f8;
  border-radius: 10rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
  color: #333;
}

.password-item {
  position: relative;
  width: 100%;
}

.password-input {
  padding-right: 100rpx;
}

.password-toggle {
  position: absolute;
  right: 20rpx;
  top: 50%;
  transform: translateY(-50%);
  font-size: 40rpx;
  cursor: pointer;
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
  
  &.save {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
    
    &[disabled] {
      opacity: 0.6;
    }
  }
}
</style>