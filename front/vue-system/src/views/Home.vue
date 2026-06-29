<template>
  <el-container class="home-container">
    <el-header class="header">
      <div class="header-left">
        <el-icon class="logo-icon"><ElementPlus /></el-icon>
        <span class="logo-text">管理系统</span>
      </div>
      <div class="header-right">
        <el-dropdown @command="handleCommand">
          <span class="el-dropdown-link">
            <el-icon><User /></el-icon>
            <span>{{ userName || '管理员' }}</span>
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人信息</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    
    <el-container>
      <el-aside width="220px" class="aside">
        <el-menu
          :default-active="activeMenu"
          class="el-menu-vertical"
          router
          @select="handleMenuSelect"
        >
          <el-menu-item index="/home/dashboard">
            <el-icon><Odometer /></el-icon>
            <span>首页</span>
          </el-menu-item>
          
          <el-sub-menu index="1">
            <template #title>
              <el-icon><Document /></el-icon>
              <span>预约管理</span>
            </template>
            <el-menu-item index="/home/reservation">
              <el-badge :value="pendingCount" :hidden="pendingCount === 0" class="badge-item">
                预约审核
              </el-badge>
            </el-menu-item>
            <el-menu-item index="/home/time-config" v-if="userGrade === 1">时段配置</el-menu-item>
          </el-sub-menu>
          
          <el-sub-menu index="2">
            <template #title>
              <el-icon><User /></el-icon>
              <span>人员管理</span>
            </template>
            <el-menu-item index="/home/visitor" v-if="!isRestrictedUser">访客信息</el-menu-item>
            <el-menu-item index="/home/interviewee">被访人信息</el-menu-item>
            <el-menu-item index="/home/admin" v-if="userGrade === 1">管理员管理</el-menu-item>
            <el-menu-item index="/home/adminTwo" v-if="userGrade === 2">管理员管理</el-menu-item>
          </el-sub-menu>
          
          <el-sub-menu index="3" v-if="!isRestrictedUser">
            <template #title>
              <el-icon><Van /></el-icon>
              <span>车辆管理</span>
            </template>
            <el-menu-item index="/home/car">车辆信息管理</el-menu-item>
            <el-menu-item index="/home/carType" v-if="userGrade === 1">车辆类型管理</el-menu-item>
          </el-sub-menu>
          
          <el-sub-menu index="4">
            <template #title>
              <el-icon><Bell /></el-icon>
              <span>通知公告</span>
            </template>
            <el-menu-item index="/home/notice">公告管理</el-menu-item>
          </el-sub-menu>

          <el-menu-item index="/home/college" v-if="userGrade === 1">
            <el-icon><School /></el-icon>
            <span>校园部门管理</span>
          </el-menu-item>
          
          <el-sub-menu index="5" v-if="userGrade === 1">
            <template #title>
              <el-icon><DataAnalysis /></el-icon>
              <span>数据统计</span>
            </template>
            <el-menu-item index="/home/statistics">数据统计分析</el-menu-item>
          </el-sub-menu>
          
          <el-menu-item index="/home/personal">
            <el-icon><UserFilled /></el-icon>
            <span>个人中心</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <el-main class="main-content">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item v-if="currentBreadcrumb">{{ currentBreadcrumb }}</el-breadcrumb-item>
        </el-breadcrumb>
        
        <div class="content-wrapper">
          <router-view />
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, watch, DeprecationTypes } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Camera, School } from '@element-plus/icons-vue'
import axios from 'axios'
import { useAuditStore } from '../store/auditStore'

const router = useRouter()
const route = useRoute()

const activeMenu = ref('/home/dashboard')
const currentBreadcrumb = ref('首页')
const userName = ref('')
const userGrade = ref('')
const virtualGrade = ref('')
const pendingCount = ref(0)

const isRestrictedUser = computed(() => {
  return userGrade.value === 3 && virtualGrade.value === 0
})

const breadcrumbMap = {
  '/home/dashboard': '首页',
  '/home/reservation': '预约审核',
  '/home/time-config': '时段配置',
  '/home/visitor': '访客信息',
  '/home/interviewee': '被访人信息',
  '/home/admin': '管理员管理',
  '/home/car': '车辆信息',
  '/home/notice': '公告管理',
  '/home/carType': '车辆类型管理',
  '/home/college': '校园部门管理',
  '/home/statistics': '数据统计分析',
  '/home/personal': '个人中心'
}

