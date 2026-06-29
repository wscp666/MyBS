<template>
  <div class="reservation">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约审核管理</span>
          <el-form :inline="true" :model="searchForm" class="search-form" v-if="userGrade === 1">
            <el-form-item label="访客账号">
              <el-input v-model="searchForm.visitorId" placeholder="请输入访客账号" />
            </el-form-item>
            <el-form-item label="预约日期">
              <el-date-picker
                v-model="searchForm.date"
                type="date"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                placeholder="请选择日期"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">查询</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </template>
      
      <el-table :data="reservationList" style="width: 100%; overflow-x: auto;" border :key="tableKey">
        <el-table-column prop="id" label="ID" width="70" fixed="left" />
        <el-table-column prop="visitorId" label="访客账号" width="110" />
        <el-table-column prop="visitorName" label="访客姓名" width="90" />
        <el-table-column prop="carType" label="车辆类型" width="90" />
        <el-table-column prop="plateNumber" label="车牌号" width="110" />
        <el-table-column prop="idType" label="证件类型" width="90" />
        <el-table-column prop="idNumber" label="证件号码" width="140">
          <template #default="scope">
            {{ maskIdNumber(scope.row.idNumber) }}
          </template>
        </el-table-column>
        <el-table-column prop="department" label="访客单位" width="110" />
        <el-table-column prop="date" label="入校日期" width="110" />
        <el-table-column prop="startTime" label="入校开始时间" width="110" />
        <el-table-column prop="endTime" label="入校结束时间" width="110" />
        <el-table-column prop="campus" label="预约校区" width="90" />
        <el-table-column prop="sId" label="被访人ID" width="110" />
        <el-table-column prop="name" label="被访人姓名" width="90" />
        <el-table-column prop="college" label="被访人学院" width="110" />
        <el-table-column prop="major" label="被访人专业" width="110" />
        <el-table-column prop="relative" label="与访客关系" width="110" />
        <el-table-column prop="reason" label="入校事由" width="140" show-overflow-tooltip />
        <el-table-column prop="status" label="三级审核状态" width="120">
          <template #default="scope">
            <el-tag :type="getAuditStatusType(scope.row.status)" size="small">
              {{ getAuditStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="finalStatus" label="最终状态" width="120">
          <template #default="scope">
            <el-tag :type="getFinalStatusType(scope.row.finalStatus)" size="small">
              {{ getFinalStatusText(scope.row.finalStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="feedback" label="反馈原因" width="150" show-overflow-tooltip />
        <el-table-column prop="userId2" label="二级审核员账号" width="130" />
        <el-table-column prop="userId3" label="三级审核员账号" width="130" />
        <el-table-column prop="auditTime2" label="二级审核时间" width="180" />
        <el-table-column prop="auditTime3" label="三级审核时间" width="180" />
        <el-table-column prop="passTime" label="实际入校时间" width="180" />
        <el-table-column prop="leftTime" label="实际离校时间" width="180" />
        <el-table-column prop="money" label="车辆费用" width="100" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" type="info" @click="handleView(scope.row)">查看</el-button>
            <el-button
              size="small"
              type="success"
              @click="handleAudit(scope.row, 'pass')"
              v-if="canAudit(scope.row)"
            >
              通过
            </el-button>
            <el-button
              size="small"
              type="danger"
              @click="handleAudit(scope.row, 'reject')"
              v-if="canAudit(scope.row)"
            >
              驳回
            </el-button>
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
    
    <el-dialog v-model="viewDialogVisible" title="预约详情" width="900px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="ID">{{ viewInfo.id || '-' }}</el-descriptions-item>
        <el-descriptions-item label="访客账号">{{ viewInfo.visitorId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="访客姓名">{{ viewInfo.visitorName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="车辆类型">{{ viewInfo.carType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="车牌号">{{ viewInfo.plateNumber || '-' }}</el-descriptions-item>
        <el-descriptions-item label="证件类型">{{ viewInfo.idType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="证件号码">{{ maskIdNumber(viewInfo.idNumber) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="访客单位">{{ viewInfo.department || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入校日期">{{ viewInfo.date || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入校开始时间">{{ viewInfo.startTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入校结束时间">{{ viewInfo.endTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="预约校区">{{ viewInfo.campus || '-' }}</el-descriptions-item>
        <el-descriptions-item label="被访人ID">{{ viewInfo.sId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="被访人姓名">{{ viewInfo.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="被访人学院">{{ viewInfo.college || '-' }}</el-descriptions-item>
        <el-descriptions-item label="被访人专业">{{ viewInfo.major || '-' }}</el-descriptions-item>
        <el-descriptions-item label="与访客关系">{{ viewInfo.relative || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入校事由">
          <div style="white-space: pre-wrap;">{{ viewInfo.reason || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="三级审核状态">
          <el-tag :type="getAuditStatusType(viewInfo.status)" size="small">
            {{ getAuditStatusText(viewInfo.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="最终状态">
          <el-tag :type="getFinalStatusType(viewInfo.finalStatus)" size="small">
            {{ getFinalStatusText(viewInfo.finalStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="二级审核员账号">{{ viewInfo.userId2 || '-' }}</el-descriptions-item>
        <el-descriptions-item label="三级审核员账号">{{ viewInfo.userId3 || '-' }}</el-descriptions-item>
        <el-descriptions-item label="二级审核时间">{{ viewInfo.auditTime2 || '-' }}</el-descriptions-item>
        <el-descriptions-item label="三级审核时间">{{ viewInfo.auditTime3 || '-' }}</el-descriptions-item>
        <el-descriptions-item label="反馈原因">{{ viewInfo.feedback || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际入校时间">{{ viewInfo.passTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际离校时间">{{ viewInfo.leftTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="车辆费用">{{ viewInfo.money || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ viewInfo.createTime || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="auditDialogVisible" :title="auditDialogTitle" width="500px">
      <el-form :model="auditForm" :rules="auditRules" ref="auditFormRef" label-width="100px">
        <el-form-item label="与访客关系" prop="relative" v-if="auditType === 'pass' && auditForm.currentRelative === null">
          <el-input v-model="auditForm.relative" placeholder="请输入与访客关系" />
        </el-form-item>
        <el-form-item label="反馈原因" prop="feedback" v-if="auditType === 'reject'">
          <el-input
            v-model="auditForm.feedback"
            type="textarea"
            :rows="3"
            placeholder="请输入反馈原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAuditSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import { useAuditStore } from '../store/auditStore'

const router = useRouter()

const userGrade = ref(0)
const virtualGrade = ref(0)
const userCollege = ref('')
const userMajor = ref('')
const userId = ref('')

const searchForm = reactive({
  visitorId: '',
  date: ''
})

const reservationList = ref([])
const total = ref(0)
const pageSize = ref(10)
const currentPage = ref(1)
const tableKey = ref(0)
const viewDialogVisible = ref(false)
const auditDialogVisible = ref(false)
const auditDialogTitle = ref('')
const auditType = ref('')
const auditFormRef = ref(null)

const viewInfo = reactive({
  id: '',
  visitorId: '',
  visitorName: '',
  carType: '',
  plateNumber: '',
  idType: '',
  idNumber: '',
  department: '',
  date: '',
  startTime: '',
  endTime: '',
  campus: '',
  sId: '',
  name: '',
  college: '',
  major: '',
  relative: '',
  reason: '',
  status: 0,
  finalStatus: 0,
  feedback: '',
  userId2: '',
  userId3: '',
  auditTime2: '',
  auditTime3: '',
  passTime: '',
  leftTime: '',
  money: 0,
  createTime: ''
})

const auditForm = reactive({
  id: null,
  relative: '',
  feedback: '',
  currentRelative: null
})

const auditRules = {
  relative: [{ required: true, message: '请输入与访客关系', trigger: 'blur' }],
  feedback: [{ required: true, message: '请输入反馈原因', trigger: 'blur' }]
}

const getAuditRules = () => {
  const rules = {
    feedback: [{ required: true, message: '请输入反馈原因', trigger: 'blur' }]
  }
  if (auditType.value === 'pass' && auditForm.currentRelative === null) {
    rules.relative = [{ required: true, message: '请输入与访客关系', trigger: 'blur' }]
  }
  return rules
}

const getAuditStatusType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return typeMap[status] || 'info'
}

const getAuditStatusText = (status) => {
  const textMap = {
    0: '审核中',
    1: '通过',
    2: '驳回'
  }
  return textMap[status] || '未知'
}

const getFinalStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}

const getFinalStatusText = (status) => {
  const textMap = {
    0: '预约中',
    1: '已通过',
    2: '已取消',
    3: '已驳回'
  }
  return textMap[status] || '未知'
}

const maskIdNumber = (idNumber) => {
  if (!idNumber) return ''
  const str = String(idNumber)
  if (str.length <= 8) {
    return str.substring(0, 2) + '****' + str.substring(str.length - 2)
  } else {
    return str.substring(0, 4) + '********' + str.substring(str.length - 4)
  }
}

const canAudit = (row) => {
  if (userGrade.value === 1) {
    return false
  } else if (userGrade.value === 2) {
    return row.finalStatus === 0
  } else if (userGrade.value === 3 && virtualGrade.value === 1) {
    return row.finalStatus === 0 && row.status === 0
  } else if (userGrade.value === 3 && virtualGrade.value === 0) {
    return row.finalStatus === 0 && row.status === 0
  }
  return false
}

const getAuditParams = () => {
  const params = {
    pageNum: currentPage.value,
    pageSize: pageSize.value
  }
  
  if (userGrade.value === 2) {
    params.college = userCollege.value
  } else if (userGrade.value === 3 && virtualGrade.value === 1) {
    params.major = userMajor.value
  } else if (userGrade.value === 3 && virtualGrade.value === 0) {
    params.major = userMajor.value
    params.sId = userId.value
  }
  
  return params
}

const fetchReservationList = () => {
  const params = getAuditParams()
  console.log('查询参数：', params)
  
  axios.get('http://localhost:8080/reservation/list', {
    params: params
  }).then(res => {
    console.log('后端返回的完整数据：', res.data)
    console.log('records：', res.data.data?.records)
    console.log('total：', res.data.data?.total)
    if (res.data.code === '200') {
      reservationList.value = res.data.data.records || []
      total.value = res.data.data.total || 0
      console.log('赋值后的列表长度：', reservationList.value.length)
      tableKey.value++
    } else {
      ElMessage.error(res.data.msg || '获取预约列表失败')
    }
  }).catch(error => {
    console.error('获取预约列表失败：', error)
    ElMessage.error('获取预约列表失败')
  })
}

const handleSearch = () => {
  if (!searchForm.visitorId && !searchForm.date) {
    ElMessage.warning('请输入访客账号或预约日期')
    return
  }
  
  const params = {}
  if (searchForm.visitorId) {
    params.visitorId = searchForm.visitorId
  }
  if (searchForm.date) {
    params.date = searchForm.date
  }
  
  axios.get('http://localhost:8080/reservation/search', {
    params: params
  }).then(res => {
    if (res.data.code === '200') {
      const data = res.data.data
      reservationList.value = Array.isArray(data) ? data : [data]
      total.value = reservationList.value.length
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
  searchForm.date = ''
  fetchReservationList()
  ElMessage.info('已重置')
}

const handleView = (row) => {
  Object.assign(viewInfo, {
    id: row.id,
    visitorId: row.visitorId,
    visitorName: row.visitorName,
    carType: row.carType,
    plateNumber: row.plateNumber,
    idType: row.idType,
    idNumber: row.idNumber,
    department: row.department,
    date: row.date,
    startTime: row.startTime,
    endTime: row.endTime,
    campus: row.campus,
    sId: row.sId || row.SId,
    name: row.name,
    college: row.college,
    major: row.major,
    relative: row.relative,
    reason: row.reason,
    status: row.status,
    finalStatus: row.finalStatus,
    feedback: row.feedback,
    userId2: row.userId2,
    userId3: row.userId3,
    auditTime2: row.auditTime2,
    auditTime3: row.auditTime3,
    passTime: row.passTime,
    leftTime: row.leftTime,
    money: row.money,
    createTime: row.createTime
  })
  viewDialogVisible.value = true
}

const handleAudit = (row, type) => {
  auditDialogTitle.value = type === 'pass' ? '确认通过' : '确认驳回'
  auditType.value = type
  auditForm.id = row.id
  auditForm.relative = ''
  auditForm.feedback = ''
  auditForm.currentRelative = row.relative
  auditDialogVisible.value = true
}

const handleAuditSubmit = () => {
  auditFormRef.value.validate((valid) => {
    if (valid) {
      const params = {
        id: auditForm.id
      }
      
      if (userGrade.value === 1) {
        params.userId1 = userId.value
        if (auditType.value === 'pass') {
          params.finalStatus = 1
          params.relative = auditForm.relative
          params.auditTime2 = new Date().toISOString().slice(0, 19).replace('T', ' ')
        } else {
          params.finalStatus = 3
          params.feedback = auditForm.feedback
          params.auditTime2 = new Date().toISOString().slice(0, 19).replace('T', ' ')
        }
      } else if (userGrade.value === 2) {
        params.userId2 = userId.value
        if (auditType.value === 'pass') {
          params.finalStatus = 1
          params.relative = auditForm.relative
          params.auditTime2 = new Date().toISOString().slice(0, 19).replace('T', ' ')
        } else {
          params.finalStatus = 3
          params.feedback = auditForm.feedback
          params.auditTime2 = new Date().toISOString().slice(0, 19).replace('T', ' ')
        }
      } else if (userGrade.value === 3 && virtualGrade.value === 1) {
        params.userId3 = userId.value
        if (auditType.value === 'pass') {
          params.finalStatus = 1
          params.relative = auditForm.relative
          params.auditTime3 = new Date().toISOString().slice(0, 19).replace('T', ' ')
        } else {
          params.finalStatus = 3
          params.feedback = auditForm.feedback
          params.auditTime3 = new Date().toISOString().slice(0, 19).replace('T', ' ')
        }
      } else if (userGrade.value === 3 && virtualGrade.value === 0) {
        params.userId3 = userId.value
        if (auditType.value === 'pass') {
          params.status = 1
          params.relative = auditForm.relative
          params.auditTime3 = new Date().toISOString().slice(0, 19).replace('T', ' ')
        } else {
          params.status = 2
          params.feedback = auditForm.feedback
          params.auditTime3 = new Date().toISOString().slice(0, 19).replace('T', ' ')
        }
      }
      
      const apiUrl = userGrade.value === 1 ? 'http://localhost:8080/reservation/audit' : 
                     userGrade.value === 2 ? 'http://localhost:8080/reservation/audit' : 
                     'http://localhost:8080/reservation/audit'
      
      axios.post(apiUrl, params).then(res => {
        if (res.data.code === '200') {
          ElMessage.success(auditType.value === 'pass' ? '审核通过' : '审核驳回')
          auditDialogVisible.value = false
          fetchReservationList()
          const { refreshPendingCount } = useAuditStore()
          refreshPendingCount()
          router.push(router.currentRoute.value.fullPath)
        } else {
          ElMessage.error(res.data.msg || '审核失败')
        }
      }).catch(error => {
        console.error('审核失败：', error)
        ElMessage.error('审核失败')
      })
    }
  })
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchReservationList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchReservationList()
}

onMounted(() => {
  userGrade.value = parseInt(sessionStorage.getItem('grade') || '0')
  virtualGrade.value = parseInt(sessionStorage.getItem('virtual_grade') || '0')
  userCollege.value = sessionStorage.getItem('college') || ''
  userMajor.value = sessionStorage.getItem('major') || ''
  userId.value = sessionStorage.getItem('user_id') || ''
  console.log('用户信息：', {
    grade: userGrade.value,
    virtualGrade: virtualGrade.value,
    college: userCollege.value,
    major: userMajor.value,
    userId: userId.value
  })
  fetchReservationList()
})
</script>

<style scoped>
.reservation {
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