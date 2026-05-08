<template>
  <div class="orders-page fade-in-up">
    <div class="page-header">
      <h1 class="page-title">我的订单</h1>
      <p class="page-subtitle">查看和管理您的漫展门票订单</p>
    </div>

    <div class="orders-list">
      <div v-for="order in orders" :key="order.id" class="order-card glass-card">
        <div class="order-header">
          <span class="order-no">订单号：{{ order.orderNo }}</span>
          <span class="order-status" :class="order.status">{{ statusText[order.status] }}</span>
        </div>

        <div class="order-content">
          <img :src="order.exhibition?.coverImage" class="order-image" />
          <div class="order-info">
            <h3 class="order-title">{{ order.exhibition?.title }}</h3>
            <p class="order-location"><el-icon><Location /></el-icon> {{ order.exhibition?.location }}</p>
            <p class="order-date"><el-icon><Calendar /></el-icon> {{ formatDate(order.exhibition?.startTime) }}</p>
            <p class="order-quantity">数量：{{ order.quantity }} 张</p>
          </div>
          <div class="order-price">
            <span class="price-label">总计</span>
            <span class="price-value">¥{{ order.totalAmount }}</span>
          </div>
        </div>

        <div class="order-footer">
          <span class="order-time">下单时间：{{ formatDateTime(order.createdAt) }}</span>
          <div class="order-actions">
            <el-button v-if="order.status === 'pending'" type="primary" @click="handlePay(order.orderNo)">立即支付</el-button>
            <el-button v-if="order.status === 'paid'" type="success" @click="showTicket(order)">查看票券</el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="orders.length === 0" description="暂无订单">
        <el-button type="primary" @click="$router.push('/exhibitions')">去逛逛</el-button>
      </el-empty>
    </div>

    <!-- 票券弹窗 -->
    <el-dialog v-model="ticketVisible" title="电子票券" width="400px" center>
      <div class="ticket-modal" v-if="currentTicket">
        <div class="ticket-header">
          <h3>{{ currentTicket.exhibition?.title }}</h3>
          <p class="ticket-location"><el-icon><Location /></el-icon> {{ currentTicket.exhibition?.location }}</p>
        </div>
        <div class="ticket-qr">
          <div class="qr-code">
            <svg class="qr-svg" viewBox="0 0 41 41" width="150" height="150">
              <!-- 定位图案 - 左上 -->
              <rect x="0" y="0" width="7" height="7" fill="#1a1a2e"/>
              <rect x="1" y="1" width="5" height="5" fill="white"/>
              <rect x="2" y="2" width="3" height="3" fill="#1a1a2e"/>
              <!-- 定位图案 - 右上 -->
              <rect x="34" y="0" width="7" height="7" fill="#1a1a2e"/>
              <rect x="35" y="1" width="5" height="5" fill="white"/>
              <rect x="36" y="2" width="3" height="3" fill="#1a1a2e"/>
              <!-- 定位图案 - 左下 -->
              <rect x="0" y="34" width="7" height="7" fill="#1a1a2e"/>
              <rect x="1" y="35" width="5" height="5" fill="white"/>
              <rect x="2" y="36" width="3" height="3" fill="#1a1a2e"/>
              <!-- 数据区域 -->
              <rect v-for="(cell, idx) in qrCells" :key="idx" 
                    :x="cell.x" :y="cell.y" width="1" height="1" 
                    :fill="cell.filled ? '#1a1a2e' : 'transparent'" />
            </svg>
          </div>
          <p class="ticket-no">{{ currentTicket.orderNo }}</p>
        </div>
        <div class="ticket-info">
          <div class="info-row">
            <span class="label">入场时间</span>
            <span class="value">{{ formatDate(currentTicket.exhibition?.startTime) }} - {{ formatDate(currentTicket.exhibition?.endTime) }}</span>
          </div>
          <div class="info-row">
            <span class="label">票数</span>
            <span class="value">{{ currentTicket.quantity }} 张</span>
          </div>
          <div class="info-row">
            <span class="label">持票人</span>
            <span class="value">{{ userStore.user?.nickname || userStore.user?.username }}</span>
          </div>
        </div>
        <div class="ticket-notice">
          <el-icon><Warning /></el-icon>
          <span>凭此二维码入场，请妥善保管</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const userStore = useUserStore()
const orders = ref([])
const ticketVisible = ref(false)
const currentTicket = ref(null)

const statusText = {
  'pending': '待支付',
  'paid': '已支付',
  'cancelled': '已取消'
}

// 基于字符串生成伪随机种子
const hashCode = (str) => {
  let hash = 0
  for (let i = 0; i < str.length; i++) {
    hash = ((hash << 5) - hash) + str.charCodeAt(i)
    hash |= 0
  }
  return hash
}

