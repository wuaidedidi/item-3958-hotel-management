<template>
  <div class="page-container">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">查询统计</span>
        </div>
      </template>

      <div class="search-bar">
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期"
          end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 300px" />
        <el-select v-model="searchTypeId" placeholder="房间类型" clearable style="width: 160px">
          <el-option v-for="t in roomTypes" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
        <el-input v-model="searchRoom" placeholder="房间号" clearable style="width: 140px" />
        <el-button type="primary" @click="handleQuery">
          <el-icon><Search /></el-icon>查询
        </el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>

      <el-row :gutter="16" class="stat-row" v-if="queryResult">
        <el-col :span="8">
          <div class="mini-stat blue">
            <p class="mini-label">入住次数</p>
            <h3 class="mini-value">{{ queryResult.totalCheckIns }}</h3>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="mini-stat green">
            <p class="mini-label">房费收入</p>
            <h3 class="mini-value">¥{{ queryResult.totalIncome }}</h3>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="mini-stat orange">
            <p class="mini-label">消费收入</p>
            <h3 class="mini-value">¥{{ queryResult.totalConsumption }}</h3>
          </div>
        </el-col>
      </el-row>

      <el-table :data="queryResult?.records || []" stripe v-loading="loading" style="width: 100%" max-height="500">
        <el-table-column prop="roomNumber" label="房间号" width="80" />
        <el-table-column prop="roomTypeName" label="房型" width="90" />
        <el-table-column prop="guestName" label="客人" width="80" />
        <el-table-column prop="idCard" label="身份证号" width="170" show-overflow-tooltip />
        <el-table-column prop="checkInPrice" label="房价/天" width="85">
          <template #default="{ row }">¥{{ row.checkInPrice }}</template>
        </el-table-column>
        <el-table-column prop="plannedDays" label="天数" width="60" align="center" />
        <el-table-column prop="deposit" label="押金" width="90">
          <template #default="{ row }">¥{{ row.deposit }}</template>
        </el-table-column>
        <el-table-column prop="totalConsumption" label="消费" width="80">
          <template #default="{ row }">
            <span class="price-text">¥{{ row.totalConsumption }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'CHECKED_IN' ? 'success' : 'info'" size="small">
              {{ row.status === 'CHECKED_IN' ? '在住' : '已退' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkInTime" label="入住时间" width="155" />
        <el-table-column prop="actualCheckoutTime" label="退房时间" width="155">
          <template #default="{ row }">{{ row.actualCheckoutTime || '-' }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRoomTypeList } from '../api/roomType'
import { queryStatistics } from '../api/statistics'

const loading = ref(false)
const roomTypes = ref([])
const dateRange = ref(null)
const searchTypeId = ref(null)
const searchRoom = ref('')
const queryResult = ref(null)

const loadRoomTypes = async () => {
  try { const res = await getRoomTypeList(); roomTypes.value = res.data } catch (e) {}
}

const handleQuery = async () => {
  loading.value = true
  try {
    const params = {}
    if (dateRange.value) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    if (searchTypeId.value) params.roomTypeId = searchTypeId.value
    if (searchRoom.value) params.roomNumber = searchRoom.value
    const res = await queryStatistics(params)
    queryResult.value = res.data
  } catch (e) {} finally { loading.value = false }
}

const resetSearch = () => {
  dateRange.value = null
  searchTypeId.value = null
  searchRoom.value = ''
  queryResult.value = null
}

onMounted(() => { loadRoomTypes(); handleQuery() })
</script>

<style scoped>
.page-container { min-height: 100%; }
.page-card { border-radius: 12px; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.card-title { font-size: 16px; font-weight: 600; color: #303133; }
.search-bar { display: flex; gap: 12px; margin-bottom: 20px; flex-wrap: wrap; }
.price-text { color: #E6A23C; font-weight: 600; }

.stat-row { margin-bottom: 20px; }
.mini-stat { padding: 16px 20px; border-radius: 10px; color: #fff; }
.mini-stat.blue { background: linear-gradient(135deg, #409EFF, #337ecc); }
.mini-stat.green { background: linear-gradient(135deg, #67C23A, #529b2e); }
.mini-stat.orange { background: linear-gradient(135deg, #E6A23C, #b88230); }
.mini-label { font-size: 13px; opacity: 0.9; margin-bottom: 4px; }
.mini-value { font-size: 24px; font-weight: 700; }
</style>
