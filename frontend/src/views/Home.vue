<template>
  <div class="home-page">
    <!-- Hero Section -->
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">探索二次元的无限可能</h1>
        <p class="hero-subtitle">漫展票务 · Cosplay社区 · 同好交流</p>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="$router.push('/exhibitions')">
            <el-icon><Ticket /></el-icon>
            浏览漫展
          </el-button>
          <el-button size="large" @click="$router.push('/community')">
            <el-icon><ChatDotRound /></el-icon>
            加入社区
          </el-button>
        </div>
      </div>
      <div class="hero-decoration">
        <div class="floating-card card-1">🎭</div>
        <div class="floating-card card-2">🎪</div>
        <div class="floating-card card-3">🎨</div>
      </div>
    </section>

    <!-- Stats Section -->
    <section class="stats-section">
      <div class="stat-item">
        <span class="stat-number">50+</span>
        <span class="stat-label">精选漫展</span>
      </div>
      <div class="stat-item">
        <span class="stat-number">10万+</span>
        <span class="stat-label">活跃用户</span>
      </div>
      <div class="stat-item">
        <span class="stat-number">5000+</span>
        <span class="stat-label">社区帖子</span>
      </div>
      <div class="stat-item">
        <span class="stat-number">99%</span>
        <span class="stat-label">好评率</span>
      </div>
    </section>

    <!-- Featured Exhibitions -->
    <section class="section">
      <div class="section-header">
        <h2 class="section-title">热门漫展</h2>
        <el-button text @click="$router.push('/exhibitions')">查看全部 →</el-button>
      </div>
      <div class="exhibition-grid">
        <div v-for="item in exhibitions" :key="item.id" class="exhibition-card glass-card" @click="$router.push(`/exhibition/${item.id}`)">
          <div class="card-image">
            <img :src="item.coverImage" :alt="item.title" />
            <div class="card-badge" :class="item.status">{{ statusText[item.status] }}</div>
          </div>
          <div class="card-content">
            <h3 class="card-title">{{ item.title }}</h3>
            <p class="card-location"><el-icon><Location /></el-icon> {{ item.location }}</p>
            <p class="card-date"><el-icon><Calendar /></el-icon> {{ formatDate(item.startTime) }}</p>
            <div class="card-footer">
              <span class="card-price">¥{{ item.price }}</span>
              <span class="card-tickets">剩余 {{ item.totalTickets - item.soldTickets }} 张</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Hot Posts -->
    <section class="section">
      <div class="section-header">
        <h2 class="section-title">社区热帖</h2>
        <el-button text @click="$router.push('/community')">查看全部 →</el-button>
      </div>
      <div class="post-grid">
        <div v-for="post in posts" :key="post.id" class="post-card glass-card" @click="$router.push(`/post/${post.id}`)">
          <div class="post-header">
            <el-avatar :src="post.user?.avatar" :size="40" />
            <div class="post-meta">
              <span class="post-author">{{ post.user?.nickname }}</span>
              <span class="post-time">{{ formatDate(post.createdAt) }}</span>
            </div>
            <span class="custom-tag">{{ post.category }}</span>
          </div>
          <h3 class="post-title">{{ post.title }}</h3>
          <p class="post-excerpt">{{ post.content?.substring(0, 100) }}...</p>
          <div class="post-stats">
            <span><el-icon><View /></el-icon> {{ post.viewCount }}</span>
            <span><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
            <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}</span>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const exhibitions = ref([])
const posts = ref([])

const statusText = {
  'upcoming': '即将开始',
  'ongoing': '进行中',
  'ended': '已结束'
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

onMounted(async () => {
  try {
    const [exRes, postRes] = await Promise.all([
      axios.get('/api/exhibitions'),
      axios.get('/api/posts')
    ])
    exhibitions.value = exRes.data.slice(0, 4)
    posts.value = postRes.data.slice(0, 3)
  } catch (e) {
    console.error('加载数据失败', e)
  }
})
</script>

<style scoped>
.home-page {
  animation: fadeInUp 0.5s ease-out;
}

.hero-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 60px 0;
  position: relative;
}

.hero-content {
  max-width: 600px;
}

.hero-title {
  font-size: 48px;
  font-weight: bold;
  background: linear-gradient(135deg, #fff, #e94560);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin-bottom: 20px;
}

.hero-subtitle {
  font-size: 20px;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 40px;
}

.hero-actions {
  display: flex;
  gap: 20px;
}

.hero-decoration {
  position: relative;
  width: 300px;
  height: 300px;
}

.floating-card {
  position: absolute;
  width: 80px;
  height: 80px;
  background: var(--bg-card);
  backdrop-filter: blur(10px);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  animation: float 3s ease-in-out infinite;
}

.card-1 { top: 0; left: 50%; animation-delay: 0s; }
.card-2 { top: 50%; left: 0; animation-delay: 0.5s; }
.card-3 { top: 50%; right: 0; animation-delay: 1s; }

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}

.stats-section {
  display: flex;
  justify-content: space-around;
  padding: 40px;
  background: var(--bg-card);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  margin-bottom: 60px;
}

.stat-item {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 36px;
  font-weight: bold;
  color: var(--primary-color);
}

.stat-label {
  color: var(--text-secondary);
}

.section {
  margin-bottom: 60px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.section-title {
  font-size: 28px;
  font-weight: bold;
}

.exhibition-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.exhibition-card {
  cursor: pointer;
  padding: 0;
  overflow: hidden;
}

.card-image {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.exhibition-card:hover .card-image img {
  transform: scale(1.1);
}

.card-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
}

.card-badge.upcoming {
  background: rgba(82, 196, 26, 0.9);
}

.card-badge.ongoing {
  background: rgba(233, 69, 96, 0.9);
}

.card-badge.ended {
  background: rgba(128, 128, 128, 0.9);
}

.card-content {
  padding: 20px;
}

.card-title {
  font-size: 18px;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-location,
.card-date {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 8px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}

.card-price {
  font-size: 24px;
  font-weight: bold;
  color: var(--primary-color);
}

.card-tickets {
  color: var(--text-secondary);
  font-size: 14px;
}

.post-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 24px;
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
}

.post-time {
  font-size: 12px;
  color: var(--text-secondary);
}

.post-title {
  font-size: 18px;
  margin-bottom: 12px;
}

.post-excerpt {
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 16px;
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
</style>
