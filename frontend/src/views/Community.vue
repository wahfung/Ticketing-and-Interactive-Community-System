<template>
  <div class="community-page fade-in-up">
    <div class="page-header">
      <h1 class="page-title">互动社区</h1>
      <p class="page-subtitle">分享Cos作品、交流漫展经验、结识同好</p>
    </div>

    <div class="community-layout">
      <div class="main-content">
        <div class="action-bar">
          <el-radio-group v-model="currentCategory">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button value="Cosplay">Cosplay</el-radio-button>
            <el-radio-button value="攻略">攻略</el-radio-button>
            <el-radio-button value="摄影">摄影</el-radio-button>
            <el-radio-button value="手办">手办</el-radio-button>
            <el-radio-button value="Vocaloid">Vocaloid</el-radio-button>
          </el-radio-group>
          <el-button type="primary" @click="showNewPost = true" v-if="userStore.isLoggedIn">
            <el-icon><Edit /></el-icon> 发帖
          </el-button>
        </div>

        <div class="post-list">
          <div v-for="post in filteredPosts" :key="post.id" class="post-card glass-card" @click="$router.push(`/post/${post.id}`)">
            <div class="post-header">
              <el-avatar :src="post.user?.avatar" :size="48" />
              <div class="post-meta">
                <span class="post-author">{{ post.user?.nickname }}</span>
                <span class="post-time">{{ formatDate(post.createdAt) }}</span>
              </div>
              <span class="custom-tag">{{ post.category }}</span>
            </div>
            <h3 class="post-title">{{ post.title }}</h3>
            <p class="post-content">{{ post.content?.substring(0, 150) }}...</p>
            <div class="post-image" v-if="post.images">
              <img :src="post.images.split(',')[0]" />
            </div>
            <div class="post-footer">
              <span><el-icon><View /></el-icon> {{ post.viewCount }}</span>
              <span><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
              <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}</span>
            </div>
          </div>
        </div>

        <el-empty v-if="filteredPosts.length === 0" description="暂无帖子" />
      </div>

      <div class="sidebar">
        <div class="glass-card sidebar-card">
          <h3>热门话题</h3>
          <div class="topic-list">
            <div class="topic-item" @click="searchTopic('广州漫展')" :class="{ active: searchKeyword === '广州漫展' }">#广州漫展2024</div>
            <div class="topic-item" @click="searchTopic('Fate')" :class="{ active: searchKeyword === 'Fate' }">#Fate角色Cos</div>
            <div class="topic-item" @click="searchTopic('初音')" :class="{ active: searchKeyword === '初音' }">#初音未来15周年</div>
            <div class="topic-item" @click="searchTopic('手办')" :class="{ active: searchKeyword === '手办' }">#手办开箱</div>
            <div class="topic-item" @click="searchTopic('摄影')" :class="{ active: searchKeyword === '摄影' }">#漫展摄影技巧</div>
            <div v-if="searchKeyword" class="topic-item clear-search" @click="clearSearch">✕ 清除筛选</div>
          </div>
        </div>

        <div class="glass-card sidebar-card">
          <h3>活跃用户</h3>
          <div class="user-list">
            <div class="user-item" v-for="user in activeUsers" :key="user.id" @click="viewUserPosts(user)">
              <el-avatar :src="user.avatar" :size="36" />
              <span>{{ user.nickname }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 发帖弹窗 -->
    <el-dialog v-model="showNewPost" title="发布帖子" width="600px">
      <el-form :model="newPost" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="newPost.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="newPost.category">
            <el-option label="Cosplay" value="Cosplay" />
            <el-option label="攻略" value="攻略" />
            <el-option label="摄影" value="摄影" />
            <el-option label="手办" value="手办" />
            <el-option label="Vocaloid" value="Vocaloid" />
            <el-option label="讨论" value="讨论" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="newPost.content" type="textarea" :rows="6" placeholder="分享你的想法..." />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            v-model:file-list="imageList"
            action="/api/upload"
            list-type="picture-card"
            :limit="9"
            :on-success="handleUploadSuccess"
            :on-remove="handleUploadRemove"
            accept="image/*"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showNewPost = false">取消</el-button>
        <el-button type="primary" @click="handleCreatePost">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import axios from 'axios'

const userStore = useUserStore()
const posts = ref([])
const currentCategory = ref('')
const showNewPost = ref(false)
const searchKeyword = ref('')
const activeUsers = ref([])
const imageList = ref([])
const uploadedImages = ref([])

const newPost = ref({
  title: '',
  category: '讨论',
  content: ''
})

const handleUploadSuccess = (response) => {
  if (response.url) {
    uploadedImages.value.push(response.url)
  }
}

const handleUploadRemove = (file) => {
  const url = file.response?.url || file.url
  uploadedImages.value = uploadedImages.value.filter(img => img !== url)
}

const filteredPosts = computed(() => {
  let result = posts.value
  if (currentCategory.value) {
    result = result.filter(p => p.category === currentCategory.value)
  }
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(p => 
      p.title?.toLowerCase().includes(keyword) || 
      p.content?.toLowerCase().includes(keyword)
    )
  }
  return result
})

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const searchTopic = (keyword) => {
  searchKeyword.value = keyword
  currentCategory.value = ''
}

