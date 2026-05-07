<template>
  <div class="page-container">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">结账退房</span>
        </div>
      </template>

      <div class="search-bar">
        <el-select v-model="selectedCheckIn" placeholder="选择在住客人进行结账" style="width: 400px" filterable @change="loadPreview">
          <el-option v-for="r in checkedInList" :key="r.id"
            :label="`${r.roomNumber}号 - ${r.guestName} (${r.roomTypeName})`" :value="r.id" />
        </el-select>
      </div>

      <div v-if="preview" class="checkout-detail">
        <el-row :gutter="24">
          <el-col :span="12">
            <div class="info-section">
              <h3 class="section-title">客人信息</h3>
              <div class="info-grid">
                <div class="info-item"><span class="label">客人姓名</span><span class="value">{{ preview.record.guestName }}</span></div>
                <div class="info-item"><span class="label">身份证号</span><span class="value">{{ preview.record.idCard }}</span></div>
                <div class="info-item"><span class="label">房间号</span><span class="value">{{ preview.record.roomNumber }}号</span></div>
                <div class="info-item"><span class="label">房间类型</span><span class="value">{{ preview.record.roomTypeName }}</span></div>
                <div class="info-item"><span class="label">入住时间</span><span class="value">{{ preview.record.checkInTime }}</span></div>
                <div class="info-item"><span class="label">入住天数</span><span class="value">{{ preview.record.plannedDays }}天</span></div>
                <div class="info-item"><span class="label">入住价格</span><span class="value price-text">¥{{ preview.record.checkInPrice }}/天</span></div>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-section">
              <h3 class="section-title">费用结算</h3>
              <div class="cost-breakdown">
                <div class="cost-item">
                  <span>房费 (¥{{ preview.record.checkInPrice }} × {{ preview.record.plannedDays }}天)</span>
                  <span class="cost-value">¥{{ preview.roomCharge }}</span>
                </div>
                <div class="cost-item">
                  <span>消费总额</span>
                  <span class="cost-value">¥{{ preview.totalConsumption }}</span>
                </div>
                <div class="cost-item cost-total">
                  <span>费用合计</span>
                  <span class="cost-value">¥{{ preview.totalCost }}</span>
                </div>
                <el-divider />
                <div class="cost-item">
                  <span>缴纳押金</span>
                  <span class="cost-value">¥{{ preview.deposit }}</span>
                </div>
                <div class="cost-item refund-item">
                  <span>应退还金额</span>
                  <span class="cost-value refund-value">¥{{ preview.refund }}</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>

        <div v-if="preview.consumptions && preview.consumptions.length" class="consumption-section">
          <h3 class="section-title">消费明细</h3>
          <el-table :data="preview.consumptions" stripe size="small" style="width: 100%">
            <el-table-column prop="category" label="类别" width="80">
              <template #default="{ row }">
                <el-tag :type="categoryMap[row.category]?.type" size="small">{{ categoryMap[row.category]?.label }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" />
            <el-table-column prop="amount" label="金额" width="100">
              <template #default="{ row }">¥{{ row.amount }}</template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间" width="160" />
          </el-table>
        </div>

        <div class="checkout-actions">
          <el-button type="primary" size="large" :loading="checkoutLoading" @click="handleCheckout">
            <el-icon><Wallet /></el-icon>确认结账退房
          </el-button>
        </div>
      </div>

      <el-empty v-else description="请选择一位在住客人进行结账" />
    </el-card>

    <el-dialog v-model="resultVisible" title="结账完成" width="460px" :close-on-click-modal="false">
      <div v-if="checkoutResult" class="result-content">
        <el-result icon="success" title="结账成功">
          <template #sub-title>
            <div class="result-detail">
              <p>客人: <strong>{{ checkoutResult.record.guestName }}</strong></p>
              <p>房间: <strong>{{ checkoutResult.record.roomNumber }}号</strong></p>
              <p>房费: ¥{{ checkoutResult.roomCharge }}</p>
              <p>消费: ¥{{ checkoutResult.totalConsumption }}</p>
              <p>总计: ¥{{ checkoutResult.totalCost }}</p>
              <p>押金: ¥{{ checkoutResult.deposit }}</p>
              <p class="refund-highlight">退还金额: <span class="price-text" style="font-size: 22px">¥{{ checkoutResult.refund }}</span></p>
            </div>
          </template>
        </el-result>
      </div>
      <template #footer>
        <el-button type="primary" @click="resultVisible = false; selectedCheckIn = null; preview = null; loadCheckedIn()">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCurrentCheckIns, getCheckOutPreview, checkOut } from '../api/checkin'
