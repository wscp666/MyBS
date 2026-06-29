<template>
  <div class="admin">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>三级管理员管理</span>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="账号">
          <el-input v-model="searchForm.userId" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="adminList" style="width: 100%" border>
        <el-table-column prop="userId" label="账号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="password" label="密码" width="100">
          <template #default="scope">
            <span>******</span>
          </template>
        </el-table-column>
        <el-table-column prop="college" label="学院" width="120" />
        <el-table-column prop="major" label="专业" width="120" />
        <el-table-column prop="campus" label="校区" width="80" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
              {{ scope.row.status === 1 ? '正常' : '异常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="virtualGrade" label="授予权限" width="110">
          <template #default="scope">
            <el-tag :type="getGradeType(scope.row.virtualGrade)" size="small">
              {{ getVirtualGradeText(scope.row.virtualGrade) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="grade" label="权限等级" width="110">
          <template #default="scope">
            <el-tag :type="getGradeType(scope.row.grade)" size="small">
              {{ getGradeText(scope.row.grade) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleEdit(scope.row)">授予权限</el-button>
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="400px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="授予权限" prop="virtualGrade">
          <el-radio-group v-model="form.virtualGrade">
            <el-radio :label="0">无权限</el-radio>
            <el-radio :label="1">2级权限</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const currentCollege = ref('')

const searchForm = reactive({
  userId: ''
})

const adminList = ref([])
const total = ref(0)
const pageSize = ref(10)
const currentPage = ref(1)
const dialogVisible = ref(false)
const dialogTitle = ref('修改授予权限')
const formRef = ref(null)
const isEdit = ref(true)
const form = reactive({
  userId: '',
  virtualGrade: 0
})

const rules = {
  virtualGrade: [{ required: true, message: '请选择授予权限', trigger: 'change' }]
}

const getGradeType = (grade) => {
  const typeMap = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'info'
  }
  return typeMap[grade] || 'info'
}

const getGradeText = (grade) => {
  const textMap = {
    1: '一级管理员',
    2: '二级管理员',
    3: '三级管理员'
  }
  return textMap[grade] || '未知'
}

const getVirtualGradeText = (virtualGrade) => {
  const textMap = {
    0: '无权限',
    1: '二级权限'
  }
  return textMap[virtualGrade] || '未知'
}

// 分页查询
const fetchAdminList = () => {
  axios.get('http://localhost:8080/admin/thirdLevelList', {
    params: {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      college: currentCollege.value
    }
  }).then(res => {
    if (res.data.code === '200') {
      adminList.value = res.data.data.records || []
      total.value = res.data.data.total || 0
    } else {
      ElMessage.error(res.data.msg || '获取管理员列表失败')
    }
  }).catch(error => {
    console.error('获取管理员列表失败：', error)
    ElMessage.error('获取管理员列表失败')
  })
}

// 按账号查询
const handleSearch = () => {
  if (!searchForm.userId) {
    ElMessage.warning('请输入账号')
    return
  }
  
  axios.get('http://localhost:8080/admin/selectThirdLevelById', {
    params: {
      userId: searchForm.userId,
      college: currentCollege.value
    }
  }).then(res => {
    if (res.data.code === '200') {
      const data = res.data.data
      adminList.value = data ? [data] : []
      total.value = adminList.value.length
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
  searchForm.userId = ''
  fetchAdminList()
  ElMessage.info('已重置')
}

const handleEdit = (row) => {
  dialogTitle.value = '修改授予权限'
  isEdit.value = true
  form.userId = row.userId
  form.virtualGrade = row.virtualGrade
  dialogVisible.value = true
}

// 修改授予权限
const handleSubmit = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      const updateData = {
        userId: form.userId,
        virtualGrade: form.virtualGrade
      }
      axios.post('http://localhost:8080/admin/updateVirtualGrade', updateData).then(res => {
        if (res.data.code === '200') {
          ElMessage.success('修改成功')
          dialogVisible.value = false
          fetchAdminList()
        } else {
          ElMessage.error(res.data.msg || '修改失败')
        }
      }).catch(error => {
        console.error('修改失败：', error)
        ElMessage.error('修改失败')
      })
    }
  })
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchAdminList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchAdminList()
}

onMounted(() => {
  currentCollege.value = sessionStorage.getItem('college') || ''
  fetchAdminList()
})
</script>

<style scoped>
.admin {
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