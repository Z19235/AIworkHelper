<template>
  <div class="login-container">
    <!-- 左侧品牌介绍区 -->
    <div class="login-brand">
      <div class="brand-content">
        <div class="brand-logo">
          <el-icon :size="56"><Monitor /></el-icon>
        </div>
        <h1 class="brand-title">油气管家</h1>
        <p class="brand-subtitle">油气集输工程智能办公助手</p>
        <div class="brand-features">
          <div class="feature-item">
            <el-icon><ChatDotRound /></el-icon>
            <span>AI多轮对话 · 意图理解</span>
          </div>
          <div class="feature-item">
            <el-icon><Reading /></el-icon>
            <span>HSE规范知识库 · RAG语义检索</span>
          </div>
          <div class="feature-item">
            <el-icon><Document /></el-icon>
            <span>待办审批 · 流程自动化</span>
          </div>
          <div class="feature-item">
            <el-icon><Connection /></el-icon>
            <span>WebSocket实时推送 · Agent智能体</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="login-right">
      <div class="login-box">
        <div class="login-header">
          <h2>欢迎登录</h2>
          <p>油气集输工程智能办公助手</p>
        </div>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="rules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="name">
            <el-input
              v-model="loginForm.name"
              placeholder="请输入用户名"
              size="large"
              prefix-icon="User"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="login-button"
              :loading="loading"
              @click="handleLogin"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-tips">
          <p>如需账号请联系系统管理员</p>
        </div>

        <div class="login-footer">
          <span>基于 Spring AI Alibaba · 通义千问大模型</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, FormInstance, FormRules } from 'element-plus'
import { Monitor, ChatDotRound, Reading, Document, Connection } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref<FormInstance>()
const loading = ref(false)

const loginForm = reactive({
  name: '',
  password: ''
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const success = await userStore.login(loginForm)
        if (success) {
          ElMessage.success('登录成功')
          router.push('/dashboard')
        } else {
          ElMessage.error('用户名或密码错误')
        }
      } catch (error) {
        ElMessage.error('登录失败，请稍后重试')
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
  width: 100%;
  height: 100vh;
  background: #f0f2f5;
}

/* 左侧品牌区 */
.login-brand {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(145deg, #1a3a5c 0%, #0d6e6e 50%, #1a6b3c 100%);
  padding: 60px;
  position: relative;
  overflow: hidden;
}

.login-brand::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.05) 0%, transparent 60%);
  animation: pulse 8s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); opacity: 0.5; }
  50% { transform: scale(1.1); opacity: 1; }
}

.brand-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: #ffffff;
}

.brand-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 96px;
  height: 96px;
  background: rgba(255,255,255,0.15);
  border-radius: 24px;
  margin: 0 auto 24px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.2);
  color: #ffffff;
}

.brand-title {
  font-size: 42px;
  font-weight: 700;
  margin: 0 0 8px;
  letter-spacing: 2px;
  text-shadow: 0 2px 8px rgba(0,0,0,0.3);
}

.brand-subtitle {
  font-size: 16px;
  color: rgba(255,255,255,0.85);
  margin: 0 0 48px;
  letter-spacing: 1px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 16px;
  text-align: left;
  max-width: 360px;
  margin: 0 auto;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 20px;
  background: rgba(255,255,255,0.1);
  border-radius: 10px;
  border: 1px solid rgba(255,255,255,0.15);
  backdrop-filter: blur(8px);
  transition: all 0.3s;
}

.feature-item:hover {
  background: rgba(255,255,255,0.18);
  transform: translateX(4px);
}

.feature-item .el-icon {
  font-size: 20px;
  color: #7dd3fc;
  flex-shrink: 0;
}

.feature-item span {
  font-size: 14px;
  color: rgba(255,255,255,0.9);
}

/* 右侧登录区 */
.login-right {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #ffffff;
  box-shadow: -4px 0 24px rgba(0,0,0,0.08);
}

.login-box {
  width: 100%;
  max-width: 360px;
}

.login-header {
  margin-bottom: 40px;
  text-align: center;
}

.login-header h2 {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 600;
  color: #1a3a5c;
}

.login-header p {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.login-form {
  margin-top: 30px;
}

.login-button {
  width: 100%;
  background: linear-gradient(90deg, #1a3a5c, #0d6e6e);
  border: none;
  height: 44px;
  font-size: 16px;
}

.login-button:hover {
  background: linear-gradient(90deg, #0d6e6e, #1a6b3c);
}

.login-tips {
  margin-top: 20px;
  text-align: center;
}

.login-tips p {
  margin: 0;
  font-size: 12px;
  color: #909399;
}

.login-footer {
  margin-top: 32px;
  text-align: center;
  padding-top: 16px;
  border-top: 1px solid #f0f2f5;
}

.login-footer span {
  font-size: 12px;
  color: #c0c4cc;
}

@media (max-width: 768px) {
  .login-brand {
    display: none;
  }
  .login-right {
    width: 100%;
  }
}
</style>
