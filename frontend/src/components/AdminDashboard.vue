<template>
  <div class="dashboard">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1>毕业选题系统 - 管理员端</h1>
          <div class="user-info">
            <span>欢迎, {{ user.name }}</span>
            <el-button type="primary" @click="$emit('logout')">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu :default-active="activeMenu" class="el-menu-vertical-demo">
            <el-menu-item index="1" @click="activeMenu = '1'">学生管理</el-menu-item>
            <el-menu-item index="2" @click="activeMenu = '2'">教师管理</el-menu-item>
            <el-menu-item index="3" @click="activeMenu = '3'">选题管理</el-menu-item>
            <el-menu-item index="4" @click="activeMenu = '4'">数据统计</el-menu-item>
            <el-menu-item index="5" @click="goToPage('statistics')">图表分析</el-menu-item>
            <el-menu-item index="6" @click="goToPage('notification')">消息中心</el-menu-item>
            <el-menu-item index="7" @click="goToPage('announcement')">公告管理</el-menu-item>
            <el-menu-item index="8" @click="goToPage('similarity')">选题查重</el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <div v-if="activeMenu === '1'">
            <div class="toolbar">
              <el-input v-model="searchStudent" placeholder="搜索学生" style="width: 250px; margin-right: 20px;"></el-input>
              <el-button type="primary" @click="showAddStudentDialog = true">添加学生</el-button>
            </div>
            <el-table :data="filteredStudents" border>
              <el-table-column prop="studentId" label="学号"></el-table-column>
              <el-table-column prop="name" label="姓名"></el-table-column>
              <el-table-column prop="major" label="专业"></el-table-column>
              <el-table-column prop="className" label="班级"></el-table-column>
              <el-table-column prop="email" label="邮箱"></el-table-column>
              <el-table-column prop="phone" label="电话"></el-table-column>
              <el-table-column label="操作">
                <template #default="scope">
                  <el-button @click="editStudent(scope.row)" type="primary" size="small">编辑</el-button>
                  <el-button @click="deleteStudent(scope.row)" type="danger" size="small">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div v-else-if="activeMenu === '2'">
            <div class="toolbar">
              <el-input v-model="searchTeacher" placeholder="搜索教师" style="width: 250px; margin-right: 20px;"></el-input>
              <el-button type="primary" @click="showAddTeacherDialog = true">添加教师</el-button>
            </div>
            <el-table :data="filteredTeachers" border>
              <el-table-column prop="teacherId" label="工号"></el-table-column>
              <el-table-column prop="name" label="姓名"></el-table-column>
              <el-table-column prop="title" label="职称"></el-table-column>
              <el-table-column prop="department" label="院系"></el-table-column>
              <el-table-column prop="email" label="邮箱"></el-table-column>
              <el-table-column prop="phone" label="电话"></el-table-column>
              <el-table-column label="操作">
                <template #default="scope">
                  <el-button @click="editTeacher(scope.row)" type="primary" size="small">编辑</el-button>
                  <el-button @click="deleteTeacher(scope.row)" type="danger" size="small">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div v-else-if="activeMenu === '3'">
            <div class="toolbar">
              <el-input v-model="searchTopic" placeholder="搜索选题" style="width: 250px; margin-right: 20px;"></el-input>
            </div>
            <el-table :data="filteredTopics" border>
              <el-table-column prop="topicId" label="ID"></el-table-column>
              <el-table-column prop="title" label="选题名称"></el-table-column>
              <el-table-column prop="teacherId" label="教师ID"></el-table-column>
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
                  <el-button @click="toggleTopicStatus(scope.row)" type="warning" size="small">
                    {{ scope.row.status === 'active' ? '关闭' : '开启' }}
                  </el-button>
                  <el-button @click="deleteTopic(scope.row)" type="danger" size="small">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div v-else-if="activeMenu === '4'">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-icon students"></div>
                  <div class="stat-info">
                    <div class="stat-value">{{ studentCount }}</div>
                    <div class="stat-label">学生总数</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-icon teachers"></div>
                  <div class="stat-info">
                    <div class="stat-value">{{ teacherCount }}</div>
                    <div class="stat-label">教师总数</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-icon topics"></div>
                  <div class="stat-info">
                    <div class="stat-value">{{ topicCount }}</div>
                    <div class="stat-label">选题总数</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-icon applications"></div>
                  <div class="stat-info">
                    <div class="stat-value">{{ applicationCount }}</div>
                    <div class="stat-label">申请总数</div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
            <h3 style="margin-top: 30px;">申请状态统计</h3>
            <el-table :data="statusStats" border>
              <el-table-column prop="status" label="状态"></el-table-column>
              <el-table-column prop="count" label="数量"></el-table-column>
              <el-table-column prop="percentage" label="占比"></el-table-column>
            </el-table>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <el-dialog title="添加学生" v-model="showAddStudentDialog" width="500px">
      <el-form :model="studentForm" label-width="100px">
        <el-form-item label="学号" prop="studentId">
          <el-input v-model="studentForm.studentId"></el-input>
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="studentForm.name"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="studentForm.password" type="password"></el-input>
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-input v-model="studentForm.major"></el-input>
        </el-form-item>
        <el-form-item label="班级" prop="className">
          <el-input v-model="studentForm.className"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="studentForm.email"></el-input>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="studentForm.phone"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddStudentDialog = false">取消</el-button>
        <el-button type="primary" @click="submitStudent">确认添加</el-button>
      </template>
    </el-dialog>

    <el-dialog title="添加教师" v-model="showAddTeacherDialog" width="500px">
      <el-form :model="teacherForm" label-width="100px">
        <el-form-item label="工号" prop="teacherId">
          <el-input v-model="teacherForm.teacherId"></el-input>
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="teacherForm.name"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="teacherForm.password" type="password"></el-input>
        </el-form-item>
        <el-form-item label="职称" prop="title">
          <el-input v-model="teacherForm.title"></el-input>
        </el-form-item>
        <el-form-item label="院系" prop="department">
          <el-input v-model="teacherForm.department"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="teacherForm.email"></el-input>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="teacherForm.phone"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddTeacherDialog = false">取消</el-button>
        <el-button type="primary" @click="submitTeacher">确认添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { studentApi, teacherApi, topicApi, selectionApi } from '../api'

