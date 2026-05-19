<template>
  <div class="notification-center">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1>消息中心</h1>
          <div class="header-actions">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0">
              <el-button @click="markAllAsRead">全部标为已读</el-button>
            </el-badge>
            <span class="user-name">欢迎, {{ user.name }}</span>
            <el-button type="primary" @click="$emit('logout')">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu :default-active="activeMenu" class="el-menu-vertical-demo">
            <el-menu-item index="1" @click="activeMenu = '1'">
              <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="badge-item">全部消息</el-badge>
            </el-menu-item>
            <el-menu-item index="2" @click="activeMenu = '2'">未读消息</el-menu-item>
            <el-menu-item index="0" @click="$emit('goBack')">返回主页</el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <div v-if="activeMenu === '1' || activeMenu === '2'">
            <h3>{{ activeMenu === '1' ? '全部消息' : '未读消息' }}</h3>
            <el-card v-for="notification in displayedNotifications" :key="notification.notificationId"
                     :class="{ 'unread': !notification.read }" class="notification-card" @click="handleNotificationClick(notification)">
              <div class="notification-header">
                <span class="notification-title">{{ notification.title }}</span>
                <el-tag v-if="!notification.read" size="small" type="danger">未读</el-tag>
                <el-tag v-else size="small" type="info">已读</el-tag>
              </div>
              <div class="notification-content">{{ notification.content }}</div>
              <div class="notification-footer">
                <span class="notification-time">{{ formatTime(notification.createdAt) }}</span>
                <div class="notification-actions">
                  <el-button v-if="!notification.read" size="small" type="text" @click.stop="markAsRead(notification.notificationId)">标为已读</el-button>
                  <el-button size="small" type="text" @click.stop="deleteNotification(notification.notificationId)">删除</el-button>
                </div>
              </div>
            </el-card>
            <el-empty v-if="displayedNotifications.length === 0" :description="activeMenu === '1' ? '暂无消息' : '没有未读消息'"></el-empty>
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { notificationApi } from '../api'
import { ElMessage } from 'element-plus'

const props = defineProps(['user'])
defineEmits(['logout', 'goBack'])

const activeMenu = ref('1')
const notifications = ref([])
const unreadNotifications = ref([])
const unreadCount = ref(0)

const displayedNotifications = computed(() => {
  return activeMenu.value === '1' ? notifications.value : unreadNotifications.value
})

const loadNotifications = async () => {
  try {
    const userId = props.user.studentId || props.user.teacherId
    const userType = props.user.studentId ? 'student' : 'teacher'
    const response = await notificationApi.getNotifications(userId, userType)
    if (response.data.code === 200) {
      notifications.value = response.data.data
    }
  } catch (error) {
    console.error('加载消息失败', error)
  }
}

const loadUnreadNotifications = async () => {
  try {
    const userId = props.user.studentId || props.user.teacherId
    const userType = props.user.studentId ? 'student' : 'teacher'
    const response = await notificationApi.getUnreadNotifications(userId, userType)
    if (response.data.code === 200) {
      unreadNotifications.value = response.data.data
    }
  } catch (error) {
    console.error('加载未读消息失败', error)
  }
}

const loadUnreadCount = async () => {
  try {
    const userId = props.user.studentId || props.user.teacherId
    const userType = props.user.studentId ? 'student' : 'teacher'
    const response = await notificationApi.getUnreadCount(userId, userType)
    if (response.data.code === 200) {
      unreadCount.value = response.data.data
    }
  } catch (error) {
    console.error('加载未读数失败', error)
  }
}

const markAsRead = async (notificationId) => {
  try {
    const response = await notificationApi.markAsRead(notificationId)
    if (response.data.code === 200) {
      ElMessage.success('已标记为已读')
      await loadNotifications()
      await loadUnreadNotifications()
      await loadUnreadCount()
    }
  } catch (error) {
    console.error('标记已读失败', error)
  }
}

const markAllAsRead = async () => {
  try {
    const userId = props.user.studentId || props.user.teacherId
    const userType = props.user.studentId ? 'student' : 'teacher'
    const response = await notificationApi.markAllAsRead(userId, userType)
    if (response.data.code === 200) {
      ElMessage.success('已全部标记为已读')
      await loadNotifications()
      await loadUnreadNotifications()
      await loadUnreadCount()
    }
  } catch (error) {
    console.error('标记全部已读失败', error)
  }
}

const deleteNotification = async (notificationId) => {
  try {
    const response = await notificationApi.delete(notificationId)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      await loadNotifications()
      await loadUnreadNotifications()
      await loadUnreadCount()
    }
  } catch (error) {
    console.error('删除消息失败', error)
  }
}

const handleNotificationClick = async (notification) => {
  if (!notification.read) {
    await markAsRead(notification.notificationId)
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString()
}

onMounted(async () => {
  await loadNotifications()
  await loadUnreadNotifications()
  await loadUnreadCount()
})
</script>

<style scoped>
.notification-center {
  min-height: 100vh;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

.notification-card {
  margin-bottom: 15px;
  cursor: pointer;
  transition: all 0.3s;
}

.notification-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.notification-card.unread {
  border-left: 4px solid #409eff;
  background-color: #f0f9ff;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.notification-title {
  font-size: 16px;
  font-weight: bold;
}

.notification-content {
  color: #606266;
  margin-bottom: 10px;
  line-height: 1.6;
}

.notification-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notification-time {
  color: #909399;
  font-size: 12px;
}

.notification-actions {
  display: flex;
  gap: 10px;
}

.badge-item {
  line-height: 20px;
}
</style>