import { ElMessage, ElMessageBox } from 'element-plus'

const categoryMap = {
  DINING: { label: '餐饮', type: 'warning' },
  BEVERAGE: { label: '饮料', type: 'success' },
  OTHER: { label: '其他', type: 'info' }
}

const checkedInList = ref([])
const selectedCheckIn = ref(null)
const preview = ref(null)
const checkoutLoading = ref(false)
const resultVisible = ref(false)
const checkoutResult = ref(null)

const loadCheckedIn = async () => {
  try { const res = await getCurrentCheckIns(); checkedInList.value = res.data } catch (e) {}
}

const loadPreview = async (id) => {
  if (!id) { preview.value = null; return }
  try {
    const res = await getCheckOutPreview(id)
    preview.value = res.data
  } catch (e) {}
}

const handleCheckout = () => {
  ElMessageBox.confirm(
    `确认为客人「${preview.value.record.guestName}」(${preview.value.record.roomNumber}号房)办理结账退房？\n应退还押金: ¥${preview.value.refund}`,
    '确认结账', { confirmButtonText: '确认结账', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    checkoutLoading.value = true
    try {
      const res = await checkOut(selectedCheckIn.value)
      checkoutResult.value = res.data
      resultVisible.value = true
      ElMessage.success('结账成功')
    } catch (e) {} finally { checkoutLoading.value = false }
  }).catch(() => {})
}

onMounted(loadCheckedIn)
</script>

<style scoped>
.page-container { min-height: 100%; }
.page-card { border-radius: 12px; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.card-title { font-size: 16px; font-weight: 600; color: #303133; }
.search-bar { margin-bottom: 24px; }
.checkout-detail { animation: fadeIn 0.3s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }

.info-section { margin-bottom: 24px; }
.section-title { font-size: 15px; font-weight: 600; color: #303133; margin-bottom: 16px; padding-bottom: 8px; border-bottom: 2px solid #409EFF; display: inline-block; }
.info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.info-item { display: flex; flex-direction: column; background: #f5f7fa; padding: 10px 14px; border-radius: 8px; }
.info-item .label { font-size: 12px; color: #909399; margin-bottom: 4px; }
.info-item .value { font-size: 14px; color: #303133; font-weight: 500; }

.cost-breakdown { background: #f5f7fa; padding: 16px; border-radius: 8px; }
.cost-item { display: flex; justify-content: space-between; padding: 8px 0; font-size: 14px; }
.cost-value { font-weight: 600; }
.cost-total { font-size: 15px; font-weight: 600; color: #303133; border-top: 1px dashed #dcdfe6; padding-top: 12px; }
.refund-item { background: #ecf5ff; margin: 0 -16px; padding: 12px 16px; border-radius: 8px; }
.refund-value { color: #409EFF; font-size: 18px; }

.price-text { color: #E6A23C; font-weight: 600; }
.consumption-section { margin-top: 24px; }
.checkout-actions { margin-top: 24px; text-align: center; }
.checkout-actions .el-button { min-width: 200px; height: 48px; font-size: 16px; }

.result-content { text-align: center; }
.result-detail { line-height: 2; font-size: 14px; }
.refund-highlight { margin-top: 8px; font-weight: 600; }
</style>