// 基于种子的伪随机数生成器
const seededRandom = (seed) => {
  const x = Math.sin(seed) * 10000
  return x - Math.floor(x)
}

// 生成二维码数据区域
const qrCells = computed(() => {
  if (!currentTicket.value) return []
  
  const cells = []
  const orderNo = currentTicket.value.orderNo || 'default'
  const baseSeed = hashCode(orderNo)
  
  // 避开定位图案区域的数据区域
  for (let y = 0; y < 41; y++) {
    for (let x = 0; x < 41; x++) {
      // 跳过左上定位图案
      if (x < 8 && y < 8) continue
      // 跳过右上定位图案
      if (x > 32 && y < 8) continue
      // 跳过左下定位图案
      if (x < 8 && y > 32) continue
      // 时序图案
      if (x === 6 || y === 6) {
        cells.push({ x, y, filled: (x + y) % 2 === 0 })
        continue
      }
      
      const seed = baseSeed + x * 100 + y
      const rand = seededRandom(seed)
      cells.push({ x, y, filled: rand > 0.55 })
    }
  }
  return cells
})

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const formatDateTime = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const handlePay = async (orderNo) => {
  try {
    const res = await axios.post(`/api/orders/${orderNo}/pay`)
    if (res.data.success) {
      ElMessage.success('支付成功！')
      const order = orders.value.find(o => o.orderNo === orderNo)
      if (order) order.status = 'paid'
    }
  } catch (e) {
    ElMessage.error('支付失败')
  }
}

const showTicket = (order) => {
  currentTicket.value = order
  ticketVisible.value = true
}

onMounted(async () => {
  if (!userStore.isLoggedIn) return
  try {
    const res = await axios.get(`/api/orders/user/${userStore.user.id}`)
    orders.value = res.data
  } catch (e) {
    console.error('加载订单失败', e)
  }
})
</script>

<style scoped>
.orders-page {
  max-width: 900px;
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

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.order-card {
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-color);
}

.order-no {
  color: var(--text-secondary);
  font-size: 14px;
}

.order-status {
  padding: 4px 16px;
  border-radius: 20px;
  font-size: 14px;
}

.order-status.pending {
  background: rgba(250, 173, 20, 0.2);
  color: #faad14;
}

.order-status.paid {
  background: rgba(82, 196, 26, 0.2);
  color: #52c41a;
}

.order-status.cancelled {
  background: rgba(128, 128, 128, 0.2);
  color: #808080;
}

.order-content {
  display: flex;
  gap: 24px;
  margin-bottom: 20px;
}

.order-image {
  width: 160px;
  height: 100px;
  object-fit: cover;
  border-radius: 12px;
}

.order-info {
  flex: 1;
}

.order-title {
  font-size: 18px;
  margin-bottom: 12px;
}

.order-location,
.order-date,
.order-quantity {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 6px;
}

.order-price {
  text-align: right;
}

.price-label {
  display: block;
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 8px;
}

.price-value {
  font-size: 28px;
  font-weight: bold;
  color: var(--primary-color);
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}

.order-time {
  color: var(--text-secondary);
  font-size: 14px;
}

.order-actions {
  display: flex;
  gap: 12px;
}

/* 票券弹窗样式 */
.ticket-modal {
  text-align: center;
}

.ticket-header h3 {
  font-size: 20px;
  margin-bottom: 8px;
  color: var(--text-primary);
}

.ticket-location {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 20px;
}

.ticket-qr {
  padding: 24px;
  background: linear-gradient(135deg, rgba(233, 69, 96, 0.1), rgba(233, 69, 96, 0.05));
  border-radius: 16px;
  margin-bottom: 20px;
}

.qr-code {
  display: inline-block;
  padding: 16px;
  background: white;
  border-radius: 8px;
}

.qr-pattern {
  display: grid;
  grid-template-columns: repeat(9, 1fr);
  gap: 2px;
  width: 120px;
  height: 120px;
}

.qr-cell {
  background: #eee;
  border-radius: 1px;
}

.qr-cell.filled {
  background: #1a1a2e;
}

.ticket-no {
  margin-top: 12px;
  font-family: monospace;
  font-size: 14px;
  color: var(--primary-color);
  letter-spacing: 1px;
}

.ticket-info {
  text-align: left;
  margin-bottom: 16px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px dashed var(--border-color);
}

.info-row .label {
  color: var(--text-secondary);
  font-size: 14px;
}

.info-row .value {
  font-size: 14px;
  font-weight: 500;
}

.ticket-notice {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  background: rgba(250, 173, 20, 0.1);
  border-radius: 8px;
  color: #faad14;
  font-size: 14px;
}
</style>
