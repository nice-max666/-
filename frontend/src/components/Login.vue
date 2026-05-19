<template>
  <div class="login-container">
    <div class="login-form">
      <h2>毕业选题系统</h2>
      <el-form :model="form" ref="formRef" label-width="80px">
        <el-form-item label="用户名" prop="userId">
          <el-input v-model="form.userId" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="身份">
          <el-radio-group v-model="form.userType">
            <el-radio label="student">学生</el-radio>
            <el-radio label="teacher">教师</el-radio>
            <el-radio label="admin">管理员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" style="width: 100%">登录</el-button>
        </el-form-item>
      </el-form>
      <div class="tips">
        <p>学生默认密码：123456</p>
        <p>教师默认密码：123456</p>
        <p>管理员：admin / admin123</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { authApi } from '../api'

const emit = defineEmits(['login'])

const form = ref({
  userId: '',
  password: '',
  userType: 'student'
})

const formRef = ref(null)

const handleLogin = async () => {
  try {
    const response = await authApi.login(form.value)
    if (response.data.code === 200) {
      emit('login', response.data.data)
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    alert('登录失败，请检查网络连接')
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-form {
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
  width: 400px;
}

.login-form h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-size: 24px;
}

.tips {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
  font-size: 12px;
  color: #999;
}

.tips p {
  margin: 5px 0;
}
</style>