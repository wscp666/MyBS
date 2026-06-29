<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useMemberStore } from '@/stores'
import {
  searchMyInfApi,
  searchMyCarInfApi,
  searchCampusApi,
  searchCollegeApi,
  searchIntervieweeApi,
  searchCarTypeApi,
  reservationApi,
  type VisitorInfo,
  type CarInfo,
  type Interviewee,
  type ReservationData,
  type CarType
} from '@/services/reservation'

const memberStore = useMemberStore()

const formData = ref<ReservationData>({
  visitorName: '',
  visitorId: '',
  idType: '',
  idNumber: '',
  department: '',
  carType: '',
  plateNumber: '',
  date: '',
  startTime: '',
  endTime: '',
  campus: '',
  college: '',
  name: '',
  sId: '',
  major: '',
  reason: ''
})

const idTypeOptions = [
  { label: '身份证', value: '身份证' },
  { label: '护照', value: '护照' }
]

const campusList = ref<string[]>([])
const collegeList = ref<string[]>([])
const intervieweeList = ref<Interviewee[]>([])
const carInfo = ref<CarInfo | null>(null)
const carTypeList = ref<CarType[]>([])

const showSearchBox = ref(false)
const searchName = ref('')
const isLoading = ref(false)
const searchBoxInputFocused = ref(false)

onMounted(async () => {
  const visitorId = memberStore.profile?.visitorId
  if (!visitorId) {
    uni.showToast({
      title: '请先登录',
      icon: 'none'
    })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
    return
  }
  
  await loadVisitorInfo(visitorId)
  await loadCarInfo(visitorId)
  await loadCarTypes()
  await loadCampusList()
  await loadCollegeList()
})

const loadVisitorInfo = async (visitorId: string) => {
  try {
    const res = await searchMyInfApi(visitorId)
    if (res.code === '200' && res.data) {
      formData.value.visitorName = res.data.name
      formData.value.visitorId = res.data.visitorId
      formData.value.idType = res.data.idType || ''
      formData.value.idNumber = res.data.idNumber || ''
      formData.value.department = res.data.department || ''
    }
  } catch (error) {
    console.error('加载访客信息失败：', error)
    uni.showToast({
      title: '加载访客信息失败',
      icon: 'none'
    })
  }
}

const loadCarInfo = async (visitorId: string) => {
  try {
    const res = await searchMyCarInfApi(visitorId)
    if (res.code === '200' && res.data) {
      carInfo.value = res.data
      formData.value.carType = res.data.carType || ''
      formData.value.plateNumber = res.data.plateNumber || ''
    }
  } catch (error) {
    console.error('加载车辆信息失败：', error)
  }
}

const loadCampusList = async () => {
  try {
    const res = await searchCampusApi()
    if (res.code === '200' && res.data) {
      campusList.value = res.data
    }
  } catch (error) {
    console.error('加载校区列表失败：', error)
    uni.showToast({
      title: '加载校区列表失败',
      icon: 'none'
    })
  }
}

const loadCollegeList = async () => {
  try {
    const res = await searchCollegeApi()
    if (res.code === '200' && res.data) {
      collegeList.value = res.data
    }
  } catch (error) {
    console.error('加载学院列表失败：', error)
    uni.showToast({
      title: '加载学院列表失败',
      icon: 'none'
    })
  }
}

const loadCarTypes = async () => {
  try {
    const res = await searchCarTypeApi()
    if (res.code === '200' && res.data) {
      carTypeList.value = res.data
    }
  } catch (error) {
    console.error('加载车辆类型失败：', error)
    uni.showToast({
      title: '加载车辆类型失败',
      icon: 'none'
    })
  }
}

const handleNameFocus = () => {
  if (!formData.value.campus) {
    uni.showToast({
      title: '请先选择到访校区',
      icon: 'none'
    })
    return
  }
  if (!formData.value.college) {
    uni.showToast({
      title: '请先选择到访单位',
      icon: 'none'
    })
    return
  }
  
  showSearchBox.value = true
  searchBoxInputFocused.value = true
  if (!searchName.value.trim()) {
    intervieweeList.value = []
  }
}

