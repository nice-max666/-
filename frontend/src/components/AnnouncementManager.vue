<template>
  <div class="announcement-manager">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1>公告管理</h1>
          <div class="user-info">
            <span>欢迎, {{ user.name }}</span>
            <el-button type="primary" @click="$emit('logout')">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu :default-active="activeMenu" class="el-menu-vertical-demo">
            <el-menu-item index="1" @click="activeMenu = '1'">查看公告</el-menu-item>
            <el-menu-item index="2" @click="activeMenu = '2'" v-if="user.userId === 'admin'">发布公告</el-menu-item>
            <el-menu-item index="0" @click="$emit('goBack')">返回主页</el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <div v-if="activeMenu === '1'">
            <h3>系统公告</h3>
            <div class="announcement-list">
              <el-card v-for="announcement in announcements" :key="announcement.announcementId" class="announcement-card">
                <div class="announcement-header">
                  <div class="title-row">
                    <el-tag v-if="announcement.top" type="danger" size="small" effect="dark">置顶</el-tag>
                    <el-tag v-if="announcement.essential" type="warning" size="small">重要</el-tag>
                    <span class="announcement-title">{{ announcement.title }}</span>
                  </div>
                  <div class="announcement-meta">
                    <span>{{ announcement.publisherName }}</span>
                    <span>{{ formatTime(announcement.createdAt) }}</span>
                  </div>
                </div>
                <div class="announcement-content">{{ announcement.content }}</div>
                <div class="announcement-actions" v-if="user.userId === 'admin'">
                  <el-button size="small" type="text" @click="editAnnouncement(announcement)">编辑</el-button>
                  <el-button size="small" type="text" @click="deleteAnnouncement(announcement.announcementId)">删除</el-button>
                </div>
              </el-card>
            </div>
            <el-empty v-if="announcements.length === 0" description="暂无公告"></el-empty>
          </div>

          <div v-else-if="activeMenu === '2'">
            <h3>{{ isEditing ? '编辑公告' : '发布公告' }}</h3>
            <el-form :model="form" label-width="100px" style="max-width: 600px;">
              <el-form-item label="公告标题">
                <el-input v-model="form.title" placeholder="请输入公告标题"></el-input>
              </el-form-item>
              <el-form-item label="公告内容">
                <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入公告内容"></el-input>
              </el-form-item>
              <el-form-item label="置顶">
                <el-switch v-model="form.top"></el-switch>
              </el-form-item>
              <el-form-item label="重要">
                <el-switch v-model="form.essential"></el-switch>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="submitAnnouncement">{{ isEditing ? '保存修改' : '发布公告' }}</el-button>
                <el-button @click="resetForm">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { announcementApi } from '../api'
import { ElMessage } from 'element-plus'

const props = defineProps(['user'])
defineEmits(['logout', 'goBack'])

const activeMenu = ref('1')
const announcements = ref([])
const isEditing = ref(false)
const form = ref({
  title: '',
  content: '',
  top: false,
  essential: false
})
const editingId = ref(null)

const loadAnnouncements = async () => {
  try {
    const response = await announcementApi.getAll()
    if (response.data.code === 200) {
      announcements.value = response.data.data
    }
  } catch (error) {
    console.error('加载公告失败', error)
  }
}

const submitAnnouncement = async () => {
  if (!form.value.title || !form.value.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  try {
    const data = {
      ...form.value,
      publisherId: props.user.userId || 'admin',
      publisherName: props.user.name || '管理员'
    }
    let response
    if (isEditing.value) {
      response = await announcementApi.update(editingId.value, data)
    } else {
      response = await announcementApi.create(data)
    }
    if (response.data.code === 200) {
      ElMessage.success(isEditing.value ? '修改成功' : '发布成功')
      await loadAnnouncements()
      resetForm()
      activeMenu.value = '1'
    }
  } catch (error) {
    console.error('提交公告失败', error)
  }
}

const editAnnouncement = (announcement) => {
  isEditing.value = true
  editingId.value = announcement.announcementId
  form.value = {
    title: announcement.title,
    content: announcement.content,
    top: announcement.top,
    essential: announcement.essential
  }
  activeMenu.value = '2'
}

const deleteAnnouncement = async (id) => {
  try {
    const response = await announcementApi.delete(id)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      await loadAnnouncements()
    }
  } catch (error) {
    console.error('删除公告失败', error)
  }
}

const resetForm = () => {
  form.value = {
    title: '',
    content: '',
    top: false,
    essential: false
  }
  isEditing.value = false
  editingId.value = null
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString()
}

onMounted(async () => {
  await loadAnnouncements()
})
</script>

<style scoped>
.announcement-manager {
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

.announcement-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.announcement-card {
  cursor: pointer;
  transition: all 0.3s;
}

.announcement-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.announcement-header {
  margin-bottom: 15px;
}

.title-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.announcement-title {
  font-size: 18px;
  font-weight: bold;
}

.announcement-meta {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 12px;
}

.announcement-content {
  color: #606266;
  line-height: 1.8;
  white-space: pre-wrap;
}

.announcement-actions {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #eee;
  display: flex;
  gap: 15px;
}
</style>