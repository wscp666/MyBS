<template>
  <div class="college">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>校园部门管理</span>
          <el-button type="primary" @click="handleAdd">新增部门</el-button>
        </div>
      </template>
      
      <el-table :data="collegeList" style="width: 100%" border :key="tableKey">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" width="200" />
        <el-table-column prop="grade" label="级别" width="120">
          <template #default="scope">
            <el-tag :type="getGradeType(scope.row.grade)" size="small">
              {{ getGradeText(scope.row.grade) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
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
    
    <el-dialog v-model="addDialogVisible" title="新增部门" width="500px">
      <el-form :model="addForm" label-width="80px" :rules="rules" ref="addFormRef">
        <el-form-item label="名称" prop="name">
          <el-input v-model="addForm.name" placeholder="请输入部门名称" />
        </el-form-item>
        <el-form-item label="级别" prop="grade">
          <el-select v-model="addForm.grade" placeholder="请选择级别" style="width: 100%">
            <el-option :label="'校区'" :value="0" />
            <el-option :label="'学院'" :value="1" />
            <el-option :label="'专业'" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const collegeList = ref([])
const total = ref(0)
const pageSize = ref(10)
const currentPage = ref(1)
const tableKey = ref(0)
const addDialogVisible = ref(false)
const addFormRef = ref(null)

const addForm = reactive({
  name: '',
  grade: null
})

const rules = {
  name: [
    { required: true, message: '请输入部门名称', trigger: 'blur' }
  ],
  grade: [
    { required: true, message: '请选择级别', trigger: 'change' }
  ]
}

const getGradeType = (grade) => {
  const typeMap = {
    0: 'danger',
    1: 'warning',
    2: 'success'
  }
  return typeMap[grade] || 'info'
}

const getGradeText = (grade) => {
  const textMap = {
    0: '校区',
    1: '学院',
    2: '专业'
  }
  return textMap[grade] || '未知'
}

const fetchCollegeList = () => {
  axios.get('http://localhost:8080/college/list', {
    params: {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }
  }).then(res => {
    if (res.data.code === '200') {
      collegeList.value = res.data.data.records || []
      total.value = res.data.data.total || 0
      tableKey.value++
    } else {
      ElMessage.error(res.data.msg || '获取部门列表失败')
    }
  }).catch(error => {
    console.error('获取部门列表失败：', error)
    ElMessage.error('获取部门列表失败')
  })
}

const handleAdd = () => {
  addForm.name = ''
  addForm.grade = null
  addDialogVisible.value = true
}

const handleAddSubmit = () => {
  addFormRef.value.validate((valid) => {
    if (valid) {
      axios.post('http://localhost:8080/college/add', addForm).then(res => {
        if (res.data.code === '200') {
          ElMessage.success('新增成功')
          addDialogVisible.value = false
          fetchCollegeList()
        } else {
          ElMessage.error(res.data.msg || '新增失败')
        }
      }).catch(error => {
        console.error('新增失败：', error)
        ElMessage.error('新增失败')
      })
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该部门信息？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    axios.delete(`http://localhost:8080/college/delete/${row.id}`).then(res => {
      if (res.data.code === '200') {
        ElMessage.success('删除成功')
        fetchCollegeList()
      } else {
        ElMessage.error(res.data.msg || '删除失败')
      }
    }).catch(error => {
      console.error('删除失败：', error)
      ElMessage.error('删除失败')
    })
  }).catch(() => {})
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchCollegeList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchCollegeList()
}

onMounted(() => {
  fetchCollegeList()
})
</script>

<style scoped>
.college {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>