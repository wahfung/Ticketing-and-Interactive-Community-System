<template>
  <div class="post-detail-page fade-in-up" v-if="post">
    <div class="post-main glass-card">
      <div class="post-header">
        <el-avatar :src="post.user?.avatar" :size="56" />
        <div class="post-meta">
          <span class="post-author">{{ post.user?.nickname }}</span>
          <span class="post-time">{{ formatDate(post.createdAt) }}</span>
        </div>
        <span class="custom-tag">{{ post.category }}</span>
      </div>

      <h1 class="post-title">{{ post.title }}</h1>
      
      <div class="post-content">{{ post.content }}</div>

      <div class="post-image" v-if="post.images">
        <img :src="post.images.split(',')[0]" />
      </div>

      <div class="post-actions">
        <el-button @click="handleLike">
          <el-icon><Star /></el-icon> 点赞 {{ post.likeCount }}
        </el-button>
        <span class="view-count"><el-icon><View /></el-icon> {{ post.viewCount }} 浏览</span>
      </div>
    </div>

    <div class="comments-section glass-card">
      <h2>评论 ({{ comments.length }})</h2>
      
      <div class="comment-input" v-if="userStore.isLoggedIn">
        <el-avatar :src="userStore.user?.avatar" :size="40" />
        <el-input v-model="newComment" placeholder="写下你的评论..." />
        <el-button type="primary" @click="handleComment">发送</el-button>
      </div>
      <div class="login-tip" v-else>
        请登录后发表评论
      </div>

      <div class="comment-list">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <el-avatar :src="comment.user?.avatar" :size="40" />
          <div class="comment-content">
            <div class="comment-header">
              <span class="comment-author">{{ comment.user?.nickname }}</span>
              <span class="comment-time">{{ formatDate(comment.createdAt) }}</span>
            </div>
            <p class="comment-text">{{ comment.content }}</p>
          </div>
        </div>
        <el-empty v-if="comments.length === 0" description="暂无评论，快来抢沙发" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const route = useRoute()
const userStore = useUserStore()

const post = ref(null)
const comments = ref([])
const newComment = ref('')

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const handleLike = async () => {
  try {
    const res = await axios.post(`/api/posts/${post.value.id}/like`)
    post.value.likeCount = res.data.likeCount
    ElMessage.success('点赞成功')
  } catch (e) {
    console.error(e)
  }
}

const handleComment = async () => {
  if (!newComment.value.trim()) return
  try {
    const res = await axios.post(`/api/posts/${post.value.id}/comments`, {
      userId: userStore.user.id,
      content: newComment.value
    })
    if (res.data.success) {
      comments.value.unshift(res.data.comment)
      newComment.value = ''
      ElMessage.success('评论成功')
    }
  } catch (e) {
    ElMessage.error('评论失败')
  }
}

onMounted(async () => {
  try {
    const [postRes, commentsRes] = await Promise.all([
      axios.get(`/api/posts/${route.params.id}`),
      axios.get(`/api/posts/${route.params.id}/comments`)
    ])
    post.value = postRes.data
    comments.value = commentsRes.data
  } catch (e) {
    console.error('加载帖子详情失败', e)
  }
})
</script>

<style scoped>
.post-detail-page {
  max-width: 800px;
  margin: 0 auto;
}

.post-main {
  margin-bottom: 24px;
}

.post-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.post-meta {
  flex: 1;
}

.post-author {
  display: block;
  font-weight: bold;
  font-size: 18px;
}

.post-time {
  font-size: 14px;
  color: var(--text-secondary);
}

.post-title {
  font-size: 28px;
  margin-bottom: 24px;
}

.post-content {
  line-height: 1.8;
  font-size: 16px;
  color: var(--text-secondary);
  margin-bottom: 24px;
}

.post-image {
  margin-bottom: 24px;
  border-radius: 12px;
  overflow: hidden;
}

.post-image img {
  width: 100%;
}

.post-actions {
  display: flex;
  align-items: center;
  gap: 24px;
  padding-top: 24px;
  border-top: 1px solid var(--border-color);
}

.view-count {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--text-secondary);
}

.comments-section h2 {
  font-size: 20px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-color);
}

.comment-input {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.comment-input .el-input {
  flex: 1;
}

.login-tip {
  text-align: center;
  color: var(--text-secondary);
  padding: 20px;
  margin-bottom: 24px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  display: flex;
  gap: 16px;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-author {
  font-weight: bold;
}

.comment-time {
  font-size: 12px;
  color: var(--text-secondary);
}

.comment-text {
  color: var(--text-secondary);
  line-height: 1.6;
}
</style>
