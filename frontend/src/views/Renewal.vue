<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="10">
        <el-card shadow="hover" class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">续房办理</span>
            </div>
          </template>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
            <el-form-item label="选择客人" prop="checkInId">
              <el-select v-model="form.checkInId" placeholder="选择在住客人" style="width: 100%" @change="onGuestChange" filterable>
                <el-option v-for="r in checkedInList" :key="r.id"
                  :label="`${r.roomNumber}号 - ${r.guestName} (余额¥${r.depositBalance})`" :value="r.id" />
              </el-select>
            </el-form-item>
            <el-form-item v-if="selectedRecord" label="客人信息">
              <div class="guest-info-box">
                <p>房间: <strong>{{ selectedRecord.roomNumber }}号</strong> ({{ selectedRecord.roomTypeName }})</p>
                <p>入住价格: <span class="price-text">¥{{ selectedRecord.checkInPrice }}/天</span></p>
                <p>已住天数: {{ selectedRecord.plannedDays }}天</p>
                <p>预计退房: {{ selectedRecord.expectedCheckoutTime }}</p>
                <p>押金余额: <span :class="['price-text', { 'low-balance': selectedRecord.depositBalance < 100 }]">¥{{ selectedRecord.depositBalance }}</span></p>
              </div>
            </el-form-item>
            <el-form-item label="续住天数" prop="extraDays">
              <el-input-number v-model="form.extraDays" :min="1" :max="365" style="width: 100%" @change="calcRenewal" />
            </el-form-item>
            <el-form-item v-if="renewalCalc.requiredDeposit" label="费用计算">
              <div class="deposit-info">
                <p>所需押金: ¥{{ renewalCalc.requiredDeposit }}</p>
                <p>当前余额: ¥{{ renewalCalc.depositBalance }}</p>
                <p v-if="renewalCalc.needTopUp" class="top-up-warning">
                  <el-icon><Warning /></el-icon>
                  需补缴: <span class="price-text" style="color: #F56C6C">¥{{ renewalCalc.extraDeposit }}</span>
                </p>
                <p v-else style="color: #67C23A">
                  <el-icon><CircleCheck /></el-icon> 押金余额充足，无需补缴
                </p>
              </div>
            </el-form-item>
            <el-form-item v-if="renewalCalc.needTopUp" label="补缴金额" prop="extraDeposit">
              <el-input-number v-model="form.extraDeposit" :min="renewalCalc.extraDeposit" :precision="2" :step="100" style="width: 100%" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitLoading" @click="handleSubmit" style="width: 100%">
                确认续房
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card shadow="hover" class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">当前在住客人</span>
            </div>
          </template>
          <el-table :data="checkedInList" stripe v-loading="listLoading" style="width: 100%">
            <el-table-column prop="roomNumber" label="房间号" width="80" />
            <el-table-column prop="roomTypeName" label="房型" width="80" />
            <el-table-column prop="guestName" label="客人姓名" width="80" />
            <el-table-column prop="plannedDays" label="入住天数" width="80" align="center" />
            <el-table-column prop="checkInPrice" label="房价/天" width="80">
              <template #default="{ row }">¥{{ row.checkInPrice }}</template>
            </el-table-column>
            <el-table-column prop="depositBalance" label="押金余额" width="90">
              <template #default="{ row }">
                <span :class="{ 'price-text': true, 'low-balance': row.depositBalance < 100 }">¥{{ row.depositBalance }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="expectedCheckoutTime" label="预计退房" width="150" />
            <el-table-column label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="isExpiringSoon(row) ? 'danger' : 'success'" size="small">
                  {{ isExpiringSoon(row) ? '即将到期' : '正常' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getCurrentCheckIns, renewRoom, calculateRenewal } from '../api/checkin'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const checkedInList = ref([])
const listLoading = ref(false)
const submitLoading = ref(false)
const selectedRecord = ref(null)
const formRef = ref(null)

const form = reactive({ checkInId: null, extraDays: 1, extraDeposit: 0 })
const renewalCalc = reactive({ requiredDeposit: 0, depositBalance: 0, extraDeposit: 0, needTopUp: false })

const rules = {
  checkInId: [{ required: true, message: '请选择客人', trigger: 'change' }],
  extraDays: [{ required: true, message: '请输入续住天数', trigger: 'blur' }]
}

const isExpiringSoon = (row) => {
  return dayjs(row.expectedCheckoutTime).diff(dayjs(), 'hour') < 24
}

const loadCheckedIn = async () => {
  listLoading.value = true
  try {
    const res = await getCurrentCheckIns()
    checkedInList.value = res.data
  } catch (e) {} finally { listLoading.value = false }
}

const onGuestChange = (id) => {
  selectedRecord.value = checkedInList.value.find(r => r.id === id)
  calcRenewal()
}

const calcRenewal = async () => {
  if (!form.checkInId || !form.extraDays) return
  try {
    const res = await calculateRenewal(form.checkInId, form.extraDays)
    Object.assign(renewalCalc, res.data)
    form.extraDeposit = res.data.needTopUp ? Number(res.data.extraDeposit) : 0
  } catch (e) {}
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    await renewRoom(form)
    ElMessage.success('续房成功')
    formRef.value?.resetFields()
    selectedRecord.value = null
    Object.assign(renewalCalc, { requiredDeposit: 0, depositBalance: 0, extraDeposit: 0, needTopUp: false })
    loadCheckedIn()
  } catch (e) {} finally { submitLoading.value = false }
}

onMounted(loadCheckedIn)
</script>

<style scoped>
.page-container { min-height: 100%; }
.page-card { border-radius: 12px; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.card-title { font-size: 16px; font-weight: 600; color: #303133; }
.price-text { color: #E6A23C; font-weight: 600; }
.low-balance { color: #F56C6C !important; }
.guest-info-box { background: #f5f7fa; padding: 12px 16px; border-radius: 8px; line-height: 2; font-size: 13px; }
.deposit-info { background: #f5f7fa; padding: 12px 16px; border-radius: 8px; line-height: 2; }
.top-up-warning { color: #F56C6C; font-weight: 600; }
</style>
