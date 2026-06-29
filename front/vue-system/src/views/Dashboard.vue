<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>使用注意事项</span>
            </div>
          </template>
          <el-alert
            title="系统使用说明"
            type="info"
            :closable="false"
            show-icon
          >
            <ul class="notice-list">
              <li>请及时审核预约申请，确保访客能够正常入校</li>
              <li>对于违规车辆，请及时拉黑处理</li>
              <li>定期更新时段配置，合理控制预约流量</li>
              <li>重要通知请及时发布公告</li>
              <li>注意保护访客隐私信息，避免泄露敏感数据</li>
              <li>定期更换密码，确保账户安全</li>
              <li>遇到问题请及时联系技术支持</li>
              <li>请勿泄露管理员账号密码</li>
              <li>操作前请仔细核对信息</li>
            </ul>
          </el-alert>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>公告通知</span>
              <el-button type="primary" link size="small" @click="router.push('/home/notice')">查看全部</el-button>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item v-for="notice in noticeList.slice(0, 3)" :key="notice.id" :timestamp="notice.createTime" placement="top">
              <el-card shadow="hover" class="notice-card" @click="viewNotice(notice)">
                <h4>{{ notice.title }}</h4>
                <p class="notice-content">{{ notice.content }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
    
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
        <el-descriptions-item label="状态">
          <el-tag :type="detailInfo.status === 1 ? 'success' : 'info'" size="small">
            {{ detailInfo.status === 1 ? '启用' : '禁用' }}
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
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const router = useRouter()

const detailDialogVisible = ref(false)
const detailInfo = reactive({
  id: '',
  title: '',
  content: '',
  status: 1,
  createTime: ''
})

const noticeList = ref([])

const fetchNoticeList = () => {
  axios.get('http://localhost:8080/notice/list', {
    params: {
      pageNum: 1,
      pageSize: 5
    }
  }).then(res => {
    if (res.data.code === '200') {
      noticeList.value = res.data.data.records || []
    } else {
      ElMessage.error(res.data.msg || '获取公告列表失败')
    }
  }).catch(error => {
    console.error('获取公告列表失败：', error)
    ElMessage.error('获取公告列表失败')
  })
}

const viewNotice = (notice) => {
  Object.assign(detailInfo, {
    id: notice.id,
    title: notice.title,
    content: notice.content,
    status: notice.status,
    createTime: notice.createTime
  })
  detailDialogVisible.value = true
}

onMounted(() => {
  fetchNoticeList()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notice-card {
  cursor: pointer;
  margin-bottom: 10px;
}

.notice-card h4 {
  margin: 0 0 5px 0;
  font-size: 14px;
}

.notice-content {
  margin: 0;
  font-size: 12px;
  color: #666;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-list {
  margin: 10px 0 0 20px;
}

.notice-list li {
  margin: 5px 0;
}
</style>