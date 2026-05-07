<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="10">
        <el-card shadow="hover" class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">办理入住</span>
            </div>
          </template>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
            <el-form-item label="客人姓名" prop="guestName">
              <el-input v-model="form.guestName" placeholder="请输入客人姓名" />
            </el-form-item>
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="form.idCard" placeholder="请输入身份证号" maxlength="18" />
            </el-form-item>
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入联系电话（选填）" />
            </el-form-item>
            <el-form-item label="房间类型">
              <el-select v-model="selectedType" placeholder="筛选房间类型" clearable style="width: 100%" @change="loadAvailableRooms">
                <el-option v-for="t in roomTypes" :key="t.id" :label="`${t.name} (¥${t.price}/天)`" :value="t.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="选择房间" prop="roomId">
              <el-select v-model="form.roomId" placeholder="请选择空闲房间" style="width: 100%" @change="onRoomChange">
                <el-option v-for="r in availableRooms" :key="r.id"
                  :label="`${r.roomNumber}号 (${r.roomTypeName} ¥${r.price}/天)`" :value="r.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="入住天数" prop="plannedDays">
              <el-input-number v-model="form.plannedDays" :min="1" :max="365" style="width: 100%" @change="calcDeposit" />
            </el-form-item>
            <el-form-item label="押金" required>
              <div class="deposit-box">
                <div class="deposit-amount">
                  <span class="deposit-symbol">¥</span>
                  <span class="deposit-value">{{ depositInfo.deposit || '0.00' }}</span>
                </div>
                <div v-if="depositInfo.price > 0" class="deposit-detail">
                  <span>计算明细：¥{{ depositInfo.price }} × 1.5 × {{ form.plannedDays }}天</span>
                </div>
                <div v-else class="deposit-detail deposit-hint">
                  <span>请先选择房间和入住天数，系统将自动计算押金</span>
                </div>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitLoading" @click="handleSubmit" style="width: 100%">
                确认入住
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card shadow="hover" class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">入住记录</span>
              <div class="header-actions">
                <el-select v-model="searchStatus" placeholder="状态" clearable style="width: 120px" @change="loadRecords">
                  <el-option label="在住" value="CHECKED_IN" />
                  <el-option label="已退房" value="CHECKED_OUT" />
                </el-select>
                <el-input v-model="searchGuest" placeholder="客人姓名" clearable style="width: 130px" @keyup.enter="loadRecords" />
                <el-button type="primary" size="small" @click="loadRecords">搜索</el-button>
              </div>
            </div>
          </template>
          <el-table :data="records" stripe v-loading="recordLoading" style="width: 100%" max-height="500">
            <el-table-column prop="roomNumber" label="房间号" width="70" />
            <el-table-column prop="roomTypeName" label="房型" width="80" />
            <el-table-column prop="guestName" label="客人" width="70" />
            <el-table-column prop="idCard" label="身份证" width="160" show-overflow-tooltip />
            <el-table-column prop="checkInPrice" label="房价" width="80">
              <template #default="{ row }">¥{{ row.checkInPrice }}</template>
            </el-table-column>
            <el-table-column prop="plannedDays" label="天数" width="55" align="center" />
            <el-table-column label="押金" width="80">
              <template #default="{ row }">¥{{ row.deposit }}</template>
            </el-table-column>
            <el-table-column label="余额" width="80">
              <template #default="{ row }">
                <span :class="{ 'price-text': true, 'low-balance': row.depositBalance < 100 }">¥{{ row.depositBalance }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="75" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 'CHECKED_IN' ? 'success' : 'info'" size="small">
                  {{ row.status === 'CHECKED_IN' ? '在住' : '已退' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="checkInTime" label="入住时间" width="150" />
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
import { getRoomTypeList } from '../api/roomType'
import { getAvailableRooms } from '../api/room'
import { checkIn, getCheckInPage } from '../api/checkin'
import { ElMessage } from 'element-plus'

const roomTypes = ref([])
const availableRooms = ref([])
const selectedType = ref(null)
const submitLoading = ref(false)
const recordLoading = ref(false)
const records = ref([])
const recPage = ref(1)
const recSize = ref(10)
const recTotal = ref(0)
const searchStatus = ref('')
const searchGuest = ref('')
const formRef = ref(null)

const form = reactive({ guestName: '', idCard: '', phone: '', roomId: null, plannedDays: 1 })
const depositInfo = reactive({ price: 0, deposit: 0 })

const validatePhone = (rule, value, callback) => {
  if (!value) { callback(); return }
  if (!/^1[3-9]\d{9}$/.test(value)) { callback(new Error('手机号格式不正确')) }
  else { callback() }
}

const rules = {
  guestName: [{ required: true, message: '请输入客人姓名', trigger: 'blur' }],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/, message: '身份证号格式不正确', trigger: 'blur' }
  ],
  phone: [{ validator: validatePhone, trigger: 'blur' }],
  roomId: [{ required: true, message: '请选择房间', trigger: 'change' }],
  plannedDays: [{ required: true, message: '请输入入住天数', trigger: 'blur' }]
}

const loadRoomTypes = async () => {
  try { const res = await getRoomTypeList(); roomTypes.value = res.data } catch (e) {}
}

const loadAvailableRooms = async () => {
  try {
    const res = await getAvailableRooms(selectedType.value)
    availableRooms.value = res.data
    form.roomId = null
    depositInfo.price = 0
    depositInfo.deposit = 0
  } catch (e) {}
}

const onRoomChange = (roomId) => {
  const room = availableRooms.value.find(r => r.id === roomId)
  if (room) {
    depositInfo.price = room.price
    calcDeposit()
  }
}

const calcDeposit = () => {
  if (depositInfo.price && form.plannedDays) {
    depositInfo.deposit = (depositInfo.price * 1.5 * form.plannedDays).toFixed(2)
  }
}

const loadRecords = async () => {
  recordLoading.value = true
  try {
    const res = await getCheckInPage({
      pageNum: recPage.value, pageSize: recSize.value,
      status: searchStatus.value, guestName: searchGuest.value
    })
    records.value = res.data.records
    recTotal.value = Number(res.data.total)
  } catch (e) {} finally { recordLoading.value = false }
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (!depositInfo.deposit || Number(depositInfo.deposit) <= 0) {
    ElMessage.warning('请先选择房间并确认押金金额')
    return
  }
  submitLoading.value = true
  try {
    await checkIn(form)
    ElMessage.success('入住登记成功')
    formRef.value?.resetFields()
    depositInfo.price = 0
    depositInfo.deposit = 0
    selectedType.value = null
    availableRooms.value = []
    loadRecords()
    loadAvailableRooms()
  } catch (e) {} finally { submitLoading.value = false }
}

onMounted(() => { loadRoomTypes(); loadAvailableRooms(); loadRecords() })
</script>

<style scoped>
.page-container { min-height: 100%; }
.page-card { border-radius: 12px; }
.card-header { display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 8px; }
.card-title { font-size: 16px; font-weight: 600; color: #303133; }
.header-actions { display: flex; gap: 8px; align-items: center; }
.price-text { color: #E6A23C; font-weight: 600; }
.low-balance { color: #F56C6C !important; }
.deposit-box { background: linear-gradient(135deg, #fdf6ec 0%, #fef0e0 100%); border: 1px solid #f5deb3; padding: 16px; border-radius: 10px; width: 100%; }
.deposit-amount { display: flex; align-items: baseline; gap: 2px; }
.deposit-symbol { font-size: 18px; font-weight: 700; color: #E6A23C; }
.deposit-value { font-size: 28px; font-weight: 700; color: #E6A23C; letter-spacing: 1px; }
.deposit-detail { margin-top: 8px; font-size: 13px; color: #909399; line-height: 1.8; }
.deposit-hint { font-style: italic; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
