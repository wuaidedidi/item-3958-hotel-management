<template>
  <div class="dashboard">
    <div class="welcome-banner">
      <div class="welcome-text">
        <h2>欢迎回来，{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</h2>
        <p>{{ currentDate }}</p>
      </div>
      <el-icon :size="48" color="rgba(255,255,255,0.6)"><House /></el-icon>
    </div>

    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <div class="stat-card blue">
          <div class="stat-info">
            <p class="stat-label">客房总数</p>
            <h3 class="stat-value">{{ stats.totalRooms || 0 }}</h3>
          </div>
          <el-icon :size="36" class="stat-icon"><House /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card green">
          <div class="stat-info">
            <p class="stat-label">空闲房间</p>
            <h3 class="stat-value">{{ stats.available || 0 }}</h3>
          </div>
          <el-icon :size="36" class="stat-icon"><CircleCheck /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card orange">
          <div class="stat-info">
            <p class="stat-label">已入住</p>
            <h3 class="stat-value">{{ stats.occupied || 0 }}</h3>
          </div>
          <el-icon :size="36" class="stat-icon"><UserFilled /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card red">
          <div class="stat-info">
            <p class="stat-label">入住率</p>
            <h3 class="stat-value">{{ stats.occupancyRate || 0 }}%</h3>
          </div>
          <el-icon :size="36" class="stat-icon"><DataAnalysis /></el-icon>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="14">
        <el-card shadow="hover" class="content-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">各房型概览</span>
            </div>
          </template>
          <el-table :data="stats.roomTypeStats || []" stripe style="width: 100%">
            <el-table-column prop="name" label="房型名称" />
            <el-table-column prop="price" label="当前价格">
              <template #default="{ row }">
                <span class="price-text">¥{{ row.price }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="total" label="房间总数" align="center" />
            <el-table-column prop="occupied" label="已入住" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.occupied > 0" type="warning" size="small">{{ row.occupied }}</el-tag>
                <span v-else>0</span>
              </template>
            </el-table-column>
            <el-table-column prop="available" label="可用" align="center">
              <template #default="{ row }">
                <el-tag type="success" size="small">{{ row.available }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="hover" class="content-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">系统概览</span>
            </div>
          </template>
          <div class="overview-list">
            <div class="overview-item">
              <span class="overview-label">当前在住客人</span>
              <span class="overview-value">{{ stats.currentGuests || 0 }} 位</span>
            </div>
            <div class="overview-item">
              <span class="overview-label">维护中房间</span>
              <span class="overview-value">{{ stats.maintenance || 0 }} 间</span>
            </div>
            <div class="overview-item">
              <span class="overview-label">累计营收</span>
              <span class="overview-value price-text">¥{{ stats.totalRevenue || '0.00' }}</span>
            </div>
          </div>
        </el-card>

        <el-card shadow="hover" class="content-card" style="margin-top: 20px">
          <template #header>
            <div class="card-header">
              <span class="card-title">快捷操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="$router.push('/check-in')">
              <el-icon><UserFilled /></el-icon>办理入住
            </el-button>
            <el-button type="success" @click="$router.push('/checkout')">
              <el-icon><Wallet /></el-icon>办理退房
            </el-button>
            <el-button type="warning" @click="$router.push('/renewal')">
              <el-icon><Timer /></el-icon>续房办理
            </el-button>
            <el-button @click="$router.push('/consumption')">
              <el-icon><ShoppingCart /></el-icon>消费登记
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../store/user'
import { getDashboard } from '../api/statistics'
import dayjs from 'dayjs'

const userStore = useUserStore()
const stats = ref({})
const currentDate = dayjs().format('YYYY年MM月DD日 dddd')

const loadData = async () => {
  try {
    const res = await getDashboard()
    stats.value = res.data
  } catch (e) {}
}

onMounted(loadData)
</script>

<style scoped>
.dashboard {
  min-height: 100%;
}

.welcome-banner {
  background: linear-gradient(135deg, #409EFF, #337ecc);
  border-radius: 12px;
  padding: 28px 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.welcome-text h2 {
  color: #fff;
  font-size: 22px;
  margin-bottom: 6px;
}

.welcome-text p {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

.stat-cards {
  margin-bottom: 24px;
}

.stat-card {
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #fff;
  transition: transform 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
}

.stat-card.blue { background: linear-gradient(135deg, #409EFF, #337ecc); }
.stat-card.green { background: linear-gradient(135deg, #67C23A, #529b2e); }
.stat-card.orange { background: linear-gradient(135deg, #E6A23C, #b88230); }
.stat-card.red { background: linear-gradient(135deg, #F56C6C, #c45656); }

.stat-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
}

.stat-icon {
  opacity: 0.6;
}

.content-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.price-text {
  color: #E6A23C;
  font-weight: 600;
}

.overview-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.overview-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.overview-label {
  color: #606266;
  font-size: 14px;
}

.overview-value {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.quick-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.quick-actions .el-button {
  width: 100%;
  height: 44px;
  margin-left: 0 !important;
}
</style>
