<template>
  <div class="login-container">
    <div class="login-background"></div>

    <el-card class="login-card" shadow="always">
      <div class="login-header">
        <el-icon :size="50" color="#409EFF"><UserFilled /></el-icon>
        <h2>欢迎登录</h2>
      </div>

      <el-form :model="form" :rules="rules" ref="loginForm" class="login-form">
        <el-form-item prop="username">
          <el-input
              v-model="form.username"
              placeholder="用户名"
              size="large"
          >
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              size="large"
              show-password
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          <el-link type="primary" class="forgot-link">忘记密码?</el-link>
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              @click="submitForm"
              :loading="loading"
              class="login-btn"
              size="large"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <p>没有账号？<el-link type="primary" @click="$router.push('/register')">立即注册</el-link></p>
      </div>

      <div class="social-login">
        <div class="divider">其他登录方式</div>
        <div class="social-icons">
          <el-icon :size="30" class="social-icon wechat"><ChatDotRound /></el-icon>
          <el-icon :size="30" class="social-icon qq"><Iphone /></el-icon>
          <el-icon :size="30" class="social-icon weibo"><Promotion /></el-icon>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { User, Lock, ChatDotRound, Iphone, Promotion, UserFilled } from '@element-plus/icons-vue'
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'

const store = useStore()
const router = useRouter()
const loginForm = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const form = ref({
  username: '',
  password: ''
})

const rules = ref({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
})

const submitForm = async () => {
  loginForm.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await store.dispatch('login', {
          username: form.value.username,
          password: form.value.password
        })
        ElMessage.success('登录成功！')
        await router.push('/')
      } catch (error) {
        ElMessage.error('用户名或密码错误')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
  position: relative;
  overflow: hidden;
}

.login-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: url('https://images.unsplash.com/photo-1478720568477-152d9b164e26?ixlib=rb-4.0.3&auto=format&fit=crop&w=1950&q=80') no-repeat center center;
  background-size: cover;
  opacity: 0.2;
  filter: blur(5px);
}

.login-card {
  width: 450px;
  padding: 40px 30px;
  border-radius: 12px;
  z-index: 1;
  background: rgba(255, 255, 255, 0.95);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h2 {
  margin: 15px 0 0;
  color: #333;
}

.login-form {
  margin-top: 20px;
}

.forgot-link {
  float: right;
}

.login-btn {
  width: 100%;
  margin-top: 10px;
  font-size: 16px;
  letter-spacing: 2px;
  height: 48px;
}

.login-footer {
  text-align: center;
  margin-top: 20px;
  color: #606266;
}

.social-login {
  margin-top: 30px;
}

.divider {
  position: relative;
  text-align: center;
  color: #909399;
  font-size: 14px;
  margin: 20px 0;
}

.divider::before,
.divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 35%;
  height: 1px;
  background: #e4e7ed;
}

.divider::before {
  left: 0;
}

.divider::after {
  right: 0;
}

.social-icons {
  display: flex;
  justify-content: center;
  gap: 30px;
}

.social-icon {
  cursor: pointer;
  transition: transform 0.3s, color 0.3s;
}

.social-icon:hover {
  transform: scale(1.2);
}

.wechat:hover {
  color: #07C160;
}

.qq:hover {
  color: #12B7F5;
}

.weibo:hover {
  color: #E6162D;
}
</style>