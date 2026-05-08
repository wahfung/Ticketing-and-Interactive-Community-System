<template>
  <div class="detail-page fade-in-up" v-if="exhibition">
    <div class="detail-header">
      <img :src="exhibition.coverImage" class="cover-image" />
      <div class="header-overlay">
        <div class="header-content">
          <span class="custom-tag" :class="exhibition.status">{{ statusText[exhibition.status] }}</span>
          <h1 class="detail-title">{{ exhibition.title }}</h1>
          <div class="detail-meta">
            <span><el-icon><Location /></el-icon> {{ exhibition.location }}</span>
            <span><el-icon><Calendar /></el-icon> {{ formatDate(exhibition.startTime) }} - {{ formatDate(exhibition.endTime) }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="detail-body">
      <div class="detail-main">
        <div class="glass-card">
          <h2>活动介绍</h2>
          <p class="description">{{ exhibition.description }}</p>
        </div>
        
        <div class="glass-card">
          <h2>活动亮点</h2>
          <div class="highlights">
            <div class="highlight-item">
              <el-icon class="highlight-icon"><Star /></el-icon>
              <span>知名Coser现场互动</span>
            </div>
            <div class="highlight-item">
              <el-icon class="highlight-icon"><Microphone /></el-icon>
              <span>声优见面会签售</span>
            </div>
            <div class="highlight-item">
              <el-icon class="highlight-icon"><Trophy /></el-icon>
              <span>Cosplay大赛</span>
            </div>
            <div class="highlight-item">
              <el-icon class="highlight-icon"><ShoppingCart /></el-icon>
              <span>限定周边发售</span>
            </div>
          </div>
        </div>
      </div>

      <div class="detail-sidebar">
        <div class="glass-card purchase-card">
          <div class="price-section">
            <span class="price-label">票价</span>
            <span class="price-value">¥{{ exhibition.price }}</span>
          </div>
          
          <div class="tickets-section">
            <span>剩余票数</span>
            <el-progress :percentage="Math.round((exhibition.totalTickets - exhibition.soldTickets) / exhibition.totalTickets * 100)" :stroke-width="10" />
            <span class="tickets-count">{{ exhibition.totalTickets - exhibition.soldTickets }} / {{ exhibition.totalTickets }}</span>
          </div>

          <div class="quantity-section">
            <span>购买数量</span>
            <el-input-number v-model="quantity" :min="1" :max="10" />
          </div>

          <div class="total-section">
            <span>总计</span>
            <span class="total-price">¥{{ (exhibition.price * quantity).toFixed(2) }}</span>
          </div>

          <el-button type="primary" size="large" block @click="handlePurchase" :disabled="!userStore.isLoggedIn">
            {{ userStore.isLoggedIn ? '立即购票' : '请先登录' }}
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const exhibition = ref(null)
const quantity = ref(1)

const statusText = {
  'upcoming': '即将开始',
  'ongoing': '进行中',
  'ended': '已结束'
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const handlePurchase = async () => {
  try {
    const res = await axios.post('/api/orders', {
      userId: userStore.user.id,
      exhibitionId: exhibition.value.id,
      quantity: quantity.value
    })
    if (res.data.success) {
      ElMessage.success('下单成功！')
      router.push('/orders')
    } else {
      ElMessage.error(res.data.message)
    }
  } catch (e) {
    ElMessage.error('下单失败')
  }
}

onMounted(async () => {
  try {
    const res = await axios.get(`/api/exhibitions/${route.params.id}`)
    exhibition.value = res.data
  } catch (e) {
    console.error('加载漫展详情失败', e)
  }
})
</script>

<style scoped>
.detail-page {
  max-width: 1200px;
  margin: 0 auto;
}

.detail-header {
  position: relative;
  height: 400px;
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 30px;
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.header-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0,0,0,0.9), transparent);
  display: flex;
  align-items: flex-end;
  padding: 40px;
}

.header-content {
  max-width: 600px;
}

.detail-title {
  font-size: 36px;
  font-weight: bold;
  margin: 16px 0;
}

.detail-meta {
  display: flex;
  gap: 30px;
  color: var(--text-secondary);
}

.detail-meta span {
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-body {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 30px;
}

.detail-main {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.detail-main h2 {
  font-size: 20px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

.description {
  color: var(--text-secondary);
  line-height: 1.8;
}

.highlights {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.highlight-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: rgba(233, 69, 96, 0.1);
  border-radius: 12px;
}

.highlight-icon {
  font-size: 24px;
  color: var(--primary-color);
}

.purchase-card {
  position: sticky;
  top: 100px;
}

.price-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.price-label {
  color: var(--text-secondary);
}

.price-value {
  font-size: 32px;
  font-weight: bold;
  color: var(--primary-color);
}

.tickets-section,
.quantity-section,
.total-section {
  margin-bottom: 24px;
}

.tickets-section span,
.quantity-section span,
.total-section span:first-child {
  display: block;
  color: var(--text-secondary);
  margin-bottom: 12px;
}

.tickets-count {
  text-align: right;
  font-size: 12px;
  margin-top: 8px;
}

.quantity-section :deep(.el-input-number) {
  width: 100%;
}

.total-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 24px;
  border-top: 1px solid var(--border-color);
}

.total-price {
  font-size: 28px;
  font-weight: bold;
  color: var(--primary-color);
}
</style>
