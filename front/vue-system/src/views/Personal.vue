<template>
  <div class="personal">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
        </div>
      </template>
      
      <el-descriptions :column="1" border>
        <el-descriptions-item label="账号">{{ adminInfo.userId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ adminInfo.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="学院">{{ adminInfo.college || '-' }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ adminInfo.major || '-' }}</el-descriptions-item>
        <el-descriptions-item label="校区">{{ adminInfo.campus || '-' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">
          <el-input 
            v-if="isEditingPhone" 
            v-model="adminInfo.phone" 
            placeholder="请输入手机号"
            style="width: 200px;"
          />
          <span v-else>{{ adminInfo.phone || '-' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="密码">
          <el-input 
            v-if="isEditingPassword" 
            v-model="adminInfo.password" 
            :type="showPassword ? 'text' : 'password'"
            placeholder="请输入新密码"
            style="width: 200px;"
          >
            <template #suffix>
              <el-icon 
                class="cursor-pointer" 
                @click="showPassword = !showPassword"
              >
                <View v-if="showPassword" />
                <Hide v-else />
              </el-icon>
            </template>
          </el-input>
          <span v-else>{{ '****' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="等级">{{ getGradeText(adminInfo.grade) }}</el-descriptions-item>
        <el-descriptions-item label="授予权限">{{ getVirtualGradeText(adminInfo.virtualGrade) }}</el-descriptions-item>
      </el-descriptions>
      
      <div class="action-buttons">
        <el-button 
          v-if="!isEditingPhone && !isEditingPassword" 
          type="primary" 
          @click="handleEditPhone"
        >
          修改手机号
        </el-button>
        <el-button 
          v-if="!isEditingPhone && !isEditingPassword" 
          type="primary" 
          @click="handleEditPassword"
        >
          修改密码
        </el-button>
        <el-button 
          v-if="isEditingPhone" 
          type="primary" 
          @click="handleSavePhone"
        >
          保存手机号
        </el-button>
        <el-button 
          v-if="isEditingPhone" 
          @click="isEditingPhone = false"
        >
          取消
        </el-button>
        <el-button 
          v-if="isEditingPassword" 
          type="primary" 
          @click="handleSavePassword"
        >
          保存密码
        </el-button>
        <el-button 
          v-if="isEditingPassword" 
          @click="isEditingPassword = false; showPassword = false;"
        >
          取消
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { View, Hide } from '@element-plus/icons-vue'
import axios from 'axios'

const adminInfo = reactive({
  userId: '',
  name: '',
  password: '',
  college: '',
  major: '',
  campus: '',
  phone: '',
  status: 1,
  virtualGrade: 1,
  grade: 1
})

const isEditingPhone = ref(false)
const isEditingPassword = ref(false)
const showPassword = ref(false)

const getGradeText = (grade) => {
  const gradeMap = {
    1: '一级管理员',
    2: '二级管理员',
    3: '三级管理员'
  }
  return gradeMap[grade] || '-'
}

const getVirtualGradeText = (virtualGrade) => {
  const virtualGradeMap = {
    0: '无权限',
    1: '二级权限'
  }
  return virtualGradeMap[virtualGrade] || '-'
}

const fetchAdminInfo = () => {
  const userId = sessionStorage.getItem('user_id')
  console.log(userId)
  if (!userId) {
    ElMessage.error('用户未登录')
    return
  }
  
  axios.get('http://localhost:8080/admin/selectOneById', {
    params: {
      userId: userId
    }
  }).then(res => {
    if (res.data.code === '200') {
      const data = res.data.data
      adminInfo.userId = data.userId
      adminInfo.name = data.name
      adminInfo.password = data.password
      adminInfo.college = data.college
      adminInfo.major = data.major
      adminInfo.campus = data.campus
      adminInfo.phone = data.phone
      adminInfo.status = data.status
      adminInfo.virtualGrade = data.virtualGrade
      adminInfo.grade = data.grade
    } else {
      ElMessage.error(res.data.msg || '获取管理员信息失败')
    }
  }).catch(error => {
    console.error('获取管理员信息失败：', error)
    ElMessage.error('获取管理员信息失败')
  })
}

const handleEditPhone = () => {
  isEditingPhone.value = true
}

const handleSavePhone = () => {
  if (!adminInfo.phone) {
    ElMessage.warning('请输入手机号')
    return
  }
  
  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(adminInfo.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  
  const updateData = {
    userId: adminInfo.userId,
    name: adminInfo.name,
    college: adminInfo.college,
    major: adminInfo.major,
    password: adminInfo.password,
    campus: adminInfo.campus,
    phone: adminInfo.phone,
    grade: adminInfo.grade
  }
  
  axios.post('http://localhost:8080/admin/updateAdminPerson', updateData).then(res => {
    if (res.data.code === '200') {
      ElMessage.success('修改成功')
      isEditingPhone.value = false
      fetchAdminInfo()
    } else {
      ElMessage.error(res.data.msg || '修改失败')
    }
  }).catch(error => {
    console.error('修改失败：', error)
    ElMessage.error('修改失败')
  })
}

const handleEditPassword = () => {
  isEditingPassword.value = true
  adminInfo.password = ''
}

const handleSavePassword = () => {
  if (!adminInfo.password) {
    ElMessage.warning('请输入新密码')
    return
  }
  
  if (adminInfo.password.length < 8 || adminInfo.password.length > 18) {
    ElMessage.warning('密码长度在 8 到 18 个字符')
    return
  }
  
  const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,18}$/
  if (!passwordRegex.test(adminInfo.password)) {
    ElMessage.warning('密码必须由字母和数字组成')
    return
  }
  
  const updateData = {
    userId: adminInfo.userId,
    name: adminInfo.name,
    college: adminInfo.college,
    major: adminInfo.major,
    password: adminInfo.password,
    campus: adminInfo.campus,
    phone: adminInfo.phone,
    grade: adminInfo.grade
  }
  
  axios.post('http://localhost:8080/admin/updateAdminPerson', updateData).then(res => {
    if (res.data.code === '200') {
      ElMessage.success('修改成功')
      isEditingPassword.value = false
      showPassword.value = false
      fetchAdminInfo()
    } else {
      ElMessage.error(res.data.msg || '修改失败')
    }
  }).catch(error => {
    console.error('修改失败：', error)
    ElMessage.error('修改失败')
  })
}

onMounted(() => {
  fetchAdminInfo()
})
</script>

<style scoped>
.personal {
  padding: 20px;
}

.user-card {
  text-align: center;
}

.user-info {
  padding: 20px 0;
}

.user-info h3 {
  margin: 15px 0 5px;
  font-size: 20px;
}

.role {
  color: #909399;
  font-size: 14px;
}

.user-stats {
  padding: 10px 0;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item:last-child {
  border-bottom: none;
}

.stat-item .label {
  color: #909399;
}

.stat-item .value {
  font-weight: bold;
  color: #303133;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.cursor-pointer {
  cursor: pointer;
}

.action-buttons {
  margin-top: 20px;
  display: flex;
  gap: 10px;
  justify-content: center;
}

:deep(.el-descriptions__label) {
  width: 100px !important;
}

:deep(.el-descriptions__cell) {
  padding: 20px 12px !important;
}
</style>