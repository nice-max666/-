<template>
  <div class="topic-similarity-check">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1>选题查重检测</h1>
          <div class="user-info">
            <span>欢迎, {{ user.name }}</span>
            <el-button type="primary" @click="$emit('logout')">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu :default-active="activeMenu" class="el-menu-vertical-demo">
            <el-menu-item index="1" @click="activeMenu = '1'">新建选题查重</el-menu-item>
            <el-menu-item index="2" @click="activeMenu = '2'">已有选题查重</el-menu-item>
            <el-menu-item index="0" @click="$emit('goBack')">返回主页</el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <div v-if="activeMenu === '1'">
            <h3>新建选题查重</h3>
            <el-card>
              <el-form :model="form" label-width="120px" style="max-width: 800px;">
                <el-form-item label="选题名称" required>
                  <el-input v-model="form.title" placeholder="请输入选题名称" @blur="checkSimilarity"></el-input>
                </el-form-item>
                <el-form-item label="选题描述">
                  <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入选题描述" @blur="checkSimilarity"></el-input>
                </el-form-item>
                <el-form-item label="选题要求">
                  <el-input v-model="form.requirements" type="textarea" :rows="4" placeholder="请输入选题要求" @blur="checkSimilarity"></el-input>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="checkSimilarity">检测相似度</el-button>
                  <el-button @click="resetForm">重置</el-button>
                </el-form-item>
              </el-form>
            </el-card>

            <el-card v-if="checkResult" style="margin-top: 20px;">
              <template #header>
                <div class="card-header">
                  <span>查重结果</span>
                  <el-tag :type="checkResult.isDuplicate ? 'danger' : 'success'" size="large">
                    {{ checkResult.isDuplicate ? '疑似重复' : '可以提交' }}
                  </el-tag>
                </div>
              </template>
              <div class="result-summary">
                <div class="similarity-value">
                  <span class="label">最高相似度：</span>
                  <span class="value" :class="{ 'high': checkResult.maxSimilarity >= 0.5, 'medium': checkResult.maxSimilarity >= 0.3 && checkResult.maxSimilarity < 0.5, 'low': checkResult.maxSimilarity < 0.3 }">
                    {{ (checkResult.maxSimilarity * 100).toFixed(1) }}%
                  </span>
                </div>
              </div>

              <el-divider>相似选题列表</el-divider>

              <el-table :data="checkResult.similarTopics" border stripe>
                <el-table-column prop="topicId" label="选题ID" width="100"></el-table-column>
                <el-table-column prop="title" label="选题名称" min-width="200"></el-table-column>
                <el-table-column label="相似度" width="120">
                  <template #default="scope">
                    <el-tag :type="getSimilarityType(scope.row.similarity)">
                      {{ (scope.row.similarity * 100).toFixed(1) }}%
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </div>

          <div v-else-if="activeMenu === '2'">
            <h3>已有选题查重</h3>
            <el-form :inline="true" style="margin-bottom: 20px;">
              <el-form-item label="选择选题">
                <el-select v-model="selectedTopicId" placeholder="请选择选题" style="width: 300px;" @change="loadTopicsIfNeeded">
                  <el-option v-for="topic in allTopics" :key="topic.topicId" :label="topic.title" :value="topic.topicId"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="相似度阈值">
                <el-input-number v-model="threshold" :min="0.1" :max="0.9" :step="0.1"></el-input-number>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="findSimilarTopics">查找相似选题</el-button>
              </el-form-item>
            </el-form>

            <el-card v-if="similarTopics.length > 0">
              <template #header>
                <span>相似选题列表（阈值：{{ (threshold * 100).toFixed(0) }}%）</span>
              </template>
              <el-table :data="similarTopics" border stripe>
                <el-table-column prop="topicId" label="选题ID" width="100"></el-table-column>
                <el-table-column prop="title" label="选题名称" min-width="200"></el-table-column>
                <el-table-column prop="teacherId" label="教师ID" width="120"></el-table-column>
                <el-table-column label="相似度" width="120">
                  <template #default="scope">
                    <el-tag :type="getSimilarityType(scope.row.similarity)">
                      {{ (scope.row.similarity * 100).toFixed(1) }}%
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
            <el-empty v-else-if="hasSearched" description="未找到相似选题"></el-empty>
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { similarityApi, topicApi } from '../api'
import { ElMessage } from 'element-plus'

const props = defineProps(['user'])
defineEmits(['logout', 'goBack'])

const activeMenu = ref('1')
const form = ref({
  title: '',
  description: '',
  requirements: ''
})
const checkResult = ref(null)
const allTopics = ref([])
const selectedTopicId = ref(null)
const threshold = ref(0.5)
const similarTopics = ref([])
const hasSearched = ref(false)

const loadAllTopics = async () => {
  try {
    const response = await topicApi.getAll()
    if (response.data.code === 200) {
      allTopics.value = response.data.data
    }
  } catch (error) {
    console.error('加载选题列表失败', error)
  }
}

const checkSimilarity = async () => {
  if (!form.value.title) {
    return
  }
  try {
    const response = await similarityApi.check(form.value.title, form.value.description, form.value.requirements)
    if (response.data.code === 200) {
      checkResult.value = response.data.data
      ElMessage.info('查重完成')
    }
  } catch (error) {
    console.error('查重失败', error)
  }
}

const findSimilarTopics = async () => {
  if (!selectedTopicId.value) {
    ElMessage.warning('请选择选题')
    return
  }
  try {
    const response = await similarityApi.findSimilar(selectedTopicId.value, threshold.value)
    if (response.data.code === 200) {
      similarTopics.value = response.data.data
      hasSearched.value = true
      ElMessage.info(`找到 ${similarTopics.value.length} 个相似选题`)
    }
  } catch (error) {
    console.error('查找相似选题失败', error)
  }
}

const loadTopicsIfNeeded = async () => {
  if (allTopics.value.length === 0) {
    await loadAllTopics()
  }
}

const getSimilarityType = (similarity) => {
  if (similarity >= 0.7) return 'danger'
  if (similarity >= 0.5) return 'warning'
  if (similarity >= 0.3) return 'info'
  return 'success'
}

const resetForm = () => {
  form.value = {
    title: '',
    description: '',
    requirements: ''
  }
  checkResult.value = null
}

onMounted(async () => {
  await loadAllTopics()
})
</script>

<style scoped>
.topic-similarity-check {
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.result-summary {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
}

.similarity-value .label {
  font-size: 16px;
  color: #606266;
}

.similarity-value .value {
  font-size: 24px;
  font-weight: bold;
}

.similarity-value .value.high {
  color: #f56c6c;
}

.similarity-value .value.medium {
  color: #e6a23c;
}

.similarity-value .value.low {
  color: #67c23a;
}
</style>