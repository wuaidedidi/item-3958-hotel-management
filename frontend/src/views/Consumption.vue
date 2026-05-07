<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="10">
        <el-card shadow="hover" class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">消费登记</span>
            </div>
          </template>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
            <el-form-item label="选择客人" prop="checkInId">
              <el-select v-model="form.checkInId" placeholder="选择在住客人" style="width: 100%" @change="onGuestChange" filterable>
                <el-option v-for="r in checkedInList" :key="r.id"
                  :label="`${r.roomNumber}号 - ${r.guestName} (余额¥${r.depositBalance})`" :value="r.id" />
              </el-select>
            </el-form-item>
            <el-form-item v-if="selectedRecord" label="押金余额">
              <span :class="['price-text', { 'low-balance': selectedRecord.depositBalance < 100 }]" style="font-size: 18px">
                ¥{{ selectedRecord.depositBalance }}
              </span>
            </el-form-item>
            <el-form-item label="消费类别" prop="category">
              <el-select v-model="form.category" placeholder="请选择消费类别" style="width: 100%">
                <el-option label="餐饮" value="DINING" />
                <el-option label="饮料" value="BEVERAGE" />
                <el-option label="其他" value="OTHER" />
              </el-select>
            </el-form-item>
            <el-form-item label="消费描述" prop="description">
              <el-input v-model="form.description" placeholder="如：中餐厅午餐、迷你吧饮料等" />
            </el-form-item>
            <el-form-item label="消费金额" prop="amount">
              <el-input-number v-model="form.amount" :min="0.01" :precision="2" :step="10" style="width: 100%" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitLoading" @click="handleSubmit" style="width: 100%">
                确认消费
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card shadow="hover" class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">消费记录</span>
              <div class="header-actions">
                <el-input v-model="searchRoom" placeholder="房间号" clearable style="width: 100px" @keyup.enter="loadRecords" />
                <el-select v-model="searchCategory" placeholder="类别" clearable style="width: 100px" @change="loadRecords">
                  <el-option label="餐饮" value="DINING" />
                  <el-option label="饮料" value="BEVERAGE" />
                  <el-option label="其他" value="OTHER" />
                </el-select>
                <el-button type="primary" size="small" @click="loadRecords">搜索</el-button>
              </div>
            </div>
          </template>
          <el-table :data="records" stripe v-loading="recordLoading" style="width: 100%">
            <el-table-column prop="roomNumber" label="房间号" width="80" />
            <el-table-column prop="guestName" label="客人" width="80" />
            <el-table-column prop="category" label="类别" width="80">
              <template #default="{ row }">
                <el-tag :type="categoryMap[row.category]?.type" size="small">{{ categoryMap[row.category]?.label }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" show-overflow-tooltip />
            <el-table-column prop="amount" label="金额" width="90">
              <template #default="{ row }">
                <span class="price-text">¥{{ row.amount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="消费时间" width="160" />
          </el-table>
          <div class="pagination-wrap">
            <el-pagination v-model:current-page="recPage" v-model:page-size="recSize" :total="recTotal"
              :page-sizes="[10, 20]" layout="total, prev, pager, next" @change="loadRecords" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getCurrentCheckIns, addConsumption } from '../api/checkin'
import { getConsumptionPage } from '../api/consumption'
import { ElMessage } from 'element-plus'

const categoryMap = {
  DINING: { label: '餐饮', type: 'warning' },
  BEVERAGE: { label: '饮料', type: 'success' },
  OTHER: { label: '其他', type: 'info' }
}

const checkedInList = ref([])
const selectedRecord = ref(null)
const submitLoading = ref(false)
const recordLoading = ref(false)
const records = ref([])
const recPage = ref(1)
const recSize = ref(10)
const recTotal = ref(0)
const searchRoom = ref('')
const searchCategory = ref('')
const formRef = ref(null)

const form = reactive({ checkInId: null, category: '', description: '', amount: 50 })

const rules = {
  checkInId: [{ required: true, message: '请选择客人', trigger: 'change' }],
  category: [{ required: true, message: '请选择消费类别', trigger: 'change' }],
  amount: [{ required: true, message: '请输入消费金额', trigger: 'blur' }]
}

const loadCheckedIn = async () => {
  try { const res = await getCurrentCheckIns(); checkedInList.value = res.data } catch (e) {}
}

const onGuestChange = (id) => {
  selectedRecord.value = checkedInList.value.find(r => r.id === id)
}

const loadRecords = async () => {
  recordLoading.value = true
  try {
    const res = await getConsumptionPage({
      pageNum: recPage.value, pageSize: recSize.value,
      roomNumber: searchRoom.value, category: searchCategory.value
    })
    records.value = res.data.records
    recTotal.value = Number(res.data.total)
  } catch (e) {} finally { recordLoading.value = false }
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    await addConsumption(form)
    ElMessage.success('消费登记成功')
    formRef.value?.resetFields()
    selectedRecord.value = null
    loadCheckedIn()
    loadRecords()
  } catch (e) {} finally { submitLoading.value = false }
}

onMounted(() => { loadCheckedIn(); loadRecords() })
</script>

<style scoped>
.page-container { min-height: 100%; }
.page-card { border-radius: 12px; }
.card-header { display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 8px; }
.card-title { font-size: 16px; font-weight: 600; color: #303133; }
.header-actions { display: flex; gap: 8px; align-items: center; }
.price-text { color: #E6A23C; font-weight: 600; }
.low-balance { color: #F56C6C !important; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
