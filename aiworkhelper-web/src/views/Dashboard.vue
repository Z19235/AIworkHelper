<template>
  <div class="dashboard">
    <!-- 顶部欢迎横幅 -->
    <div class="welcome-banner">
      <div class="welcome-info">
        <div class="welcome-title">
          欢迎回来，{{ userStore.userInfo?.name || '工程师' }}
          <span class="welcome-role">油气工程师</span>
        </div>
        <div class="welcome-desc">
          油气管家 · 油气集输工程智能办公助手 — 让技术服务更智能，让工作效率更高
        </div>
      </div>
      <div class="welcome-actions">
        <el-button type="primary" @click="$router.push('/chat')">
          <el-icon><ChatDotRound /></el-icon>
          向AI提问
        </el-button>
        <el-button @click="$router.push('/knowledge')">
          <el-icon><Reading /></el-icon>
          查阅HSE规范
        </el-button>
      </div>
    </div>

    <!-- 统计数据卡片 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #409eff, #2980b9);">
              <el-icon :size="32"><List /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todoCount }}</div>
              <div class="stat-label">待办事项</div>
              <div class="stat-sub">巡检/保养/报告</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #67c23a, #27ae60);">
              <el-icon :size="32"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.approvalCount }}</div>
              <div class="stat-label">审批申请</div>
              <div class="stat-sub">请假/外出/采购</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #e6a23c, #d68910);">
              <el-icon :size="32"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.userCount }}</div>
              <div class="stat-label">系统用户</div>
              <div class="stat-sub">工程师/管理员</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f56c6c, #c0392b);">
              <el-icon :size="32"><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.depCount }}</div>
              <div class="stat-label">部门数量</div>
              <div class="stat-sub">集输/管控/安环</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 中间内容区 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 待办事项 -->
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span><el-icon><List /></el-icon> 近期待办</span>
              <el-button text @click="$router.push('/todo')">查看全部</el-button>
            </div>
          </template>
          <el-empty v-if="todoList.length === 0" description="暂无待办事项" :image-size="60" />
          <div v-else class="todo-list">
            <div
              v-for="todo in todoList"
              :key="todo.id"
              class="todo-item"
            >
              <div class="todo-priority-dot" :class="getPriorityClass(todo)"></div>
              <div class="todo-title">{{ todo.title }}</div>
              <div class="todo-time">
                <el-icon><Clock /></el-icon>
                {{ formatDate(todo.deadlineAt) }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 审批申请 -->
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span><el-icon><Document /></el-icon> 近期审批</span>
              <el-button text @click="$router.push('/approval')">查看全部</el-button>
            </div>
          </template>
          <el-empty v-if="approvalList.length === 0" description="暂无审批申请" :image-size="60" />
          <div v-else class="approval-list">
            <div
              v-for="approval in approvalList"
              :key="approval.id"
              class="approval-item"
            >
              <div class="approval-title">{{ approval.title }}</div>
              <el-tag :type="getApprovalStatusType(approval.status)" size="small">
                {{ getApprovalStatusText(approval.status) }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 系统能力介绍 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>🛢️ 系统核心能力</span>
            </div>
          </template>
          <div class="capability-grid">
            <div class="capability-item" @click="$router.push('/chat')">
              <div class="cap-icon" style="background: #ecf5ff; color: #409eff;">
                <el-icon :size="28"><ChatDotRound /></el-icon>
              </div>
              <div class="cap-info">
                <div class="cap-title">AI智能对话</div>
                <div class="cap-desc">基于通义千问大模型，支持多轮对话与上下文感知。Agent自动调用工具，处理待办查询、审批检索等业务。</div>
              </div>
            </div>
            <div class="capability-item" @click="$router.push('/knowledge')">
              <div class="cap-icon" style="background: #f0f9eb; color: #67c23a;">
                <el-icon :size="28"><Reading /></el-icon>
              </div>
              <div class="cap-info">
                <div class="cap-title">HSE知识库 RAG检索</div>
                <div class="cap-desc">上传油气工程手册、HSE安全规范后，系统自动向量化存入Redis，支持语义检索，告别关键词盲搜。</div>
              </div>
            </div>
            <div class="capability-item" @click="$router.push('/approval/create')">
              <div class="cap-icon" style="background: #fdf6ec; color: #e6a23c;">
                <el-icon :size="28"><Document /></el-icon>
              </div>
              <div class="cap-info">
                <div class="cap-title">审批流程管理</div>
                <div class="cap-desc">支持请假、外出、报销、采购等多种审批类型，全流程线上化，告别纸质流转。</div>
              </div>
            </div>
            <div class="capability-item">
              <div class="cap-icon" style="background: #fef0f0; color: #f56c6c;">
                <el-icon :size="28"><Connection /></el-icon>
              </div>
              <div class="cap-info">
                <div class="cap-title">WebSocket实时推送</div>
                <div class="cap-desc">AI推理过程通过WebSocket长连接实时推送中间状态，解决大模型推理耗时导致的等待问题。</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快速操作 + 技术架构 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :xs="24" :lg="10">
        <el-card>
          <template #header>
            <span>⚡ 快速操作</span>
          </template>
          <div class="quick-actions">
            <div class="quick-btn" @click="$router.push('/todo')">
              <el-icon><Plus /></el-icon>
              <span>新建待办</span>
            </div>
            <div class="quick-btn" @click="$router.push('/approval/create')">
              <el-icon><Plus /></el-icon>
              <span>发起审批</span>
            </div>
            <div class="quick-btn accent" @click="$router.push('/chat')">
              <el-icon><ChatDotRound /></el-icon>
              <span>AI问答</span>
            </div>
            <div class="quick-btn" @click="$router.push('/knowledge')">
              <el-icon><Upload /></el-icon>
              <span>上传文档</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="14">
        <el-card>
          <template #header>
            <span>🔧 技术架构</span>
          </template>
          <div class="tech-stack">
            <div class="tech-row">
              <div class="tech-label">后端框架</div>
              <div class="tech-tags">
                <el-tag size="small" type="primary">SpringBoot 3.2</el-tag>
                <el-tag size="small" type="success">Spring AI Alibaba</el-tag>
              </div>
            </div>
            <div class="tech-row">
              <div class="tech-label">大语言模型</div>
              <div class="tech-tags">
                <el-tag size="small" type="warning">通义千问 Qwen</el-tag>
                <el-tag size="small">Function Calling</el-tag>
              </div>
            </div>
            <div class="tech-row">
              <div class="tech-label">数据存储</div>
              <div class="tech-tags">
                <el-tag size="small" type="danger">MongoDB</el-tag>
                <el-tag size="small" type="info">Redis 向量数据库</el-tag>
              </div>
            </div>
            <div class="tech-row">
              <div class="tech-label">通信协议</div>
              <div class="tech-tags">
                <el-tag size="small">HTTP RESTful</el-tag>
                <el-tag size="small" type="success">WebSocket 双协议</el-tag>
              </div>
            </div>
            <div class="tech-row">
              <div class="tech-label">前端技术</div>
              <div class="tech-tags">
                <el-tag size="small" type="primary">Vue 3</el-tag>
                <el-tag size="small">TypeScript</el-tag>
                <el-tag size="small" type="info">Element Plus</el-tag>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { List, Document, User, OfficeBuilding, Plus, ChatDotRound, Reading, Clock, Connection, Upload } from '@element-plus/icons-vue'
import { getTodoList } from '@/api/todo'
import { getApprovalList } from '@/api/approval'
import { getUserList } from '@/api/user'
import { getDepSoa } from '@/api/department'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'
import type { Todo, Approval } from '@/types'

const userStore = useUserStore()

const stats = ref({
  todoCount: 0,
  approvalCount: 0,
  userCount: 0,
  depCount: 0
})

const todoList = ref<Todo[]>([])
const approvalList = ref<Approval[]>([])

const formatDate = (timestamp: number) => {
  return dayjs.unix(timestamp).format('YYYY-MM-DD HH:mm')
}

const getApprovalStatusType = (status: number) => {
  // 后端状态: 0=未开始, 1=处理中, 2=通过, 3=拒绝, 4=撤销, 5=自动通过
  const types: any = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: 'danger',
    4: 'info',
    5: 'success'
  }
  return types[status] || 'info'
}

const getApprovalStatusText = (status: number) => {
  // 后端状态: 0=未开始, 1=处理中, 2=通过, 3=拒绝, 4=撤销, 5=自动通过
  const texts: any = {
    0: '未开始',
    1: '处理中',
    2: '已通过',
    3: '已拒绝',
    4: '已撤销',
    5: '自动通过'
  }
  return texts[status] || '未知'
}

// 根据截止时间计算优先级样式
const getPriorityClass = (todo: Todo) => {
  const now = dayjs()
  const deadline = dayjs.unix(todo.deadlineAt)
  const diff = deadline.diff(now, 'hour')
  if (diff < 0) return 'priority-overdue'
  if (diff < 24) return 'priority-urgent'
  if (diff < 72) return 'priority-soon'
  return 'priority-normal'
}

// 递归统计部门数量
const countDepartments = (departments: any[]): number => {
  if (!departments || departments.length === 0) return 0

  let count = departments.length
  departments.forEach(dep => {
    if (dep.child && Array.isArray(dep.child)) {
      count += countDepartments(dep.child)
    }
  })
  return count
}

const loadData = async () => {
  try {
    // 加载待办事项
    const todoRes = await getTodoList({
      userId: userStore.userInfo?.id,
      page: 1,
      count: 5
    })
    if (todoRes.code === 200) {
      todoList.value = todoRes.data.data
      stats.value.todoCount = todoRes.data.count
    }

    // 加载审批申请
    const approvalRes = await getApprovalList({
      userId: userStore.userInfo?.id,
      page: 1,
      count: 5
    })
    if (approvalRes.code === 200) {
      approvalList.value = approvalRes.data.data
      stats.value.approvalCount = approvalRes.data.count
    }

    // 加载用户统计
    const userRes = await getUserList({ page: 1, count: 1 })
    if (userRes.code === 200) {
      stats.value.userCount = userRes.data.count
    }

    // 加载部门统计
    const depRes = await getDepSoa()
    if (depRes.code === 200) {
      const departments = depRes.data?.child || []
      stats.value.depCount = countDepartments(departments)
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

/* 欢迎横幅 */
.welcome-banner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #1a3a5c 0%, #0d6e6e 60%, #1a6b3c 100%);
  border-radius: 12px;
  padding: 24px 32px;
  color: #ffffff;
  flex-wrap: wrap;
  gap: 16px;
}

.welcome-title {
  font-size: 22px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 6px;
}

.welcome-role {
  font-size: 12px;
  font-weight: 400;
  background: rgba(255,255,255,0.2);
  padding: 3px 10px;
  border-radius: 20px;
  color: #7dd3fc;
}

.welcome-desc {
  font-size: 14px;
  color: rgba(255,255,255,0.75);
}

.welcome-actions {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
}

.welcome-actions .el-button--primary {
  background: rgba(255,255,255,0.2);
  border-color: rgba(255,255,255,0.4);
}

.welcome-actions .el-button {
  color: #fff;
  border-color: rgba(255,255,255,0.3);
  background: transparent;
}

.welcome-actions .el-button:hover {
  background: rgba(255,255,255,0.15);
}

/* 统计卡片 */
.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  height: 64px;
  border-radius: 12px;
  color: #ffffff;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 2px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 2px;
}

.stat-sub {
  font-size: 12px;
  color: #c0c4cc;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header span {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
}

/* 待办列表 */
.todo-list,
.approval-list {
  max-height: 260px;
  overflow-y: auto;
}

.todo-item,
.approval-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f5f7fa;
  gap: 8px;
}

.todo-item:last-child,
.approval-item:last-child {
  border-bottom: none;
}

.todo-priority-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.priority-normal { background-color: #67c23a; }
.priority-soon { background-color: #e6a23c; }
.priority-urgent { background-color: #f56c6c; }
.priority-overdue { background-color: #909399; }

.todo-title,
.approval-title {
  flex: 1;
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.todo-time {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

/* 系统能力 */
.capability-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.capability-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 16px;
  border-radius: 10px;
  background: #fafafa;
  border: 1px solid #f0f2f5;
  cursor: pointer;
  transition: all 0.2s;
}

.capability-item:hover {
  background: #ecf5ff;
  border-color: #d9ecff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64,158,255,0.1);
}

.cap-icon {
  width: 52px;
  height: 52px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.cap-info {
  flex: 1;
}

.cap-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 6px;
}

.cap-desc {
  font-size: 12px;
  color: #909399;
  line-height: 1.6;
}

/* 快速操作 */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.quick-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 20px;
  border-radius: 10px;
  background: #f5f7fa;
  cursor: pointer;
  border: 1px solid #e4e7ed;
  transition: all 0.2s;
  font-size: 13px;
  color: #606266;
}

.quick-btn:hover {
  background: #ecf5ff;
  border-color: #b3d8ff;
  color: #409eff;
}

.quick-btn.accent {
  background: linear-gradient(135deg, #ecf5ff, #d9ecff);
  border-color: #b3d8ff;
  color: #409eff;
}

.quick-btn .el-icon {
  font-size: 24px;
}

/* 技术栈 */
.tech-stack {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.tech-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.tech-label {
  width: 80px;
  font-size: 13px;
  color: #606266;
  flex-shrink: 0;
}

.tech-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

@media (max-width: 768px) {
  .capability-grid {
    grid-template-columns: 1fr;
  }
  .welcome-banner {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
