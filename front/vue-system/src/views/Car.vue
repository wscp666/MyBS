<template>
  <div class="car">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>车辆信息管理</span>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="访客账号">
          <el-input v-model="searchForm.visitorId" placeholder="请输入访客账号" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="carList" style="width: 100%" border :key="tableKey">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="visitorId" label="访客账号" width="200" />
        <el-table-column prop="plateNumber" label="车牌号" width="120" />
        <el-table-column prop="carType" label="车辆类型" width="120" />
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
            <el-button size="small" type="primary" @click="handleEdit(scope.row)">修改状态</el-button>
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
    
    <el-dialog v-model="editDialogVisible" title="修改车辆状态" width="500px">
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
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const userGrade = ref(1)

const searchForm = reactive({
  visitorId: ''
})

const carList = ref([])
const total = ref(0)
const pageSize = ref(10)
const currentPage = ref(1)
const tableKey = ref(0)
const editDialogVisible = ref(false)
const editForm = reactive({
  id: null,
  status: 1,
  reason: ''
})

const fetchCarList = () => {
  axios.get('http://localhost:8080/car/list', {
    params: {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }
  }).then(res => {
    if (res.data.code === '200') {
      carList.value = res.data.data.records || []
      total.value = res.data.data.total || 0
      tableKey.value++
    } else {
      ElMessage.error(res.data.msg || '获取车辆列表失败')
    }
  }).catch(error => {
    console.error('获取车辆列表失败：', error)
    ElMessage.error('获取车辆列表失败')
  })
}

const handleEdit = (row) => {
  editForm.id = row.id
  editForm.status = row.status
  editForm.reason = row.reason || ''
  editDialogVisible.value = true
}

const handleSearch = () => {
  if (!searchForm.visitorId) {
    ElMessage.warning('请输入访客账号')
    return
  }
  
  axios.get('http://localhost:8080/car/selectByVisitorId', {
    params: {
      visitorId: searchForm.visitorId
    }
  }).then(res => {
    if (res.data.code === '200') {
      const data = res.data.data
      carList.value = data ? [data] : []
      total.value = carList.value.length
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
  searchForm.visitorId = ''
  fetchCarList()
  ElMessage.info('已重置')
}

const handleEditSubmit = () => {
  if (editForm.status === 0 && !editForm.reason) {
    ElMessage.warning('请输入状态异常原因')
    return
  }
  
  if (editForm.status === 1) {
    editForm.reason = ''
  }
  
  axios.post('http://localhost:8080/car/updateCar', editForm).then(res => {
    if (res.data.code === '200') {
      ElMessage.success('修改成功')
      editDialogVisible.value = false
      fetchCarList()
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
  fetchCarList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchCarList()
}

onMounted(() => {
  userGrade.value = parseInt(sessionStorage.getItem('grade') || '1')
  fetchCarList()
})
</script>

<style scoped>
.car {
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