const handleSearchInterviewee = async () => {
  if (!searchName.value.trim()) {
    uni.showToast({
      title: '请输入被访人姓名',
      icon: 'none'
    })
    return
  }
  
  if (!formData.value.campus) {
    uni.showToast({
      title: '请先选择到访校区',
      icon: 'none'
    })
    return
  }
  if (!formData.value.college) {
    uni.showToast({
      title: '请先选择到访单位',
      icon: 'none'
    })
    return
  }
  
  try {
    const res = await searchIntervieweeApi(searchName.value, formData.value.campus, formData.value.college)
    if (res.code === '200' && res.data) {
      intervieweeList.value = res.data
      if (res.data.length === 0) {
        uni.showToast({
          title: '无该用户',
          icon: 'none'
        })
      }
    }
  } catch (error) {
    console.error('搜索被访人失败：', error)
    uni.showToast({
      title: '搜索失败，请稍后重试',
      icon: 'none'
    })
  }
}

const handleSelectInterviewee = (interviewee: Interviewee) => {
  formData.value.name = interviewee.name
  formData.value.sId = interviewee.sId
  formData.value.major = interviewee.major || ''
  formData.value.college = interviewee.college
  formData.value.campus = interviewee.campus
  showSearchBox.value = false
  searchBoxInputFocused.value = false
  searchName.value = ''
  intervieweeList.value = []
}

const handleCancelSearch = () => {
  showSearchBox.value = false
  searchBoxInputFocused.value = false
  searchName.value = ''
  intervieweeList.value = []
}

const validatePlateNumber = (plateNumber: string): boolean => {
  const plateRegex = /^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领][A-Z][A-Z0-9]{5,6}$/
  return plateRegex.test(plateNumber)
}

const validateIdNumber = (idNumber: string, idType: string): boolean => {
  if (idType === '身份证') {
    const idCardRegex = /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/
    return idCardRegex.test(idNumber)
  } else if (idType === '护照') {
    const passportRegex = /^[A-Za-z0-9]{6,9}$/
    return passportRegex.test(idNumber)
  }
  return true
}

const validateDate = (selectedDate: string): boolean => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const selected = new Date(selectedDate)
  selected.setHours(0, 0, 0, 0)
  return selected >= today
}

const validateForm = (): boolean => {
  if (!formData.value.visitorName) {
    uni.showToast({ title: '请填写姓名', icon: 'none' })
    return false
  }
  if (!formData.value.visitorId) {
    uni.showToast({ title: '请填写手机号', icon: 'none' })
    return false
  }
  if (!formData.value.idType) {
    uni.showToast({ title: '请选择证件类型', icon: 'none' })
    return false
  }
  if (!formData.value.idNumber) {
    uni.showToast({ title: '请填写证件号', icon: 'none' })
    return false
  }
  if (!validateIdNumber(formData.value.idNumber, formData.value.idType)) {
    uni.showToast({ title: '证件号格式不正确', icon: 'none' })
    return false
  }
  if (!formData.value.department) {
    uni.showToast({ title: '请填写所在单位', icon: 'none' })
    return false
  }
  if (!formData.value.carType) {
    uni.showToast({ title: '请填写车辆类型', icon: 'none' })
    return false
  }
  if (!formData.value.plateNumber) {
    uni.showToast({ title: '请填写车牌号', icon: 'none' })
    return false
  }
  if (!validatePlateNumber(formData.value.plateNumber)) {
    uni.showToast({ title: '车牌号格式不正确', icon: 'none' })
    return false
  }
  if (!formData.value.date) {
    uni.showToast({ title: '请选择入校日期', icon: 'none' })
    return false
  }
  if (!validateDate(formData.value.date)) {
    uni.showToast({ title: '入校日期不规范', icon: 'none' })
    return false
  }
  if (!formData.value.startTime) {
    uni.showToast({ title: '请选择开始时间', icon: 'none' })
    return false
  }
  if (!formData.value.endTime) {
    uni.showToast({ title: '请选择结束时间', icon: 'none' })
    return false
  }
  if (formData.value.startTime >= formData.value.endTime) {
    uni.showToast({ title: '开始时间必须小于结束时间', icon: 'none' })
    return false
  }
  if (!formData.value.campus) {
    uni.showToast({ title: '请选择到访校区', icon: 'none' })
    return false
  }
  if (!formData.value.college) {
    uni.showToast({ title: '请选择到访单位', icon: 'none' })
    return false
  }
  if (!formData.value.name) {
    uni.showToast({ title: '请填写被访人姓名', icon: 'none' })
    return false
  }
  if (!formData.value.sId) {
    uni.showToast({ title: '被访人学号/工号不能为空', icon: 'none' })
    return false
  }
  if (!formData.value.major) {
    uni.showToast({ title: '被访人专业/二级部门不能为空', icon: 'none' })
    return false
  }
  if (!formData.value.reason) {
    uni.showToast({ title: '请填写入校原因', icon: 'none' })
    return false
  }
  if (formData.value.reason.length > 120) {
    uni.showToast({ title: '入校原因不能超过120字', icon: 'none' })
    return false
  }
  
  return true
}