const props = defineProps(['user'])
const emit = defineEmits(['logout', 'goToPage'])

const activeMenu = ref('1')
const searchStudent = ref('')
const searchTeacher = ref('')
const searchTopic = ref('')
const students = ref([])
const teachers = ref([])
const topics = ref([])
const selections = ref([])

const showAddStudentDialog = ref(false)
const showAddTeacherDialog = ref(false)

const goToPage = (page) => {
  emit('goToPage', page)
}

const studentForm = ref({
  studentId: '',
  name: '',
  password: '123456',
  major: '',
  className: '',
  email: '',
  phone: ''
})

const teacherForm = ref({
  teacherId: '',
  name: '',
  password: '123456',
  title: '',
  department: '',
  email: '',
  phone: ''
})

const filteredStudents = computed(() => {
  return students.value.filter(s => 
    s.name.toLowerCase().includes(searchStudent.value.toLowerCase()) ||
    s.studentId.toLowerCase().includes(searchStudent.value.toLowerCase())
  )
})

const filteredTeachers = computed(() => {
  return teachers.value.filter(t => 
    t.name.toLowerCase().includes(searchTeacher.value.toLowerCase()) ||
    t.teacherId.toLowerCase().includes(searchTeacher.value.toLowerCase())
  )
})

const filteredTopics = computed(() => {
  return topics.value.filter(t => 
    t.title.toLowerCase().includes(searchTopic.value.toLowerCase())
  )
})

const studentCount = computed(() => students.value.length)
const teacherCount = computed(() => teachers.value.length)
const topicCount = computed(() => topics.value.length)
const applicationCount = computed(() => selections.value.length)

const statusStats = computed(() => {
  const stats = { pending: 0, accepted: 0, rejected: 0 }
  selections.value.forEach(s => {
    stats[s.status] = (stats[s.status] || 0) + 1
  })
  const total = selections.value.length || 1
  return [
    { status: '待审核', count: stats.pending, percentage: `${((stats.pending / total) * 100).toFixed(1)}%` },
    { status: '已通过', count: stats.accepted, percentage: `${((stats.accepted / total) * 100).toFixed(1)}%` },
    { status: '已拒绝', count: stats.rejected, percentage: `${((stats.rejected / total) * 100).toFixed(1)}%` }
  ]
})

const loadStudents = async () => {
  try {
    const response = await studentApi.getAll()
    if (response.data.code === 200) {
      students.value = response.data.data
    }
  } catch (error) {
    console.error('加载学生失败', error)
  }
}

const loadTeachers = async () => {
  try {
    const response = await teacherApi.getAll()
    if (response.data.code === 200) {
      teachers.value = response.data.data
    }
  } catch (error) {
    console.error('加载教师失败', error)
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

const loadSelections = async () => {
  try {
    const response = await selectionApi.getAll()
    if (response.data.code === 200) {
      selections.value = response.data.data
    }
  } catch (error) {
    console.error('加载申请失败', error)
  }
}

const submitStudent = async () => {
  try {
    const response = await studentApi.create(studentForm.value)
    if (response.data.code === 200) {
      alert('添加成功')
      showAddStudentDialog.value = false
      studentForm.value = {
        studentId: '',
        name: '',
        password: '123456',
        major: '',
        className: '',
        email: '',
        phone: ''
      }
      loadStudents()
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('添加失败')
  }
}

const submitTeacher = async () => {
  try {
    const response = await teacherApi.create(teacherForm.value)
    if (response.data.code === 200) {
      alert('添加成功')
      showAddTeacherDialog.value = false
      teacherForm.value = {
        teacherId: '',
        name: '',
        password: '123456',
        title: '',
        department: '',
        email: '',
        phone: ''
      }
      loadTeachers()
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('添加失败')
  }
}

const editStudent = async (student) => {
  try {
    student.password = '123456'
    const response = await studentApi.update(student.studentId, student)
    if (response.data.code === 200) {
      alert('修改成功')
      loadStudents()
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('修改失败')
  }
}

const deleteStudent = async (student) => {
  if (!confirm('确定要删除这个学生吗？')) return
  try {
    const response = await studentApi.delete(student.studentId)
    if (response.data.code === 200) {
      alert('删除成功')
      loadStudents()
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('删除失败')
  }
}

const editTeacher = async (teacher) => {
  try {
    teacher.password = '123456'
    const response = await teacherApi.update(teacher.teacherId, teacher)
    if (response.data.code === 200) {
      alert('修改成功')
      loadTeachers()
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('修改失败')
  }
}

const deleteTeacher = async (teacher) => {
  if (!confirm('确定要删除这个教师吗？')) return
  try {
    const response = await teacherApi.delete(teacher.teacherId)
    if (response.data.code === 200) {
      alert('删除成功')
      loadTeachers()
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('删除失败')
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
      loadTopics()
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('删除失败')
  }
}

onMounted(() => {
  loadStudents()
  loadTeachers()
  loadTopics()
  loadSelections()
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

.toolbar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.el-menu-vertical-demo {
  height: 100%;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  margin-right: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
}

.stat-icon.students {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.teachers {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.topics {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.applications {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
}
</style>