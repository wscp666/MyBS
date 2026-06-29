<template>
  <div class="interviewee">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>被访人信息管理</span>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="工号/学号">
          <el-input v-model="searchForm.sId" placeholder="请输入工号或学号" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="intervieweeList" style="width: 100%" border :key="tableKey">
        <el-table-column prop="sId" label="工号/学号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="college" label="学院" width="150" />
        <el-table-column prop="major" label="专业" width="150" />
        <el-table-column prop="campus" label="校区" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
              {{ scope.row.status === 1 ? '正常' : '异常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="异常原因" width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleEdit(scope.row)">修改</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        style="margin-top: 20px; justify-content: flex-end;"
        background
        layout="prev, pager, next, sizes, total"
        :total="total"
        :page-size="pageSize"
        :current-page="currentPage"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </el-card>
    
    <el-dialog v-model="editDialogVisible" title="修改被访人状态" width="500px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="状态">
          <el-radio-group v-model="editForm.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">异常</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="异常原因" v-if="editForm.status === 0">
          <el-input v-model="editForm.reason" type="textarea" :rows="3" placeholder="请输入异常原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEditSubmit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const userGrade = ref(0)
const virtualGrade = ref(0)

const searchForm = reactive({
  sId: '',
  phone: ''
})

const intervieweeList = ref([])
const total = ref(0)
const pageSize = ref(10)
const currentPage = ref(1)
const tableKey = ref(0)
const editDialogVisible = ref(false)
const editForm = reactive({
  sId: '',
  status: 1,
  reason: ''
})

const fetchIntervieweeList = () => {
  const params = {
    pageNum: currentPage.value,
    pageSize: pageSize.value
  }
  
  if (userGrade.value === 2 || virtualGrade.value === 1) {
    const college = sessionStorage.getItem('college')
    if (college) {
      params.college = college
    }
  } else if (userGrade.value === 3 && virtualGrade.value === 0) {
    const major = sessionStorage.getItem('major')
    if (major) {
      params.major = major
    }
  }
  
  console.log('查询参数：', params)
  
  axios.get('http://localhost:8080/interviewee/list', {
    params: params
  }).then(res => {
    if (res.data.code === '200') {
      intervieweeList.value = res.data.data.records || []
      total.value = res.data.data.total || 0
      tableKey.value++
    } else {
      ElMessage.error(res.data.msg || '获取被访人列表失败')
    }
  }).catch(error => {
    console.error('获取被访人列表失败：', error)
    ElMessage.error('获取被访人列表失败')
  })
}

const handleSearch = () => {
  if (!searchForm.sId && !searchForm.phone) {
    ElMessage.warning('请输入工号/学号或手机号')
    return
  }
  
  const params = {}
  if (searchForm.sId) {
    params.sId = searchForm.sId
  }
  if (searchForm.phone) {
    params.phone = searchForm.phone
  }
  
  if (userGrade.value === 2 || virtualGrade.value === 1) {
    const college = sessionStorage.getItem('college')
    if (college) {
      params.college = college
    }
  } else if (userGrade.value === 3 && virtualGrade.value === 0) {
    const major = sessionStorage.getItem('major')
    if (major) {
      params.major = major
    }
  }
  
  console.log('查询参数：', params)
  
  axios.get('http://localhost:8080/interviewee/selectBySIdOrPhone', {
    params: params
  }).then(res => {
    if (res.data.code === '200') {
      const data = res.data.data
      if (Array.isArray(data)) {
        intervieweeList.value = data
      } else {
        intervieweeList.value = data ? [data] : []
      }
      total.value = intervieweeList.value.length
      ElMessage.success('查询成功')
    } else {
      ElMessage.error(res.data.msg || '查询失败')
    }
  }).catch(error => {
    console.error('查询失败：', error)
    ElMessage.error('查询失败')
  })
}

const handleReset = () => {
  searchForm.sId = ''
  searchForm.phone = ''
  fetchIntervieweeList()
  ElMessage.info('已重置')
}

const handleEdit = (row) => {
  editForm.sId = row.sId
  editForm.status = row.status
  editForm.reason = row.reason || ''
  editDialogVisible.value = true
}

const handleEditSubmit = () => {
  if (editForm.status === 0 && !editForm.reason) {
    ElMessage.warning('请输入异常原因')
    return
  }
  
  if (editForm.status === 1) {
    editForm.reason = ''
  }
  
  axios.post('http://localhost:8080/interviewee/updateInterviewee', editForm).then(res => {
    if (res.data.code === '200') {
      ElMessage.success('修改成功')
      editDialogVisible.value = false
      fetchIntervieweeList()
    } else {
      ElMessage.error(res.data.msg || '修改失败')
    }
  }).catch(error => {
    console.error('修改失败：', error)
    ElMessage.error('修改失败')
  })
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchIntervieweeList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchIntervieweeList()
}

onMounted(() => {
  userGrade.value = parseInt(sessionStorage.getItem('grade') || '0')
  virtualGrade.value = parseInt(sessionStorage.getItem('virtual_grade') || '0')
  console.log('用户等级：', userGrade.value, '授予权限：', virtualGrade.value)
  fetchIntervieweeList()
})
</script>

<style scoped>
.interviewee {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>