const clearSearch = () => {
  searchKeyword.value = ''
}

const viewUserPosts = (user) => {
  ElMessage.info(`查看 ${user.nickname} 的帖子`)
}

const handleCreatePost = async () => {
  try {
    const res = await axios.post('/api/posts', {
      userId: userStore.user.id,
      ...newPost.value,
      images: uploadedImages.value.join(',')
    })
    if (res.data.success) {
      ElMessage.success('发布成功')
      showNewPost.value = false
      posts.value.unshift(res.data.post)
      newPost.value = { title: '', category: '讨论', content: '' }
      imageList.value = []
      uploadedImages.value = []
    }
  } catch (e) {
    ElMessage.error('发布失败')
  }
}

onMounted(async () => {
  try {
    const res = await axios.get('/api/posts')
    posts.value = res.data
    
    // 从帖子中提取活跃用户
    const userMap = new Map()
    posts.value.forEach(p => {
      if (p.user && !userMap.has(p.user.id)) {
        userMap.set(p.user.id, p.user)
      }
    })
    activeUsers.value = Array.from(userMap.values()).slice(0, 5)
  } catch (e) {
    console.error('加载帖子失败', e)
  }
})
</script>

<style scoped>
.community-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 40px;
}

.page-title {
  font-size: 36px;
  font-weight: bold;
  margin-bottom: 12px;
}

.page-subtitle {
  color: var(--text-secondary);
  font-size: 18px;
}

.community-layout {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 30px;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.post-card {
  cursor: pointer;
}

.post-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.post-meta {
  flex: 1;
}

.post-author {
  display: block;
  font-weight: bold;
  font-size: 16px;
}

.post-time {
  font-size: 12px;
  color: var(--text-secondary);
}

.post-title {
  font-size: 20px;
  margin-bottom: 12px;
}

.post-content {
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 16px;
}

.post-image {
  margin-bottom: 16px;
  border-radius: 12px;
  overflow: hidden;
}

.post-image img {
  width: 100%;
  max-height: 300px;
  object-fit: cover;
}

.post-footer {
  display: flex;
  gap: 24px;
  color: var(--text-secondary);
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}

.post-footer span {
  display: flex;
  align-items: center;
  gap: 6px;
}

.sidebar {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.sidebar-card h3 {
  font-size: 16px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

.topic-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.topic-item {
  color: var(--primary-color);
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 8px;
  transition: all 0.2s;
}

.topic-item:hover {
  background: rgba(233, 69, 96, 0.1);
}

.topic-item.active {
  background: var(--primary-color);
  color: white;
}

.topic-item.clear-search {
  color: var(--text-secondary);
  font-size: 13px;
  text-align: center;
}

.topic-item.clear-search:hover {
  color: var(--primary-color);
}

.user-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.user-item {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 8px;
  border-radius: 8px;
  transition: background 0.2s;
}

.user-item:hover {
  background: rgba(255, 255, 255, 0.05);
}
</style>
