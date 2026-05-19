<template>
  <div id="app">
    <Login v-if="!isLoggedIn" @login="handleLogin" />
    <component v-else :is="currentComponent" :user="user" @logout="handleLogout" @goBack="goBack" @goToPage="handleGoToPage" />
  </div>
</template>

<script setup>
import { ref, onMounted, shallowRef } from 'vue'
import Login from './components/Login.vue'
import StudentDashboard from './components/StudentDashboard.vue'
import TeacherDashboard from './components/TeacherDashboard.vue'
import AdminDashboard from './components/AdminDashboard.vue'
import StatisticsDashboard from './components/StatisticsDashboard.vue'
import NotificationCenter from './components/NotificationCenter.vue'
import AnnouncementManager from './components/AnnouncementManager.vue'
import TopicSimilarityCheck from './components/TopicSimilarityCheck.vue'

const isLoggedIn = ref(false)
const user = ref(null)
const userType = ref('')
const currentView = ref('main')

const componentMap = {
  student: StudentDashboard,
  teacher: TeacherDashboard,
  admin: AdminDashboard,
  statistics: StatisticsDashboard,
  notification: NotificationCenter,
  announcement: AnnouncementManager,
  similarity: TopicSimilarityCheck
}

const currentComponent = shallowRef(componentMap[userType.value])

const handleLogin = (data) => {
  user.value = data.user
  userType.value = data.userType
  isLoggedIn.value = true
  currentView.value = 'main'
  currentComponent.value = componentMap[data.userType]
  localStorage.setItem('user', JSON.stringify(data.user))
  localStorage.setItem('userType', data.userType)
}

const handleLogout = () => {
  isLoggedIn.value = false
  user.value = null
  userType.value = ''
  currentView.value = 'main'
  localStorage.removeItem('user')
  localStorage.removeItem('userType')
}

const goBack = () => {
  currentView.value = 'main'
  currentComponent.value = componentMap[userType.value]
}

const handleGoToPage = (pageName) => {
  currentView.value = pageName
  currentComponent.value = componentMap[pageName] || componentMap[userType.value]
}

const switchView = (viewName) => {
  currentView.value = viewName
  currentComponent.value = componentMap[viewName] || componentMap[userType.value]
}

onMounted(() => {
  const savedUser = localStorage.getItem('user')
  const savedUserType = localStorage.getItem('userType')
  if (savedUser && savedUserType) {
    user.value = JSON.parse(savedUser)
    userType.value = savedUserType
    isLoggedIn.value = true
    currentComponent.value = componentMap[savedUserType]
  }
})

defineExpose({ switchView })
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

#app {
  min-height: 100vh;
}
</style>