const handleSubmit = async () => {
  if (!validateForm()) {
    return
  }
  
  if (carInfo.value && carInfo.value.status === 0) {
    uni.showToast({
      title: `车辆状态异常：${carInfo.value.reason || '未说明'}`,
      icon: 'none',
      duration: 3000
    })
    return
  }
  
  isLoading.value = true
  
  try {
    console.log('提交数据：', JSON.stringify(formData.value, null, 2))
    
    const res = await reservationApi(formData.value)
    console.log('响应结果：', res)
    
    if (res.code === '200') {
      uni.showToast({
        title: '预约提交成功',
        icon: 'success'
      })
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    } else {
      uni.showToast({
        title: res.msg || '预约失败',
        icon: 'none',
        duration: 3000
      })
    }
  } catch (error: any) {
    console.error('预约提交失败：', error)
    console.error('错误详情：', JSON.stringify(error, null, 2))
    
    let errorMsg = '网络请求失败'
    if (error.errMsg) {
      errorMsg = error.errMsg
    } else if (error.message) {
      errorMsg = error.message
    }
    
    uni.showToast({
      title: errorMsg,
      icon: 'none',
      duration: 3000
    })
  } finally {
    isLoading.value = false
  }
}
</script>

<template>
  <view class="reservation-container">
    <view class="form-section">
      <view class="section-title">预约人信息</view>
      
      <view class="form-item">
        <text class="form-label">姓名</text>
        <input class="form-input" v-model="formData.visitorName" disabled placeholder="自动填充" />
      </view>
      
      <view class="form-item">
        <text class="form-label">手机号</text>
        <input class="form-input" v-model="formData.visitorId" disabled placeholder="自动填充" />
      </view>
      
      <view class="form-item">
        <text class="form-label">证件类型</text>
        <picker 
          mode="selector" 
          :range="idTypeOptions" 
          range-key="label" 
          @change="(e: any) => formData.idType = idTypeOptions[e.detail.value].value"
        >
          <view class="form-input picker-input">{{ formData.idType || '请选择' }}</view>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="form-label">证件号</text>
        <input class="form-input" v-model="formData.idNumber" placeholder="请输入证件号" />
      </view>
      
      <view class="form-item">
        <text class="form-label">所在单位</text>
        <input class="form-input" v-model="formData.department" placeholder="请输入所在单位" />
      </view>
      
      <view class="form-item">
        <text class="form-label">车辆类型</text>
        <picker 
          mode="selector" 
          :range="carTypeList" 
          range-key="name"
          @change="(e: any) => {
            const index = e.detail.value
            if (index !== undefined && carTypeList[index]) {
              formData.carType = carTypeList[index].name
            }
          }"
        >
          <view class="form-input picker-input">{{ formData.carType || '请选择' }}</view>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="form-label">车牌号</text>
        <input class="form-input" v-model="formData.plateNumber" placeholder="自动填充" />
      </view>
    </view>
    
    <view class="form-section">
      <view class="section-title">预约信息</view>
      
      <view class="form-item">
        <text class="form-label">入校日期</text>
        <picker mode="date" @change="(e: any) => formData.date = e.detail.value">
          <view class="form-input picker-input">{{ formData.date || '请选择' }}</view>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="form-label">开始时间</text>
        <picker mode="time" @change="(e: any) => formData.startTime = e.detail.value">
          <view class="form-input picker-input">{{ formData.startTime || '请选择' }}</view>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="form-label">结束时间</text>
        <picker mode="time" @change="(e: any) => formData.endTime = e.detail.value">
          <view class="form-input picker-input">{{ formData.endTime || '请选择' }}</view>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="form-label">到访校区</text>
        <picker 
          mode="selector" 
          :range="campusList" 
          @change="(e: any) => formData.campus = campusList[e.detail.value]"
        >
          <view class="form-input picker-input">{{ formData.campus || '请选择' }}</view>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="form-label">到访单位</text>
        <picker 
          mode="selector" 
          :range="collegeList" 
          @change="(e: any) => formData.college = collegeList[e.detail.value]"
        >
          <view class="form-input picker-input">{{ formData.college || '请选择' }}</view>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="form-label">被访人姓名</text>
        <input 
          class="form-input" 
          v-model="formData.name" 
          readonly
          @click="handleNameFocus" 
          placeholder="点击搜索被访人" 
        />
      </view>
      
      <view class="form-item">
        <text class="form-label">被访人学号/工号</text>
        <input class="form-input" v-model="formData.sId" disabled placeholder="选择后自动填充" />
      </view>
      
      <view class="form-item">
        <text class="form-label">被访人专业/二级部门</text>
        <input class="form-input" v-model="formData.major" disabled placeholder="选择后自动填充" />
      </view>
      
      <view class="form-item">
        <text class="form-label">入校原因</text>
        <textarea 
          class="form-textarea" 
          v-model="formData.reason" 
          :maxlength="120" 
          placeholder="请输入入校原因（120字以内）" 
        />
        <text class="char-count">{{ formData.reason.length }}/120</text>
      </view>
    </view>
    
    <view class="submit-section">
      <button class="submit-btn" @tap="handleSubmit" :disabled="isLoading">
        {{ isLoading ? '提交中...' : '提交' }}
      </button>
    </view>
    
    <view class="search-box" v-if="showSearchBox">
      <view class="search-header">
        <input 
          class="search-input" 
          v-model="searchName" 
          placeholder="请输入被访人姓名" 
          :focus="searchBoxInputFocused"
          @confirm="handleSearchInterviewee" 
        />
        <button class="search-btn" @tap="handleSearchInterviewee">搜索</button>
        <button class="cancel-btn" @tap="handleCancelSearch">取消</button>
      </view>
      
      <view class="search-results" v-if="intervieweeList.length > 0">
        <view 
          class="search-item" 
          v-for="item in intervieweeList" 
          :key="item.sId" 
          @tap="handleSelectInterviewee(item)"
        >
          <text class="search-item-name">{{ item.name }}</text>
          <text class="search-item-id">学号：{{ item.sId }}</text>
        </view>
      </view>
    </view>
  </view>
