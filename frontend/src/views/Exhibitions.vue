<template>
  <div class="exhibitions-page fade-in-up">
    <div class="page-header">
      <h1 class="page-title">漫展活动</h1>
      <p class="page-subtitle">发现精彩漫展，开启二次元之旅</p>
    </div>

    <div class="filter-bar">
      <el-radio-group v-model="currentStatus" @change="filterByStatus">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="upcoming">即将开始</el-radio-button>
        <el-radio-button value="ongoing">进行中</el-radio-button>
        <el-radio-button value="ended">已结束</el-radio-button>
      </el-radio-group>
    </div>

    <div class="exhibition-grid">
      <div v-for="item in filteredExhibitions" :key="item.id" class="exhibition-card glass-card" @click="$router.push(`/exhibition/${item.id}`)">
        <div class="card-image">
          <img :src="item.coverImage" :alt="item.title" />
          <div class="card-badge" :class="item.status">{{ statusText[item.status] }}</div>
        </div>
        <div class="card-content">
          <h3 class="card-title">{{ item.title }}</h3>
          <p class="card-desc">{{ item.description?.substring(0, 60) }}...</p>
          <p class="card-location"><el-icon><Location /></el-icon> {{ item.location }}</p>
          <p class="card-date"><el-icon><Calendar /></el-icon> {{ formatDate(item.startTime) }} - {{ formatDate(item.endTime) }}</p>
          <div class="card-footer">
            <span class="card-price">¥{{ item.price }}</span>
            <el-progress :percentage="Math.round(item.soldTickets / item.totalTickets * 100)" :stroke-width="6" :show-text="false" />
            <span class="card-tickets">已售 {{ item.soldTickets }}/{{ item.totalTickets }}</span>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-if="filteredExhibitions.length === 0" description="暂无漫展活动" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'

const exhibitions = ref([])
const currentStatus = ref('')

const statusText = {
  'upcoming': '即将开始',
  'ongoing': '进行中',
  'ended': '已结束'
}

const filteredExhibitions = computed(() => {
  if (!currentStatus.value) return exhibitions.value
  return exhibitions.value.filter(e => e.status === currentStatus.value)
})

const filterByStatus = () => {}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

onMounted(async () => {
  try {
    const res = await axios.get('/api/exhibitions')
    exhibitions.value = res.data
  } catch (e) {
    console.error('加载漫展失败', e)
  }
})
</script>

<style scoped>
.exhibitions-page {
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

.filter-bar {
  margin-bottom: 30px;
  display: flex;
  justify-content: center;
}

.exhibition-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 24px;
}

.exhibition-card {
  cursor: pointer;
  padding: 0;
  overflow: hidden;
}

.card-image {
  position: relative;
  height: 200px;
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
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: bold;
}

.card-badge.upcoming { background: rgba(82, 196, 26, 0.9); }
.card-badge.ongoing { background: rgba(233, 69, 96, 0.9); }
.card-badge.ended { background: rgba(128, 128, 128, 0.9); }

.card-content {
  padding: 24px;
}

.card-title {
  font-size: 20px;
  margin-bottom: 12px;
}

.card-desc {
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 16px;
  line-height: 1.5;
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
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
}

.card-price {
  font-size: 28px;
  font-weight: bold;
  color: var(--primary-color);
  display: block;
  margin-bottom: 12px;
}

.card-tickets {
  display: block;
  text-align: right;
  color: var(--text-secondary);
  font-size: 12px;
  margin-top: 8px;
}
</style>
