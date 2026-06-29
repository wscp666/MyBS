<template>
  <div class="statistics">
    <el-card style="margin-bottom: 20px;">
      <template #header>
        <div class="card-header">
          <span>统计筛选</span>
          <el-button type="primary" @click="handleExport" v-if="userGrade === 1">导出Excel</el-button>
        </div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="时间范围">
          <el-select v-model="searchForm.timeRange" placeholder="请选择" @change="handleTimeRangeChange">
            <el-option label="今日" value="today" />
            <el-option label="昨日" value="yesterday" />
            <el-option label="近7天" value="week" />
            <el-option label="近30天" value="month" />
            <el-option label="自定义" value="custom" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期" v-if="searchForm.timeRange === 'custom'">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="请选择开始日期"
          />
        </el-form-item>
        <el-form-item label="结束日期" v-if="searchForm.timeRange === 'custom'">
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="请选择结束日期"
          />
        </el-form-item>
        <el-form-item label="校区">
          <el-select v-model="searchForm.campus" placeholder="全部校区" clearable>
            <el-option
              v-for="item in campusList"
              :key="item.id"
              :label="item.name"
              :value="item.name"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>预约状态统计</span>
            </div>
          </template>
          <el-table :data="statusStats" style="width: 100%">
            <el-table-column prop="status" label="状态" width="120" />
            <el-table-column prop="count" label="数量" width="120" />
            <el-table-column prop="percentage" label="占比" width="120" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>校区预约统计</span>
            </div>
          </template>
          <el-table :data="campusStats" style="width: 100%">
            <el-table-column prop="campus" label="校区" width="120" />
            <el-table-column prop="count" label="预约数量" width="120" />
            <el-table-column prop="percentage" label="占比" width="120" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>审核数据统计</span>
            </div>
          </template>
          <el-table :data="auditStats" style="width: 100%">
            <el-table-column prop="type" label="审核类型" width="150" />
            <el-table-column prop="passed" label="通过数" width="100" />
            <el-table-column prop="rejected" label="驳回数" width="100" />
            <el-table-column prop="total" label="总数" width="100" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>车辆信息统计</span>
            </div>
          </template>
          <el-table :data="carStats" style="width: 100%">
            <el-table-column prop="type" label="车辆状态" width="150" />
            <el-table-column prop="count" label="数量" width="120" />
            <el-table-column prop="percentage" label="占比" width="120" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>访客信息统计</span>
            </div>
          </template>
          <el-table :data="visitorStats" style="width: 100%">
            <el-table-column prop="type" label="访客状态" width="150" />
            <el-table-column prop="count" label="数量" width="120" />
            <el-table-column prop="percentage" label="占比" width="120" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>学院访问排行</span>
            </div>
          </template>
          <el-table :data="collegeRank" style="width: 100%">
            <el-table-column type="index" label="排名" width="80" />
            <el-table-column prop="college" label="学院" />
            <el-table-column prop="visitCount" label="访问次数" width="120" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const userGrade = ref(0)
const campusList = ref([])

const searchForm = reactive({
  timeRange: 'week',
  startDate: '',
  endDate: '',
  campus: ''
})

const statusStats = ref([])
const campusStats = ref([])
const auditStats = ref([])
const carStats = ref([])
const visitorStats = ref([])
const collegeRank = ref([])

const handleTimeRangeChange = () => {
  if (searchForm.timeRange !== 'custom') {
    searchForm.startDate = ''
    searchForm.endDate = ''
  }
}

const getDateRange = () => {
  const today = new Date()
  let startDate = ''
  let endDate = today.toISOString().slice(0, 10)
  
  switch (searchForm.timeRange) {
    case 'today':
      startDate = endDate
      break
    case 'yesterday':
      const yesterday = new Date(today)
      yesterday.setDate(yesterday.getDate() - 1)
      startDate = yesterday.toISOString().slice(0, 10)
      endDate = startDate
      break
    case 'week':
      const weekAgo = new Date(today)
      weekAgo.setDate(weekAgo.getDate() - 7)
      startDate = weekAgo.toISOString().slice(0, 10)
      break
    case 'month':
      const monthAgo = new Date(today)
      monthAgo.setDate(monthAgo.getDate() - 30)
      startDate = monthAgo.toISOString().slice(0, 10)
      break
    case 'custom':
      startDate = searchForm.startDate
      endDate = searchForm.endDate
      break
  }
  
  return { startDate, endDate }
}

const fetchCampusList = () => {
  axios.get('http://localhost:8080/admin/getColleges').then(res => {
    if (res.data.code === '200') {
      const list = res.data.data || []
      campusList.value = list.filter(item => item.grade === 0)
      console.log('校区列表：', campusList.value)
    } else {
      ElMessage.error(res.data.msg || '获取校区列表失败')
    }
  }).catch(error => {
    console.error('获取校区列表失败：', error)
    ElMessage.error('获取校区列表失败')
  })
}

const fetchStatistics = () => {
  const { startDate, endDate } = getDateRange()
  const params = {
    startDate,
    endDate,
    campus: searchForm.campus
  }
  
  axios.get('http://localhost:8080/statistics/overview', { params }).then(res => {
    if (res.data.code === '200') {
      const data = res.data.data
      statusStats.value = data.statusStats || []
      campusStats.value = data.campusStats || []
      auditStats.value = data.auditStats || []
      carStats.value = data.carStats || []
      visitorStats.value = data.visitorStats || []
      collegeRank.value = data.collegeRank || []
    } else {
      ElMessage.error(res.data.msg || '获取统计数据失败')
    }
  }).catch(error => {
    console.error('获取统计数据失败：', error)
    ElMessage.error('获取统计数据失败')
  })
}

const handleSearch = () => {
  if (searchForm.timeRange === 'custom' && (!searchForm.startDate || !searchForm.endDate)) {
    ElMessage.warning('请选择开始日期和结束日期')
    return
  }
  fetchStatistics()
}

const handleReset = () => {
  searchForm.timeRange = 'week'
  searchForm.startDate = ''
  searchForm.endDate = ''
  searchForm.campus = ''
  fetchStatistics()
  ElMessage.info('已重置')
}

const handleExport = () => {
  const { startDate, endDate } = getDateRange()
  const params = {
    startDate,
    endDate,
    campus: searchForm.campus
  }
  
  axios.get('http://localhost:8080/statistics/export', {
    params,
    responseType: 'blob'
  }).then(res => {
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `统计数据_${startDate}_${endDate}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  }).catch(error => {
    console.error('导出失败：', error)
    ElMessage.error('导出失败')
  })
}

onMounted(() => {
  userGrade.value = parseInt(sessionStorage.getItem('grade') || '0')
  fetchCampusList()
  fetchStatistics()
})
</script>

<style scoped>
.statistics {
  padding: 20px;
}

.stat-card {
  text-align: center;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.search-form :deep(.el-select) {
  width: 180px;
}

.search-form :deep(.el-select .el-input__wrapper) {
  min-width: 180px;
}

.search-form :deep(.el-select .el-input__inner) {
  color: #606266;
}

.search-form :deep(.el-date-editor) {
  width: 180px;
}

.search-form :deep(.el-date-editor .el-input__wrapper) {
  min-width: 180px;
}

.search-form :deep(.el-date-editor .el-input__inner) {
  color: #606266;
}

.search-form :deep(.el-input__wrapper) {
  background-color: #fff;
}

.search-form :deep(.el-input__inner) {
  color: #606266;
}
</style>