</template>


<style lang="scss" scoped>
.reservation-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 160rpx;
}

.form-section {
  background: #fff;
  margin: 20rpx;
  border-radius: 20rpx;
  padding: 30rpx;
}

.section-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 30rpx;
  padding-bottom: 20rpx;
  border-bottom: 2rpx solid #f0f0f0;
}

.form-item {
  margin-bottom: 30rpx;
}

.form-label {
  display: block;
  font-size: 28rpx;
  color: #666;
  margin-bottom: 15rpx;
}

.form-input {
  width: 100%;
  height: 80rpx;
  background: #f8f8f8;
  border-radius: 10rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
  color: #333;
  
  &[disabled] {
    background: #e8e8e8;
    color: #999;
  }
}

.picker-input {
  display: flex;
  align-items: center;
  color: #333;
  
  &:empty::before {
    content: '请选择';
    color: #999;
  }
}

.form-textarea {
  width: 100%;
  min-height: 150rpx;
  background: #f8f8f8;
  border-radius: 10rpx;
  padding: 20rpx;
  font-size: 28rpx;
  color: #333;
}

.char-count {
  font-size: 24rpx;
  color: #999;
  text-align: right;
  display: block;
  margin-top: 10rpx;
}

.submit-section {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  padding: 20rpx 40rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-shadow: 0 -4rpx 12rpx rgba(0, 0, 0, 0.05);
  z-index: 100;
}

.submit-btn {
  width: 100%;
  height: 90rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 45rpx;
  font-size: 36rpx;
  font-weight: bold;
  
  &[disabled] {
    opacity: 0.6;
  }
}

.search-box {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1000;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.search-header {
  width: 90%;
  background: #fff;
  border-radius: 20rpx 20rpx 0 0;
  padding: 30rpx;
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.search-input {
  flex: 1;
  height: 70rpx;
  background: #f8f8f8;
  border-radius: 35rpx;
  padding: 0 30rpx;
  font-size: 28rpx;
}

.search-btn,
.cancel-btn {
  height: 70rpx;
  padding: 0 30rpx;
  border-radius: 35rpx;
  font-size: 28rpx;
  border: none;
}

.search-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.cancel-btn {
  background: #f0f0f0;
  color: #666;
}

.search-results {
  width: 90%;
  background: #fff;
  border-radius: 0 0 20rpx 20rpx;
  max-height: 500rpx;
  overflow-y: auto;
}

.search-item {
  padding: 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  &:active {
    background: #f8f8f8;
  }
}

.search-item-name {
  font-size: 32rpx;
  color: #333;
  font-weight: bold;
}

.search-item-id {
  font-size: 28rpx;
  color: #999;
}
</style>