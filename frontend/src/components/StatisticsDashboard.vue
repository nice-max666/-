<template>
  <div class="statistics-dashboard">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1>数据统计分析</h1>
          <div class="user-info">
            <span>欢迎, {{ user.name }}</span>
            <el-button type="primary" @click="$emit('logout')">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu :default-active="activeMenu" class="el-menu-vertical-demo">
            <el-menu-item index="1" @click="activeMenu = '1'; handleMenuChange()">数据概览</el-menu-item>
            <el-menu-item index="2" @click="activeMenu = '2'; handleMenuChange()">分类统计</el-menu-item>
            <el-menu-item index="3" @click="activeMenu = '3'; handleMenuChange()">教师工作量</el-menu-item>
            <el-menu-item index="4" @click="activeMenu = '4'; handleMenuChange()">月度趋势</el-menu-item>
            <el-menu-item index="0" @click="$emit('goBack')">返回主页</el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <div v-if="activeMenu === '1'">
            <h3>数据概览</h3>
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-value">{{ statistics.totalStudents || 0 }}</div>
                  <div class="stat-label">学生总数</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-value">{{ statistics.totalTeachers || 0 }}</div>
                  <div class="stat-label">教师总数</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-value">{{ statistics.totalTopics || 0 }}</div>
                  <div class="stat-label">选题总数</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-value">{{ statistics.totalSelections || 0 }}</div>
                  <div class="stat-label">申请总数</div>
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px;">
              <el-col :span="6">
                <el-card class="stat-card success">
                  <div class="stat-value">{{ statistics.approvedSelections || 0 }}</div>
                  <div class="stat-label">已通过申请</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card warning">
                  <div class="stat-value">{{ statistics.pendingSelections || 0 }}</div>
                  <div class="stat-label">待审核申请</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-value">{{ statistics.activeTopics || 0 }}</div>
                  <div class="stat-label">可申请选题</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card success">
                  <div class="stat-value">{{ statistics.approvalRate || 0 }}%</div>
                  <div class="stat-label">通过率</div>
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px;">
              <el-col :span="12">
                <el-card>
                  <div ref="pieChartRef" style="width: 100%; height: 300px;"></div>
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card>
                  <div ref="barChartRef" style="width: 100%; height: 300px;"></div>
                </el-card>
              </el-col>
            </el-row>
          </div>

          <div v-else-if="activeMenu === '2'">
            <h3>选题分类统计</h3>
            <el-card>
              <div ref="categoryChartRef" style="width: 100%; height: 400px;"></div>
            </el-card>
          </div>

          <div v-else-if="activeMenu === '3'">
            <h3>教师工作量统计</h3>
            <el-table :data="teacherWorkload" border style="margin-top: 20px;">
              <el-table-column prop="teacherId" label="工号"></el-table-column>
              <el-table-column prop="teacherName" label="姓名"></el-table-column>
              <el-table-column prop="topicCount" label="选题数量"></el-table-column>
              <el-table-column prop="studentCount" label="指导学生数"></el-table-column>
            </el-table>
            <el-card style="margin-top: 20px;">
              <div ref="workloadChartRef" style="width: 100%; height: 400px;"></div>
            </el-card>
          </div>

          <div v-else-if="activeMenu === '4'">
            <h3>月度申请趋势</h3>
            <el-card>
              <div ref="trendChartRef" style="width: 100%; height: 400px;"></div>
            </el-card>
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { statisticsApi } from '../api'

const props = defineProps(['user'])
defineEmits(['logout', 'goBack'])

const activeMenu = ref('1')
const statistics = ref({})
const teacherWorkload = ref([])
const categoryData = ref([])
const trendData = ref([])

const pieChartRef = ref(null)
const barChartRef = ref(null)
const categoryChartRef = ref(null)
const workloadChartRef = ref(null)
const trendChartRef = ref(null)

let pieChart = null
let barChart = null
let categoryChart = null
let workloadChart = null
let trendChart = null

const loadDashboard = async () => {
  try {
    const response = await statisticsApi.getDashboard()
    if (response.data.code === 200) {
      statistics.value = response.data.data
    }
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

const loadCategoryStatistics = async () => {
  try {
    const response = await statisticsApi.getCategoryStatistics()
    if (response.data.code === 200) {
      categoryData.value = response.data.data
      await nextTick()
      initCategoryChart()
    }
  } catch (error) {
    console.error('加载分类统计失败', error)
  }
}

const loadTeacherWorkload = async () => {
  try {
    const response = await statisticsApi.getTeacherWorkload()
    if (response.data.code === 200) {
      teacherWorkload.value = response.data.data
      await nextTick()
      initWorkloadChart()
    }
  } catch (error) {
    console.error('加载工作量统计失败', error)
  }
}

const loadTrendData = async () => {
  try {
    const response = await statisticsApi.getMonthlyTrend()
    if (response.data.code === 200) {
      trendData.value = response.data.data
    }
  } catch (error) {
    console.error('加载趋势数据失败', error)
  }
}

const initPieChart = () => {
  if (!pieChartRef.value) return
  pieChart = echarts.init(pieChartRef.value)
  const option = {
    title: { text: '申请状态分布', left: 'center' },
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: [
        { value: statistics.value.approvedSelections || 0, name: '已通过' },
        { value: statistics.value.pendingSelections || 0, name: '待审核' },
        { value: (statistics.value.totalSelections || 0) - (statistics.value.approvedSelections || 0) - (statistics.value.pendingSelections || 0), name: '已拒绝' }
      ]
    }]
  }
  pieChart.setOption(option)
}

