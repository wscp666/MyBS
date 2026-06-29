<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useMemberStore } from '@/stores'
import { searchMyCarInfApi, searchCarTypeApi, updateMyCarInfApi, type CarType } from '@/services/reservation'

const memberStore = useMemberStore()

const carInfo = ref({
  visitorId: '',
  carType: '',
  plateNumber: ''
})

const carTypeList = ref<CarType[]>([])
const isLoading = ref(false)
const showEditModal = ref(false)
const currentEditField = ref('')
const editValue = ref('')

onMounted(() => {
  const visitorId = memberStore.profile?.visitorId
  if (visitorId) {
    carInfo.value.visitorId = visitorId
    loadCarInfo()
    loadCarTypes()
  }
})

const loadCarInfo = async () => {
  const visitorId = memberStore.profile?.visitorId
  if (!visitorId) {
    return
  }
  
  try {
    const res = await searchMyCarInfApi(visitorId)
    if (res.code === '200' && res.data) {
      carInfo.value.carType = res.data.carType || ''
      carInfo.value.plateNumber = res.data.plateNumber || ''
    }
  } catch (error) {
    console.error('加载车辆信息失败：', error)
  }
}

const loadCarTypes = async () => {
  console.log('开始加载车辆类型')
  try {
    const res = await searchCarTypeApi()
    console.log('车辆类型API响应：', res)
    if (res.code === '200' && res.data) {
      carTypeList.value = res.data
      console.log('车辆类型加载成功，数量：', res.data.length)
    } else {
      console.log('车辆类型加载失败，响应码：', res?.code)
      uni.showToast({
        title: res?.msg || '加载车辆类型失败',
        icon: 'none'
      })
    }
  } catch (error) {
    console.error('加载车辆类型失败：', error)
    uni.showToast({
      title: '加载车辆类型失败，请稍后重试',
      icon: 'none'
    })
  }
}

const handleEditClick = (field: string) => {
  currentEditField.value = field
  editValue.value = field === 'carType' ? carInfo.value.carType : carInfo.value.plateNumber
  showEditModal.value = true
}

const handleSave = async () => {
  if (!editValue.value.trim()) {
    uni.showToast({
      title: currentEditField.value === 'carType' ? '请选择车辆类型' : '请输入车牌号',
      icon: 'none'
    })
    return
  }
  
  if (currentEditField.value === 'plateNumber') {
    const plateNumberRegex = /^[京津沪渝冀豫云鄂湘赣辽鲁晋蒙吉黑苏浙皖闽赣鲁豫鄂湘粤桂琼川贵云藏陕甘青宁新蒙辽吉黑沪苏浙皖闽赣鲁豫鄂湘粤桂琼川贵云藏陕甘青宁新蒙辽吉黑沪苏浙皖闽赣鲁豫鄂湘粤桂琼川贵云藏陕甘青宁新蒙辽吉黑][A-Z][A-Z0-9]{5}$/
    if (!plateNumberRegex.test(editValue.value)) {
      uni.showToast({
        title: '车牌号格式不正确',
        icon: 'none'
      })
      return
    }
  }
  
  isLoading.value = true
  
  try {
    const data: any = {
      visitorId: carInfo.value.visitorId
    }
    
    if (currentEditField.value === 'carType') {
      data.carType = editValue.value
    } else {
      data.plateNumber = editValue.value
    }
    
    const res = await updateMyCarInfApi(data)
    if (res.code === '200') {
      uni.showToast({
        title: '保存成功',
        icon: 'success'
      })
      
      if (currentEditField.value === 'carType') {
        carInfo.value.carType = editValue.value
      } else {
        carInfo.value.plateNumber = editValue.value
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

const handleCarTypeSelect = (carType: string) => {
  editValue.value = carType
}
</script>

<template>
  <view class="vehicle-container">
    <view class="header">
      <text class="header-title">我的车辆信息</text>
    </view>
    
    <view class="info-section">
      <view class="account-title">
        <text class="title-text">当前账号</text>
        <text class="account-value">{{ carInfo.visitorId }}</text>
      </view>
      
      <view class="info-item" @tap="handleEditClick('carType')">
        <text class="info-label">车辆类型</text>
        <text class="info-value">{{ carInfo.carType || '未设置' }}</text>
        <text class="edit-icon">✎</text>
      </view>
      
      <view class="info-item" @tap="handleEditClick('plateNumber')">
        <text class="info-label">车牌号</text>
        <text class="info-value">{{ carInfo.plateNumber || '未设置' }}</text>
        <text class="edit-icon">✎</text>
      </view>
    </view>
    
    <view v-if="showEditModal" class="modal-mask" @tap="handleCancel">
      <view class="modal-content" @tap.stop>
        <view class="modal-title">
          {{ currentEditField === 'carType' ? '修改车辆类型' : '修改车牌号' }}
        </view>
        
        <view v-if="currentEditField === 'carType'" class="modal-body">
          <picker 
            mode="selector" 
            :range="carTypeList" 
            range-key="name"
            @change="(e: any) => {
              const index = e.detail.value
              if (index !== undefined && carTypeList[index]) {
                handleCarTypeSelect(carTypeList[index].name)
              }
            }"
          >
            <view class="picker-input">{{ editValue || '请选择' }}</view>
          </picker>
        </view>
        
        <view v-else class="modal-body">
          <input 
            class="modal-input" 
            v-model="editValue" 
            placeholder="请输入车牌号" 
            :maxlength="8"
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
.vehicle-container {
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