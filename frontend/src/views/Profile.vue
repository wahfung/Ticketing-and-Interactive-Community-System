<template>
  <div class="profile-page fade-in-up">
    <div class="profile-header glass-card">
      <el-avatar :src="userStore.user?.avatar" :size="120" />
      <div class="profile-info">
        <h1 class="profile-name">{{ userStore.user?.nickname }}</h1>
        <p class="profile-username">@{{ userStore.user?.username }}</p>
        <p class="profile-bio">{{ userStore.user?.bio || '这个人很懒，什么都没留下...' }}</p>
      </div>
      <el-button type="primary" @click="showEdit = true">编辑资料</el-button>
    </div>

    <div class="profile-stats">
      <div class="stat-item">
        <span class="stat-number">{{ myPosts.length }}</span>
        <span class="stat-label">发帖</span>
      </div>
      <div class="stat-item">
        <span class="stat-number">{{ myOrders.length }}</span>
        <span class="stat-label">订单</span>
      </div>
      <div class="stat-item">
        <span class="stat-number">{{ myOrders.filter(o => o.status === 'paid').length }}</span>
        <span class="stat-label">已购票</span>
      </div>
    </div>

    <div class="profile-content">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="我的帖子" name="posts">
          <div class="post-list">
            <div v-for="post in myPosts" :key="post.id" class="post-item glass-card" @click="$router.push(`/post/${post.id}`)">
              <h3>{{ post.title }}</h3>
              <p>{{ post.content?.substring(0, 80) }}...</p>
              <div class="post-stats">
                <span><el-icon><View /></el-icon> {{ post.viewCount }}</span>
                <span><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
                <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}</span>
              </div>
            </div>
            <el-empty v-if="myPosts.length === 0" description="暂无帖子" />
          </div>
        </el-tab-pane>
        <el-tab-pane label="我的订单" name="orders">
          <div class="order-list">
            <div v-for="order in myOrders" :key="order.id" class="order-item glass-card">
              <img :src="order.exhibition?.coverImage" class="order-image" />
              <div class="order-info">
                <h3>{{ order.exhibition?.title }}</h3>
                <p>{{ formatDate(order.exhibition?.startTime) }} · {{ order.quantity }}张</p>
              </div>
              <div class="order-status" :class="order.status">{{ statusText[order.status] }}</div>
            </div>
            <el-empty v-if="myOrders.length === 0" description="暂无订单" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="showEdit" title="编辑资料" width="400px">
      <el-form label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="editForm.bio" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEdit = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const userStore = useUserStore()
const activeTab = ref('posts')
const showEdit = ref(false)
const myPosts = ref([])
const myOrders = ref([])

const editForm = ref({
  nickname: userStore.user?.nickname || '',
  bio: userStore.user?.bio || ''
})

// 监听登录状态，退出时清空数据，登录时加载数据
watch(() => userStore.isLoggedIn, (loggedIn) => {
  if (!loggedIn) {
    myPosts.value = []
    myOrders.value = []
  } else {
    loadUserData()
  }
})

// 打开编辑弹窗时同步最新用户信息
watch(showEdit, (show) => {
  if (show) {
    editForm.value.nickname = userStore.user?.nickname || ''
    editForm.value.bio = userStore.user?.bio || ''
  }
})

const statusText = {
  'pending': '待支付',
  'paid': '已支付',
  'cancelled': '已取消'
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const handleSave = async () => {
  try {
    const res = await axios.put(`/api/users/${userStore.user.id}`, editForm.value)
    if (res.data.success) {
      // 更新 store 中的用户信息
      userStore.user.nickname = editForm.value.nickname
      userStore.user.bio = editForm.value.bio
      // 同步更新 localStorage
      localStorage.setItem('user', JSON.stringify(userStore.user))
      ElMessage.success('保存成功')
      showEdit.value = false
    }
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

const loadUserData = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const [postsRes, ordersRes] = await Promise.all([
      axios.get('/api/posts'),
      axios.get(`/api/orders/user/${userStore.user.id}`)
    ])
    myPosts.value = postsRes.data.filter(p => p.user?.id === userStore.user.id)
    myOrders.value = ordersRes.data
  } catch (e) {
    console.error('加载数据失败', e)
  }
}

onMounted(() => {
  loadUserData()
})
</script>

<style scoped>
.profile-page {
  max-width: 900px;
  margin: 0 auto;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 30px;
  margin-bottom: 30px;
}

.profile-info {
  flex: 1;
}

.profile-name {
  font-size: 28px;
  margin-bottom: 8px;
}

.profile-username {
  color: var(--text-secondary);
  margin-bottom: 12px;
}

.profile-bio {
  color: var(--text-secondary);
  font-size: 14px;
}

.profile-stats {
  display: flex;
  justify-content: center;
  gap: 60px;
  padding: 30px;
  background: var(--bg-card);
  border-radius: 16px;
  margin-bottom: 30px;
}

.stat-item {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 28px;
  font-weight: bold;
  color: var(--primary-color);
}

.stat-label {
  color: var(--text-secondary);
}

.profile-content :deep(.el-tabs__item) {
  color: var(--text-secondary);
}

.profile-content :deep(.el-tabs__item.is-active) {
  color: var(--primary-color);
}

.post-list, .order-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.post-item, .order-item {
  cursor: pointer;
}

.post-item h3 {
  font-size: 18px;
  margin-bottom: 8px;
}

.post-item p {
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 12px;
}

.post-stats {
  display: flex;
  gap: 20px;
  color: var(--text-secondary);
  font-size: 14px;
}

.post-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 20px;
}

.order-image {
  width: 100px;
  height: 60px;
  object-fit: cover;
  border-radius: 8px;
}

.order-info {
  flex: 1;
}

.order-info h3 {
  font-size: 16px;
  margin-bottom: 6px;
}

.order-info p {
  color: var(--text-secondary);
  font-size: 14px;
}

.order-status {
  padding: 4px 16px;
  border-radius: 20px;
  font-size: 14px;
}

.order-status.pending { background: rgba(250, 173, 20, 0.2); color: #faad14; }
.order-status.paid { background: rgba(82, 196, 26, 0.2); color: #52c41a; }
</style>