const initBarChart = () => {
  if (!barChartRef.value) return
  barChart = echarts.init(barChartRef.value)
  const option = {
    title: { text: '核心数据统计', left: 'center' },
    tooltip: {},
    xAxis: { type: 'category', data: ['学生', '教师', '选题', '申请'] },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: [
        statistics.value.totalStudents || 0,
        statistics.value.totalTeachers || 0,
        statistics.value.totalTopics || 0,
        statistics.value.totalSelections || 0
      ],
      itemStyle: { color: '#409eff' }
    }]
  }
  barChart.setOption(option)
}

const initCategoryChart = () => {
  if (!categoryChartRef.value || !categoryData.value.length) return
  categoryChart = echarts.init(categoryChartRef.value)
  const categories = categoryData.value.map(item => item.category)
  const counts = categoryData.value.map(item => item.count)
  const option = {
    title: { text: '选题分类分布', left: 'center' },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: categories, axisLabel: { rotate: 30 } },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: counts,
      itemStyle: {
        color: function(params) {
          const colors = ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4']
          return colors[params.dataIndex % colors.length]
        }
      }
    }]
  }
  categoryChart.setOption(option)
}

const initWorkloadChart = () => {
  if (!workloadChartRef.value || !teacherWorkload.value.length) return
  workloadChart = echarts.init(workloadChartRef.value)
  const teachers = teacherWorkload.value.map(item => item.teacherName)
  const topicCounts = teacherWorkload.value.map(item => item.topicCount)
  const studentCounts = teacherWorkload.value.map(item => item.studentCount)
  const option = {
    title: { text: '教师工作量对比', left: 'center' },
    tooltip: { trigger: 'axis' },
    legend: { data: ['选题数量', '指导学生数'], bottom: 0 },
    xAxis: { type: 'category', data: teachers },
    yAxis: { type: 'value' },
    series: [
      { name: '选题数量', type: 'bar', data: topicCounts, itemStyle: { color: '#409eff' } },
      { name: '指导学生数', type: 'bar', data: studentCounts, itemStyle: { color: '#67c23a' } }
    ]
  }
  workloadChart.setOption(option)
}

const initTrendChart = () => {
  if (!trendChartRef.value || !trendData.value.length) return
  trendChart = echarts.init(trendChartRef.value)
  const months = trendData.value.map(item => item.month)
  const totals = trendData.value.map(item => item.total || 0)
  const accepted = trendData.value.map(item => item.accepted || 0)
  const pending = trendData.value.map(item => item.pending || 0)
  const option = {
    title: { text: '月度申请趋势', left: 'center' },
    tooltip: { trigger: 'axis' },
    legend: { data: ['总申请', '已通过', '待审核'], bottom: 0 },
    xAxis: { type: 'category', data: months },
    yAxis: { type: 'value' },
    series: [
      { name: '总申请', type: 'line', data: totals, itemStyle: { color: '#409eff' } },
      { name: '已通过', type: 'line', data: accepted, itemStyle: { color: '#67c23a' } },
      { name: '待审核', type: 'line', data: pending, itemStyle: { color: '#e6a23c' } }
    ]
  }
  trendChart.setOption(option)
}

onMounted(async () => {
  await loadDashboard()
  await loadCategoryStatistics()
  await loadTeacherWorkload()
  await loadTrendData()
  await nextTick()
  initPieChart()
  initBarChart()
})

const handleMenuChange = async () => {
  await nextTick()
  if (activeMenu.value === '1') {
    initPieChart()
    initBarChart()
  } else if (activeMenu.value === '2') {
    initCategoryChart()
  } else if (activeMenu.value === '3') {
    initWorkloadChart()
  } else if (activeMenu.value === '4') {
    initTrendChart()
  }
}
</script>

<style scoped>
.statistics-dashboard {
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

.stat-card {
  text-align: center;
  padding: 20px 0;
}

.stat-card.success .stat-value {
  color: #67c23a;
}

.stat-card.warning .stat-value {
  color: #e6a23c;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 10px;
}
</style>