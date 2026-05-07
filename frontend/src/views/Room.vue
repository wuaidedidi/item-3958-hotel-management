<template>
  <div class="page-container">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">房间管理</span>
          <el-button type="primary" @click="openDialog()">
            <el-icon><Plus /></el-icon>新增房间
          </el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-input v-model="searchNumber" placeholder="搜索房间号" clearable style="width: 180px" @keyup.enter="loadData" />
        <el-select v-model="searchTypeId" placeholder="房间类型" clearable style="width: 160px">
          <el-option v-for="t in roomTypes" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
        <el-select v-model="searchStatus" placeholder="房间状态" clearable style="width: 140px">
          <el-option label="空闲" value="AVAILABLE" />
          <el-option label="已入住" value="OCCUPIED" />
          <el-option label="维护中" value="MAINTENANCE" />
        </el-select>
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>

      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="roomNumber" label="房间号" width="100" />
        <el-table-column prop="roomTypeName" label="房间类型" width="120" />
        <el-table-column prop="floor" label="楼层" width="80" align="center" />
        <el-table-column prop="price" label="当前价格" width="110">
          <template #default="{ row }">
            <span class="price-text">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type" size="small">{{ statusMap[row.status]?.label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :total="total"
          :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper" @change="loadData" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑房间' : '新增房间'" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="房间号" prop="roomNumber">
          <el-input v-model="form.roomNumber" placeholder="请输入房间号" />
        </el-form-item>
        <el-form-item label="房间类型" prop="roomTypeId">
          <el-select v-model="form.roomTypeId" placeholder="请选择房间类型" style="width: 100%">
            <el-option v-for="t in roomTypes" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input-number v-model="form.floor" :min="1" :max="50" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="空闲" value="AVAILABLE" />
            <el-option label="已入住" value="OCCUPIED" />
            <el-option label="维护中" value="MAINTENANCE" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRoomPage, addRoom, updateRoom, deleteRoom } from '../api/room'
import { getRoomTypeList } from '../api/roomType'
import { ElMessage, ElMessageBox } from 'element-plus'

const statusMap = {
  AVAILABLE: { label: '空闲', type: 'success' },
  OCCUPIED: { label: '已入住', type: 'warning' },
  MAINTENANCE: { label: '维护中', type: 'danger' }
}

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const roomTypes = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchNumber = ref('')
const searchTypeId = ref(null)
const searchStatus = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const editId = ref(null)

const form = reactive({ roomNumber: '', roomTypeId: null, floor: 1, status: 'AVAILABLE', remark: '' })

const rules = {
  roomNumber: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  roomTypeId: [{ required: true, message: '请选择房间类型', trigger: 'change' }],
  floor: [{ required: true, message: '请输入楼层', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getRoomPage({
      pageNum: pageNum.value, pageSize: pageSize.value,
      roomNumber: searchNumber.value, roomTypeId: searchTypeId.value, status: searchStatus.value
    })
    tableData.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {} finally { loading.value = false }
}

const loadRoomTypes = async () => {
  try {
    const res = await getRoomTypeList()
    roomTypes.value = res.data
  } catch (e) {}
}

const resetSearch = () => {
  searchNumber.value = ''
  searchTypeId.value = null
  searchStatus.value = ''
  loadData()
}

const openDialog = (row) => {
  isEdit.value = !!row
  editId.value = row?.id || null
  Object.assign(form, row ? { roomNumber: row.roomNumber, roomTypeId: row.roomTypeId, floor: row.floor, status: row.status, remark: row.remark || '' }
    : { roomNumber: '', roomTypeId: null, floor: 1, status: 'AVAILABLE', remark: '' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) { await updateRoom(editId.value, form) }
    else { await addRoom(form) }
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {} finally { submitLoading.value = false }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除房间「${row.roomNumber}」吗？`, '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    try { await deleteRoom(row.id); ElMessage.success('删除成功'); loadData() } catch (e) {}
  }).catch(() => {})
}

onMounted(() => { loadData(); loadRoomTypes() })
</script>

<style scoped>
.page-container { min-height: 100%; }
.page-card { border-radius: 12px; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.card-title { font-size: 16px; font-weight: 600; color: #303133; }
.search-bar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.price-text { color: #E6A23C; font-weight: 600; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