const updateBreadcrumb = (path) => {
  activeMenu.value = path
  currentBreadcrumb.value = breadcrumbMap[path] || ''
}

const handleMenuSelect = (index) => {
  updateBreadcrumb(index)
}

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/home/personal')
      break
    case 'logout':
      sessionStorage.removeItem('user_id')
      sessionStorage.removeItem('name')
      sessionStorage.removeItem('college')
      sessionStorage.removeItem('campus')
      sessionStorage.removeItem('phone')
      sessionStorage.removeItem('status')
      sessionStorage.removeItem('virtual_grade')
      sessionStorage.removeItem('grade')
      ElMessage.success('退出登录')
      router.push('/Login')
      break
  }
}

const fetchPendingCount = () => {
  if (userGrade.value === 1) {
    pendingCount.value = 0
    return
  }

  const params = {
    pageNum: 1,
    pageSize: 1000
  }

  if (userGrade.value === 2) {
    params.college = sessionStorage.getItem('college')
  } else if (userGrade.value === 3) {
    const virtualGradeValue = parseInt(sessionStorage.getItem('virtual_grade') || '0')
    if (virtualGradeValue === 1) {
      params.major = sessionStorage.getItem('major')
    } else {
      params.major = sessionStorage.getItem('major')
      params.sId = sessionStorage.getItem('user_id')
    }
  }

  axios.get('http://localhost:8080/reservation/list', {
    params: params
  }).then(res => {
    if (res.data.code === '200') {
      const total = res.data.data?.total || 0
      const records = res.data.data?.records || []
      const canAuditCount = records.filter(row => {
        if (userGrade.value === 2) {
          return row.finalStatus === 0
        } else if (userGrade.value === 3) {
          const virtualGradeValue = parseInt(sessionStorage.getItem('virtual_grade') || '0')
          if (virtualGradeValue === 1) {
            return row.finalStatus === 0 && row.status === 0
          } else {
            return row.finalStatus === 0 && row.status === 0
          }
        }
        return false
      }).length
      pendingCount.value = canAuditCount
    }
  }).catch(error => {
    console.error('获取待审核数量失败：', error)
  })
}

watch(() => route.path, (newPath) => {
  updateBreadcrumb(newPath)
  if (newPath === '/home/reservation') {
    fetchPendingCount()
  }
})

onMounted(() => {
  updateBreadcrumb(route.path || '/home/dashboard')
  userName.value = sessionStorage.getItem('name') || ''
  const gradeValue = sessionStorage.getItem('grade')
  const virtualGradeValue = sessionStorage.getItem('virtual_grade')
  console.log('从 sessionStorage 读取的原始值:', { grade: gradeValue, virtualGrade: virtualGradeValue })
  userGrade.value = gradeValue ? parseInt(gradeValue) : 0
  virtualGrade.value = virtualGradeValue ? parseInt(virtualGradeValue) : 0
  console.log('转换后的值:', { userGrade: userGrade.value, virtualGrade: virtualGrade.value })
  fetchPendingCount()
  const { setRefreshCallback } = useAuditStore()
  setRefreshCallback(fetchPendingCount)
})
</script>

<style scoped>
.home-container {
  height: 100vh;
  width: 100%;
}

.header {
  background-color: #409eff;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-icon {
  font-size: 24px;
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
}

.header-right {
  display: flex;
  align-items: center;
}

.el-dropdown-link {
  cursor: pointer;
  color: white;
  display: flex;
  align-items: center;
  gap: 5px;
}

.aside {
  background-color: #f5f7fa;
  border-right: 1px solid #e6e6e6;
}

.el-menu-vertical {
  border-right: none;
  height: 100%;
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
}

.content-wrapper {
  background-color: white;
  padding: 20px;
  border-radius: 4px;
  min-height: calc(100vh - 140px);
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.el-breadcrumb {
  margin-bottom: 20px;
}

.badge-item {
  margin-left: 8px;
}
</style>