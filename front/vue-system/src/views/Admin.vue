<template>
  <div class="admin">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>管理员信息管理</span>
          <el-button type="primary" @click="handleAdd">新增管理员</el-button>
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
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleEdit(scope.row)">修改</el-button>
            <el-button size="small" type="warning" @click="handleResetPassword(scope.row)">重置密码</el-button>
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="账号" prop="userId" v-if="!isEdit">
          <el-input v-model="form.userId" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="姓名" prop="name" v-if="!isEdit">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="学院" prop="college">
          <el-select v-model="form.college" placeholder="请选择学院" clearable>
            <el-option
              v-for="item in collegeList"
              :key="item.id"
              :label="item.name"
              :value="item.name"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-select v-model="form.major" placeholder="请选择专业" clearable>
            <el-option
              v-for="item in majorList"
              :key="item.id"
              :label="item.name"
              :value="item.name"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="校区" prop="campus">
          <el-select v-model="form.campus" placeholder="请选择校区" clearable>
            <el-option
              v-for="item in campusList"
              :key="item.id"
              :label="item.name"
              :value="item.name"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">异常</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="授予权限" prop="virtualGrade">
          <el-radio-group v-model="form.virtualGrade">
            <el-radio :label="0">无权限</el-radio>
            <el-radio :label="1">2级权限</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="权限等级" prop="grade">
          <el-radio-group v-model="form.grade">
            <el-radio :label="1">一级管理员</el-radio>
            <el-radio :label="2">二级管理员</el-radio>
            <el-radio :label="3">三级管理员</el-radio>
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

const searchForm = reactive({
  userId: ''
})

const adminList = ref([])
const total = ref(0)
const pageSize = ref(10)
const currentPage = ref(1)
const dialogVisible = ref(false)
const dialogTitle = ref('新增管理员')
const formRef = ref(null)
const isEdit = ref(false)
const collegeList = ref([])
const campusList = ref([])
const majorList = ref([])
const currentUserId = ref('')
const form = reactive({
  userId: '',
  name: '',
  password: '',
  college: '',
  major: '',
  campus: '',
  phone: '',
  virtualGrade: 0,
  grade: 3,
  status: 1
})

const rules = {
  userId: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { pattern: /^\d+$/, message: '账号必须由数字组成', trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, max: 18, message: '密码长度在 8 到 18 个字符', trigger: 'blur' },
    { pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,18}$/, message: '密码必须由字母和数字组成', trigger: 'blur' }
  ],
  college: [{ required: true, message: '请输入学院', trigger: 'blur' }],
  campus: [{ required: true, message: '请输入校区', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  virtualGrade: [{ required: true, message: '请选择授予权限', trigger: 'change' }],
  grade: [{ required: true, message: '请选择权限等级', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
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

const fetchCollegeList = () => {
  axios.get('http://localhost:8080/admin/getColleges').then(res => {
    if (res.data.code === '200') {
      const list = res.data.data || []
      collegeList.value = list.filter(item => item.grade === 1)
      campusList.value = list.filter(item => item.grade === 0)
      majorList.value = list.filter(item => item.grade === 2)
      console.log('学院列表：', collegeList.value)
      console.log('校区列表：', campusList.value)
      console.log('专业列表：', majorList.value)
    } else {
      ElMessage.error(res.data.msg || '获取学院列表失败')
    }
  }).catch(error => {
    console.error('获取学院列表失败：', error)
    ElMessage.error('获取学院列表失败')
  })
}

const fetchAdminList = () => {
  axios.get('http://localhost:8080/admin/list', {
    params: {
      pageNum: currentPage.value,
      pageSize: pageSize.value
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

const handleSearch = () => {
  if (!searchForm.userId) {
    ElMessage.warning('请输入账号')
    return
  }
  
  axios.get('http://localhost:8080/admin/selectOneById', {
    params: {
      userId: searchForm.userId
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

const handleAdd = () => {
  dialogTitle.value = '新增管理员'
  isEdit.value = false
  form.userId = ''
  form.name = ''
  form.password = ''
  form.college = collegeList.value.length > 0 ? collegeList.value[0].name : ''
  form.major = majorList.value.length > 0 ? majorList.value[0].name : ''
  form.campus = campusList.value.length > 0 ? campusList.value[0].name : ''
  form.phone = ''
  form.virtualGrade = 0
  form.grade = 3
  form.status = 1
  dialogVisible.value = true
}

const handleEdit = (row) => {
  if (row.userId === currentUserId.value) {
    ElMessage.warning('不能修改当前登录账号的信息')
    return
  }
  dialogTitle.value = '修改管理员'
  isEdit.value = true
  form.userId = row.userId
  form.name = row.name
  form.password = ''
  form.college = row.college
  form.major = row.major
  form.campus = row.campus
  form.phone = row.phone
  form.virtualGrade = row.virtualGrade
  form.grade = row.grade
  form.status = row.status
  console.log('编辑时的值：', {
    college: form.college,
    major: form.major,
    campus: form.campus
  })
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      if (isEdit.value) {
        axios.post('http://localhost:8080/admin/updateAdmin', form).then(res => {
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
      } else {
        axios.post('http://localhost:8080/admin/addAdmin', form).then(res => {
          if (res.data.code === '200') {
            ElMessage.success('新增成功')
            dialogVisible.value = false
            fetchAdminList()
          } else {
            ElMessage.error(res.data.msg || '新增失败')
          }
        }).catch(error => {
          console.error('新增失败：', error)
          ElMessage.error('新增失败')
        })
      }
    }
  })
}

const handleResetPassword = (row) => {
  if (row.userId === currentUserId.value) {
    ElMessage.warning('不能重置当前登录账号的密码')
    return
  }
  ElMessageBox.confirm(`确认重置管理员 ${row.name} 的密码？`, '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    axios.post('http://localhost:8080/admin/resetPassword', { userId: row.userId }).then(res => {
      if (res.data.code === '200') {
        ElMessage.success('密码重置成功，新密码为：cqut6666')
        fetchAdminList()
      } else {
        ElMessage.error(res.data.msg || '重置密码失败')
      }
    }).catch(error => {
      console.error('重置密码失败：', error)
      ElMessage.error('重置密码失败')
    })
  }).catch(() => {})
}

const handleDelete = (row) => {
  if (row.userId === currentUserId.value) {
    ElMessage.warning('不能删除当前登录账号')
    return
  }
  ElMessageBox.confirm('确认删除该管理员？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    axios.post('http://localhost:8080/admin/deleteAdmin', { userId: row.userId }).then(res => {
      if (res.data.code === '200') {
        ElMessage.success('删除成功')
        fetchAdminList()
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
  fetchAdminList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchAdminList()
}

onMounted(() => {
  currentUserId.value = sessionStorage.getItem('user_id') || ''
  fetchCollegeList()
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