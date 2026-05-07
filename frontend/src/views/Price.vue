<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="10">
        <el-card shadow="hover" class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">房价调整</span>
            </div>
          </template>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
            <el-form-item label="房间类型" prop="roomTypeId">
              <el-select v-model="form.roomTypeId" placeholder="请选择房间类型" style="width: 100%" @change="onTypeChange">
                <el-option v-for="t in roomTypes" :key="t.id" :label="`${t.name} (当前: ¥${t.price})`" :value="t.id" />
              </el-select>
            </el-form-item>
            <el-form-item v-if="currentPrice" label="当前价格">
              <span class="price-text" style="font-size: 18px">¥{{ currentPrice }}</span>
            </el-form-item>
            <el-form-item label="新价格" prop="newPrice">
              <el-input-number v-model="form.newPrice" :min="1" :precision="2" :step="10" style="width: 100%" />
            </el-form-item>
            <el-form-item label="调价原因" prop="reason">
              <el-input v-model="form.reason" type="textarea" :rows="3" placeholder="请输入调价原因" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确认调价</el-button>
            </el-form-item>
          </el-form>
          <el-alert type="info" :closable="false" show-icon style="margin-top: 16px">
            <template #title>
              <span>已入住客人不受调价影响，维持入住当天的价格</span>
            </template>
          </el-alert>
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card shadow="hover" class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">调价历史</span>
              <el-select v-model="historyTypeId" placeholder="按房型筛选" clearable style="width: 160px" @change="loadHistory">
                <el-option v-for="t in roomTypes" :key="t.id" :label="t.name" :value="t.id" />
              </el-select>
            </div>
          </template>
          <el-table :data="historyData" stripe v-loading="historyLoading" style="width: 100%">
            <el-table-column prop="roomTypeName" label="房间类型" width="100" />
            <el-table-column prop="oldPrice" label="调整前" width="90">
              <template #default="{ row }">¥{{ row.oldPrice }}</template>
            </el-table-column>
            <el-table-column prop="newPrice" label="调整后" width="90">
              <template #default="{ row }">
                <span class="price-text">¥{{ row.newPrice }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="reason" label="原因" show-overflow-tooltip />
            <el-table-column prop="operator" label="操作人" width="80" />
            <el-table-column prop="createdAt" label="调价时间" width="160" />
          </el-table>
          <div class="pagination-wrap">
            <el-pagination v-model:current-page="historyPage" v-model:page-size="historySize" :total="historyTotal"
              :page-sizes="[10, 20]" layout="total, prev, pager, next" @change="loadHistory" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRoomTypeList } from '../api/roomType'
import { adjustPrice, getPriceHistory } from '../api/price'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const roomTypes = ref([])
const currentPrice = ref(null)
const submitLoading = ref(false)
const historyLoading = ref(false)
const historyData = ref([])
const historyPage = ref(1)
const historySize = ref(10)
const historyTotal = ref(0)
const historyTypeId = ref(null)
const formRef = ref(null)

const form = reactive({ roomTypeId: null, newPrice: 100, reason: '' })

const rules = {
  roomTypeId: [{ required: true, message: '请选择房间类型', trigger: 'change' }],
  newPrice: [{ required: true, message: '请输入新价格', trigger: 'blur' }]
}

const onTypeChange = (val) => {
  const type = roomTypes.value.find(t => t.id === val)
  currentPrice.value = type?.price || null
}

const loadRoomTypes = async () => {
  try {
    const res = await getRoomTypeList()
    roomTypes.value = res.data
  } catch (e) {}
}

const loadHistory = async () => {
  historyLoading.value = true
  try {
    const res = await getPriceHistory({ pageNum: historyPage.value, pageSize: historySize.value, roomTypeId: historyTypeId.value })
    historyData.value = res.data.records
    historyTotal.value = Number(res.data.total)
  } catch (e) {} finally { historyLoading.value = false }
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    await adjustPrice(form, userStore.userInfo?.username || 'admin')
    ElMessage.success('调价成功')
    formRef.value?.resetFields()
    currentPrice.value = null
    loadRoomTypes()
    loadHistory()
  } catch (e) {} finally { submitLoading.value = false }
}

onMounted(() => { loadRoomTypes(); loadHistory() })
</script>

<style scoped>
.page-container { min-height: 100%; }
.page-card { border-radius: 12px; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.card-title { font-size: 16px; font-weight: 600; color: #303133; }
.price-text { color: #E6A23C; font-weight: 600; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
