<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <el-icon class="logo-icon"><ElementPlus /></el-icon>
          <span class="login-title">系统登录</span>
        </div>
      </template>
      
      <el-form :model="loginForm" :rules="rules" ref="loginFormRef" label-width="0">
        <el-form-item prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入用户名"
            prefix-icon="User"
            size="large"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码"
            prefix-icon="Lock"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item>
          <el-checkbox v-model="loginForm.remember">记住密码</el-checkbox>
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            class="login-button"
            @click="handleLogin"
            :loading="loading"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
  remember: false
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = () => {
  loginFormRef.value.validate((valid) => {
    if (valid) {
      loading.value = true
      axios.get('http://localhost:8080/admin/login', {
        params: {
          user_id: loginForm.username,
          password: loginForm.password
        }
      }).then(res => {
        loading.value = false
        if (res.data.code === '200') {
          const userData = res.data.data
          console.log('后端返回的用户数据：', userData)
          console.log('user_id:', userData.user_id)
          console.log('userId:', userData.userId)
          
          if (userData.status === 0) {
            ElMessage.error('当前账号状态异常，无法登录')
            return
          }
          
          sessionStorage.setItem('user_id', userData.user_id || userData.userId)
          sessionStorage.setItem('name', userData.name)
          sessionStorage.setItem('college', userData.college || '')
          sessionStorage.setItem('major', userData.major || '')
          sessionStorage.setItem('campus', userData.campus || '')
          sessionStorage.setItem('phone', userData.phone || '')
          sessionStorage.setItem('status', userData.status || '')
          sessionStorage.setItem('virtual_grade', userData.virtualGrade || '')
          sessionStorage.setItem('grade', userData.grade || '')
          ElMessage.success('登录成功')
          router.push('/home')
        } else {
          ElMessage.error(res.data.msg || '登录失败')
        }
      }).catch(error => {
        loading.value = false
        console.error('登录失败：', error)
        ElMessage.error('登录失败，请检查网络连接')
      })
    } else {
      ElMessage.warning('请填写完整的登录信息')
      return false
    }
  })
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  width: 400px;
  border-radius: 8px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.logo-icon {
  font-size: 28px;
  color: #409eff;
}

.login-title {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.login-button {
  width: 100%;
}

:deep(.el-card__header) {
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
}

:deep(.el-card__body) {
  padding: 30px 20px;
}
</style>