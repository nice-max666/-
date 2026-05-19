<template>
  <div class="dashboard">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1>毕业选题系统 - 学生端</h1>
          <div class="user-info">
            <span>欢迎, {{ user.name }}</span>
            <el-button type="primary" @click="$emit('logout')">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu :default-active="activeMenu" class="el-menu-vertical-demo">
            <el-menu-item index="1" @click="activeMenu = '1'">浏览选题</el-menu-item>
            <el-menu-item index="2" @click="activeMenu = '2'">我的选题</el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <div v-if="activeMenu === '1'">
            <h3>可选题列表</h3>
            <el-input v-model="searchKeyword" placeholder="搜索选题标题" style="width: 300px; margin-bottom: 20px;"></el-input>
            <el-table :data="filteredTopics" border>
              <el-table-column prop="topicId" label="ID"></el-table-column>
              <el-table-column prop="title" label="选题名称"></el-table-column>
              <el-table-column prop="category" label="分类"></el-table-column>
              <el-table-column prop="teacherId" label="指导教师"></el-table-column>
              <el-table-column prop="currentStudents" label="已选人数"></el-table-column>
              <el-table-column prop="maxStudents" label="最大人数"></el-table-column>
              <el-table-column prop="status" label="状态">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'active' ? 'success' : 'danger'">
                    {{ scope.row.status === 'active' ? '可申请' : '已关闭' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作">
                <template #default="scope">
                  <el-button @click="showTopicDetail(scope.row)" type="primary" size="small">查看详情</el-button>
                  <el-button @click="applyTopic(scope.row)" type="success" size="small" :disabled="scope.row.status !== 'active' || scope.row.currentStudents >= scope.row.maxStudents">申请</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div v-else-if="activeMenu === '2'">
            <h3>我的选题申请</h3>
            <el-table :data="mySelections" border>
              <el-table-column prop="selectionId" label="申请ID"></el-table-column>
              <el-table-column prop="topicId" label="选题ID"></el-table-column>
              <el-table-column label="选题名称">
                <template #default="scope">
                  {{ getTopicTitle(scope.row.topicId) }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态">
                <template #default="scope">
                  <el-tag :type="getStatusType(scope.row.status)">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="applyTime" label="申请时间"></el-table-column>
              <el-table-column prop="remark" label="备注"></el-table-column>
            </el-table>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <el-dialog title="选题详情" v-model="showDetailDialog" width="600px">
      <el-form v-if="selectedTopic" :model="selectedTopic" label-width="100px">
        <el-form-item label="选题名称">
          {{ selectedTopic.title }}
        </el-form-item>
        <el-form-item label="分类">
          {{ selectedTopic.category }}
        </el-form-item>
        <el-form-item label="指导教师">
          {{ selectedTopic.teacherId }}
        </el-form-item>
        <el-form-item label="描述">
          {{ selectedTopic.description }}
        </el-form-item>
        <el-form-item label="要求">
          {{ selectedTopic.requirements }}
        </el-form-item>
        <el-form-item label="名额">
          {{ selectedTopic.currentStudents }} / {{ selectedTopic.maxStudents }}
        </el-form-item>
        <el-form-item label="状态">
          <el-tag :type="selectedTopic.status === 'active' ? 'success' : 'danger'">
            {{ selectedTopic.status === 'active' ? '可申请' : '已关闭' }}
          </el-tag>
        </el-form-item>
      </el-form>
    </el-dialog>

    <el-dialog title="申请选题" v-model="showApplyDialog" width="500px">
      <el-form :model="applyForm" label-width="80px">
        <el-form-item label="备注">
          <el-input v-model="applyForm.remark" type="textarea" placeholder="请输入申请备注（可选）"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showApplyDialog = false">取消</el-button>
        <el-button type="primary" @click="submitApply">确认申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { topicApi, selectionApi } from '../api'

const props = defineProps(['user'])
defineEmits(['logout'])

const activeMenu = ref('1')
const searchKeyword = ref('')
const topics = ref([])
const mySelections = ref([])
const showDetailDialog = ref(false)
const showApplyDialog = ref(false)
const selectedTopic = ref(null)
const applyForm = ref({ remark: '' })

const filteredTopics = computed(() => {
  return topics.value.filter(topic => 
    topic.title.toLowerCase().includes(searchKeyword.value.toLowerCase())
  )
})

const getTopicTitle = (topicId) => {
  const topic = topics.value.find(t => t.topicId === topicId)
  return topic ? topic.title : '未知'
}

const getStatusType = (status) => {
  switch(status) {
    case 'pending': return 'warning'
    case 'accepted': return 'success'
    case 'rejected': return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status) => {
  switch(status) {
    case 'pending': return '待审核'
    case 'accepted': return '已通过'
    case 'rejected': return '已拒绝'
    default: return status
  }
}

const showTopicDetail = (topic) => {
  selectedTopic.value = topic
  showDetailDialog.value = true
}

const applyTopic = (topic) => {
  selectedTopic.value = topic
  applyForm.value = { remark: '' }
  showApplyDialog.value = true
}

const submitApply = async () => {
  try {
    const response = await selectionApi.create({
      studentId: props.user.studentId || props.user.userId,
      topicId: selectedTopic.value.topicId,
      remark: applyForm.value.remark
    })
    if (response.data.code === 200) {
      alert('申请成功')
      showApplyDialog.value = false
      loadMySelections()
      loadTopics()
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('申请失败')
  }
}

const loadTopics = async () => {
  try {
    const response = await topicApi.getAll()
    if (response.data.code === 200) {
      topics.value = response.data.data
    }
  } catch (error) {
    console.error('加载选题失败', error)
  }
}

const loadMySelections = async () => {
  const userId = props.user.studentId || props.user.userId
  try {
    const response = await selectionApi.getByStudentId(userId)
    if (response.data.code === 200) {
      mySelections.value = response.data.data
    }
  } catch (error) {
    console.error('加载我的选题失败', error)
  }
}

onMounted(() => {
  loadTopics()
  loadMySelections()
})
</script>

<style scoped>
.dashboard {
  min-height: 100vh;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info span {
  font-size: 16px;
}

.el-menu-vertical-demo {
  height: 100%;
}
</style>