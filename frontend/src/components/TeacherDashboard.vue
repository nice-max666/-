<template>
  <div class="dashboard">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1>毕业选题系统 - 教师端</h1>
          <div class="user-info">
            <span>欢迎, {{ user.name }}</span>
            <el-button type="primary" @click="$emit('logout')">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu :default-active="activeMenu" class="el-menu-vertical-demo">
            <el-menu-item index="1" @click="activeMenu = '1'">我的选题</el-menu-item>
            <el-menu-item index="2" @click="activeMenu = '2'">选题申请</el-menu-item>
            <el-menu-item index="3" @click="activeMenu = '3'">添加选题</el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <div v-if="activeMenu === '1'">
            <h3>我的选题列表</h3>
            <el-table :data="myTopics" border>
              <el-table-column prop="topicId" label="ID"></el-table-column>
              <el-table-column prop="title" label="选题名称"></el-table-column>
              <el-table-column prop="category" label="分类"></el-table-column>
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
                  <el-button @click="editTopic(scope.row)" type="primary" size="small">编辑</el-button>
                  <el-button @click="toggleTopicStatus(scope.row)" type="warning" size="small">
                    {{ scope.row.status === 'active' ? '关闭' : '开启' }}
                  </el-button>
                  <el-button @click="deleteTopic(scope.row)" type="danger" size="small">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div v-else-if="activeMenu === '2'">
            <h3>选题申请列表</h3>
            <el-table :data="topicApplications" border>
              <el-table-column prop="selectionId" label="申请ID"></el-table-column>
              <el-table-column prop="studentId" label="学生ID"></el-table-column>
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
              <el-table-column label="操作">
                <template #default="scope">
                  <el-button v-if="scope.row.status === 'pending'" @click="acceptApplication(scope.row)" type="success" size="small">通过</el-button>
                  <el-button v-if="scope.row.status === 'pending'" @click="rejectApplication(scope.row)" type="danger" size="small">拒绝</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div v-else-if="activeMenu === '3'">
            <h3>添加新选题</h3>
            <el-form :model="topicForm" ref="topicFormRef" label-width="100px">
              <el-form-item label="选题名称" prop="title">
                <el-input v-model="topicForm.title" placeholder="请输入选题名称"></el-input>
              </el-form-item>
              <el-form-item label="分类" prop="category">
                <el-input v-model="topicForm.category" placeholder="请输入分类"></el-input>
              </el-form-item>
              <el-form-item label="描述" prop="description">
                <el-input v-model="topicForm.description" type="textarea" placeholder="请输入选题描述"></el-input>
              </el-form-item>
              <el-form-item label="要求" prop="requirements">
                <el-input v-model="topicForm.requirements" type="textarea" placeholder="请输入选题要求"></el-input>
              </el-form-item>
              <el-form-item label="最大人数" prop="maxStudents">
                <el-input v-model="topicForm.maxStudents" type="number" placeholder="请输入最大人数"></el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="submitTopic">提交</el-button>
                <el-button @click="resetForm">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <el-dialog title="编辑选题" v-model="showEditDialog" width="600px">
      <el-form :model="editForm" ref="editFormRef" label-width="100px">
        <el-form-item label="选题名称">
          <el-input v-model="editForm.title"></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="editForm.category"></el-input>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editForm.description" type="textarea"></el-input>
        </el-form-item>
        <el-form-item label="要求">
          <el-input v-model="editForm.requirements" type="textarea"></el-input>
        </el-form-item>
        <el-form-item label="最大人数">
          <el-input v-model="editForm.maxStudents" type="number"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { topicApi, selectionApi } from '../api'

const props = defineProps(['user'])
defineEmits(['logout'])

const activeMenu = ref('1')
const myTopics = ref([])
const topicApplications = ref([])
const topicForm = ref({
  title: '',
  category: '',
  description: '',
  requirements: '',
  maxStudents: 1
})
const showEditDialog = ref(false)
const editForm = ref({
  topicId: null,
  title: '',
  category: '',
  description: '',
  requirements: '',
  maxStudents: 1
})
const topicFormRef = ref(null)
const editFormRef = ref(null)

const getTopicTitle = (topicId) => {
  const topic = myTopics.value.find(t => t.topicId === topicId)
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

const loadMyTopics = async () => {
  const userId = props.user.teacherId || props.user.userId
  try {
    const response = await topicApi.getByTeacherId(userId)
    if (response.data.code === 200) {
      myTopics.value = response.data.data
    }
  } catch (error) {
    console.error('加载选题失败', error)
  }
}

const loadTopicApplications = async () => {
  const userId = props.user.teacherId || props.user.userId
  try {
    const response = await topicApi.getByTeacherId(userId)
    if (response.data.code === 200) {
      const topics = response.data.data
      const allApplications = []
      for (const topic of topics) {
        const apps = await selectionApi.getByTopicId(topic.topicId)
        if (apps.data.code === 200) {
          allApplications.push(...apps.data.data)
        }
      }
      topicApplications.value = allApplications
    }
  } catch (error) {
    console.error('加载申请失败', error)
  }
}

const submitTopic = async () => {
  const userId = props.user.teacherId || props.user.userId
  try {
    const response = await topicApi.create({
      ...topicForm.value,
      teacherId: userId
    })
    if (response.data.code === 200) {
      alert('创建成功')
      resetForm()
      loadMyTopics()
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('创建失败')
  }
}

const resetForm = () => {
  topicForm.value = {
    title: '',
    category: '',
    description: '',
    requirements: '',
    maxStudents: 1
  }
}

const editTopic = (topic) => {
  editForm.value = {
    topicId: topic.topicId,
    title: topic.title,
    category: topic.category,
    description: topic.description,
    requirements: topic.requirements,
    maxStudents: topic.maxStudents
  }
  showEditDialog.value = true
}

const submitEdit = async () => {
  try {
    const response = await topicApi.update(editForm.value.topicId, {
      title: editForm.value.title,
      category: editForm.value.category,
      description: editForm.value.description,
      requirements: editForm.value.requirements,
      maxStudents: editForm.value.maxStudents
    })
    if (response.data.code === 200) {
      alert('修改成功')
      showEditDialog.value = false
      loadMyTopics()
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('修改失败')
  }
}

const toggleTopicStatus = async (topic) => {
  const newStatus = topic.status === 'active' ? 'closed' : 'active'
  try {
    const response = await topicApi.updateStatus(topic.topicId, newStatus)
    if (response.data.code === 200) {
      topic.status = newStatus
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('操作失败')
  }
}

const deleteTopic = async (topic) => {
  if (!confirm('确定要删除这个选题吗？')) return
  try {
    const response = await topicApi.delete(topic.topicId)
    if (response.data.code === 200) {
      alert('删除成功')
      loadMyTopics()
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('删除失败')
  }
}

const acceptApplication = async (application) => {
  try {
    const response = await selectionApi.accept(application.selectionId)
    if (response.data.code === 200) {
      application.status = 'accepted'
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('操作失败')
  }
}

const rejectApplication = async (application) => {
  try {
    const response = await selectionApi.reject(application.selectionId)
    if (response.data.code === 200) {
      application.status = 'rejected'
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('操作失败')
  }
}

onMounted(() => {
  loadMyTopics()
  loadTopicApplications()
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