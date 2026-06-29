<template>
  <div class="time-config">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>时段配置管理</span>
          <el-button type="primary" size="small" @click="handleAdd">新增时段</el-button>
        </div>
      </template>
      
      <el-table :data="timeConfigList" style="width: 100%" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="adminId" label="管理员账号" width="120" />
        <el-table-column prop="campus" label="校区" width="120" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="scope">
            <el-tag :type="getTypeTagType(scope.row.type)" size="small">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="100" />
        <el-table-column prop="endTime" label="结束时间" width="100" />
        <el-table-column prop="maxDaily" label="可通行数量" width="120" />
        <el-table-column prop="actualCapacity" label="实时入校人数" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
              {{ scope.row.status === 1 ? '正常' : '异常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="beginDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" type="info" @click="handleView(scope.row)">查看</el-button>
            <el-button size="small" type="primary" @click="handleEditStatus(scope.row)">修改状态</el-button>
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
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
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
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型" clearable>
            <el-option label="默认" :value="1" />
            <el-option label="临时通行" :value="2" />
            <el-option label="临时禁行" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-time-picker
            v-model="form.startTime"
            format="HH:mm"
            value-format="HH:mm"
            placeholder="请选择开始时间"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-time-picker
            v-model="form.endTime"
            format="HH:mm"
            value-format="HH:mm"
            placeholder="请选择结束时间"
          />
        </el-form-item>
        <el-form-item label="可通行数量" prop="maxDaily">
          <el-input-number v-model="form.maxDaily" :min="0" placeholder="请输入可通行数量" />
        </el-form-item>
        <el-form-item label="实时入校人数" prop="actualCapacity">
          <el-input-number v-model="form.actualCapacity" :min="0" placeholder="请输入实时入校人数" />
        </el-form-item>
        <el-form-item label="开始日期" prop="beginDate" v-if="form.type !== 1">
          <el-date-picker
            v-model="form.beginDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="请选择开始日期"
          />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate" v-if="form.type !== 1">
          <el-date-picker
            v-model="form.endDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="请选择结束日期"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">异常</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="viewDialogVisible" title="时段配置详情" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="ID">{{ viewInfo.id || '-' }}</el-descriptions-item>
        <el-descriptions-item label="管理员账号">{{ viewInfo.adminId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="校区">{{ viewInfo.campus || '-' }}</el-descriptions-item>
        <el-descriptions-item label="类型">
          <el-tag :type="getTypeTagType(viewInfo.type)" size="small">
            {{ getTypeText(viewInfo.type) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ viewInfo.startTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ viewInfo.endTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="可通行数量">{{ viewInfo.maxDaily || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实时入校人数">{{ viewInfo.actualCapacity || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="viewInfo.status === 1 ? 'success' : 'info'" size="small">
            {{ viewInfo.status === 1 ? '正常' : '异常' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="开始日期">{{ viewInfo.beginDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="结束日期">{{ viewInfo.endDate || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const campusList = ref([])
const timeConfigList = ref([])
const total = ref(0)
const pageSize = ref(10)
const currentPage = ref(1)
const dialogVisible = ref(false)
const dialogTitle = ref('新增时段')
const formRef = ref(null)
const viewDialogVisible = ref(false)
const form = reactive({
  id: null,
  adminId: '',
  campus: '',
  type: 1,
  startTime: '',
  endTime: '',
  maxDaily: 0,
  actualCapacity: 0,
  beginDate: '',
  endDate: '',
  status: 1
})

const viewInfo = reactive({
  id: '',
  adminId: '',
  campus: '',
  type: 1,
  startTime: '',
  endTime: '',
  maxDaily: 0,
  actualCapacity: 0,
  beginDate: '',
  endDate: '',
  status: 1
})

const rules = {
  campus: [{ required: true, message: '请选择校区', trigger: 'change' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  maxDaily: [{ required: true, message: '请输入可通行数量', trigger: 'blur' }],
  actualCapacity: [{ required: true, message: '请输入实时入校人数', trigger: 'blur' }],
  beginDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const getTypeTagType = (type) => {
  const typeMap = {
    1: 'primary',
    2: 'warning',
    3: 'danger'
  }
  return typeMap[type] || 'info'
}

const getTypeText = (type) => {
  const textMap = {
    1: '默认',
    2: '临时通行',
    3: '临时禁行'
  }
  return textMap[type] || '未知'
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

const fetchTimeConfigList = () => {
  axios.get('http://localhost:8080/timeConfig/timeConfigList', {
    params: {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }
  }).then(res => {
    if (res.data.code === '200') {
      timeConfigList.value = res.data.data.records || []
      total.value = res.data.data.total || 0
    } else {
      ElMessage.error(res.data.msg || '获取时段配置列表失败')
    }
  }).catch(error => {
    console.error('获取时段配置列表失败：', error)
    ElMessage.error('获取时段配置列表失败')
  })
}

const handleAdd = () => {
  dialogTitle.value = '新增时段'
  const userId = sessionStorage.getItem('user_id')
  if (!userId) {
    ElMessage.error('用户未登录')
    return
  }
  Object.assign(form, {
    id: null,
    adminId: userId,
    campus: campusList.value.length > 0 ? campusList.value[0].name : '',
    type: 1,
    startTime: '',
    endTime: '',
    maxDaily: 0,
    actualCapacity: 0,
    beginDate: '',
    endDate: '',
    status: 1
  })
  dialogVisible.value = true
}

const handleView = (row) => {
  Object.assign(viewInfo, {
    id: row.id,
    adminId: row.adminId,
    campus: row.campus,
    type: row.type,
    startTime: row.startTime,
    endTime: row.endTime,
    maxDaily: row.maxDaily,
    actualCapacity: row.actualCapacity,
    beginDate: row.beginDate,
    endDate: row.endDate,
    status: row.status
  })
  viewDialogVisible.value = true
}

const handleEditStatus = (row) => {
  dialogTitle.value = '修改状态'
  const formData = {
    id: row.id,
    adminId: row.adminId,
    campus: row.campus,
    type: row.type,
    startTime: row.startTime,
    endTime: row.endTime,
    maxDaily: row.maxDaily,
    actualCapacity: row.actualCapacity,
    beginDate: row.beginDate,
    endDate: row.endDate,
    status: row.status
  }
  
  console.log('修改状态时的数据：', formData)
  console.log('type 值：', row.type, '是否隐藏日期：', row.type === 1)
  console.log('原始状态：', row.status)
  
  Object.assign(form, formData)
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      if (form.startTime >= form.endTime) {
        ElMessage.warning('开始时间必须小于结束时间')
        return
      }
      if (form.beginDate > form.endDate) {
        ElMessage.warning('开始日期必须小于或等于结束日期')
        return
      }
      
      if (form.id) {
        axios.post('http://localhost:8080/timeConfig/updateTimeConfig', form).then(res => {
          if (res.data.code === '200') {
            ElMessage.success('修改成功')
            dialogVisible.value = false
            fetchTimeConfigList()
          } else {
            ElMessage.error(res.data.msg || '修改失败')
          }
        }).catch(error => {
          console.error('修改失败：', error)
          ElMessage.error('修改失败')
        })
      } else {
        axios.post('http://localhost:8080/timeConfig/addTimeConfig', form).then(res => {
          if (res.data.code === '200') {
            ElMessage.success('新增成功')
            dialogVisible.value = false
            fetchTimeConfigList()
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
  ElMessageBox.confirm('确认删除该时段配置？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    axios.post('http://localhost:8080/timeConfig/deleteTimeConfig', { id: row.id }).then(res => {
      if (res.data.code === '200') {
        ElMessage.success('删除成功')
        fetchTimeConfigList()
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
  fetchTimeConfigList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchTimeConfigList()
}

onMounted(() => {
  fetchCampusList()
  fetchTimeConfigList()
})
</script>

<style scoped>
.time-config {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>