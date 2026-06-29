<template>
  <div class="notice">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>公告管理</span>
          <el-button type="primary" size="small" @click="handleAdd" v-if="userGrade === 1">新增公告</el-button>
        </div>
      </template>
      
      <el-table :data="noticeList" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" width="200" show-overflow-tooltip />
        <el-table-column prop="content" label="内容" show-overflow-tooltip />
        <el-table-column prop="grade" label="等级" width="100">
          <template #default="scope">
            <el-tag :type="getGradeType(scope.row.grade)" size="small">
              {{ getGradeText(scope.row.grade) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
              {{ scope.row.status === 1 ? '正常' : '异常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="scope">
            <el-button size="small" type="info" @click="handleView(scope.row)">查看</el-button>
            <el-button size="small" type="primary" @click="handleEdit(scope.row)" v-if="userGrade === 1">修改</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)" v-if="userGrade === 1">删除</el-button>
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
    
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="发布者ID" prop="publisherId">
          <el-input v-model="form.publisherId" disabled />
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="4"
            placeholder="请输入内容"
          />
        </el-form-item>
        <el-form-item label="等级" prop="grade">
          <el-select v-model="form.grade" placeholder="请选择等级">
            <el-option label="置顶" :value="1" />
            <el-option label="重要" :value="2" />
            <el-option label="常规" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="异常" :value="0" />
            <el-option label="正常" :value="1" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog
      v-model="detailDialogVisible"
      title="公告详情"
      width="600px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="ID">{{ detailInfo.id || '-' }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ detailInfo.title || '-' }}</el-descriptions-item>
        <el-descriptions-item label="内容">
          <div style="white-space: pre-wrap;">{{ detailInfo.content || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="等级">
          <el-tag :type="getGradeType(detailInfo.grade)" size="small">
            {{ getGradeText(detailInfo.grade) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detailInfo.status === 1 ? 'success' : 'info'" size="small">
            {{ detailInfo.status === 1 ? '正常' : '异常' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailInfo.createTime || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const dialogVisible = ref(false)
const dialogTitle = ref('新增公告')
const formRef = ref(null)

const form = reactive({
  id: null,
  publisherId: '',
  title: '',
  content: '',
  grade: 3,
  status: 1
})

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' }
  ],
  grade: [
    { required: true, message: '请选择等级', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

const getGradeType = (grade) => {
  const typeMap = {
    1: 'danger',
    2: 'warning',
    3: 'info'
  }
  return typeMap[grade] || 'info'
}

const getGradeText = (grade) => {
  const textMap = {
    1: '置顶',
    2: '重要',
    3: '常规'
  }
  return textMap[grade] || '未知'
}

const userGrade = ref(1)

const noticeList = ref([])
const total = ref(0)
const pageSize = ref(10)
const currentPage = ref(1)
const detailDialogVisible = ref(false)
const detailInfo = reactive({
  id: '',
  title: '',
  content: '',
  grade: 3,
  status: 1,
  createTime: ''
})

const fetchNoticeList = () => {
  const params = {
    current: currentPage.value,
    size: pageSize.value
  }
  console.log('发送的分页参数：', params)
  
  axios.get('http://localhost:8080/notice/list', {
    params: params
  }).then(res => {
    console.log('后端返回的完整数据：', res.data)
    if (res.data.code === '200') {
      // 修正1：从 records 中获取当前页数据
      noticeList.value = res.data.data.records || []
      // 修正2：使用 total 字段获取总记录数，而不是当前页的长度
      total.value = res.data.data.total || 0
      // 打印验证
      console.log('总记录数：', total.value)
      console.log('当前页数据：', noticeList.value)
      console.log('当前页码：', res.data.data.current)
      console.log('每页大小：', res.data.data.size)
    } else {
      ElMessage.error(res.data.msg || '获取公告列表失败')
    }
  }).catch(error => {
    console.error('获取公告列表失败：', error)
    ElMessage.error('获取公告列表失败')
  })
}


const handleAdd = () => {
  dialogTitle.value = '新增公告'
  const userId = sessionStorage.getItem('user_id')
  if (!userId) {
    ElMessage.error('用户未登录')
    return
  }
  Object.assign(form, {
    id: null,
    publisherId: userId,
    title: '',
    content: '',
    grade: 3,
    status: 1
  })
  dialogVisible.value = true
}

const handleView = (row) => {
  Object.assign(detailInfo, {
    id: row.id,
    title: row.title,
    content: row.content,
    grade: row.grade,
    status: row.status,
    createTime: row.createTime
  })
  detailDialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '修改公告'
  Object.assign(form, {
    id: row.id,
    publisherId: row.publisherId,
    title: row.title,
    content: row.content,
    grade: row.grade,
    status: row.status
  })
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      if (form.id) {
        axios.post('http://localhost:8080/notice/updateNotice', form).then(res => {
          if (res.data.code === '200') {
            ElMessage.success('修改成功')
            dialogVisible.value = false
            fetchNoticeList()
          } else {
            ElMessage.error(res.data.msg || '修改失败')
          }
        }).catch(error => {
          console.error('修改失败：', error)
          ElMessage.error('修改失败')
        })
      } else {
        axios.post('http://localhost:8080/notice/addNotice', form).then(res => {
          if (res.data.code === '200') {
            ElMessage.success('新增成功')
            dialogVisible.value = false
            fetchNoticeList()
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

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该公告？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    axios.delete('http://localhost:8080/notice/deleteNotice', {
      params: {
        id: row.id
      }
    }).then(res => {
      if (res.data.code === '200') {
        ElMessage.success('删除成功')
        fetchNoticeList()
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
  fetchNoticeList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchNoticeList()
}

onMounted(() => {
  userGrade.value = parseInt(sessionStorage.getItem('grade') || '1')
  fetchNoticeList()
})
</script>

<style scoped>
.notice {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>