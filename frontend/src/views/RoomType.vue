<template>
  <div class="page-container">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">房间类型管理</span>
          <el-button type="primary" @click="openDialog()">
            <el-icon><Plus /></el-icon>新增房型
          </el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-input v-model="searchName" placeholder="搜索房型名称" clearable style="width: 240px" @clear="loadData" @keyup.enter="loadData">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>

      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="照片" width="100">
          <template #default="{ row }">
            <el-image v-if="row.photoUrl" :src="row.photoUrl" :preview-src-list="[row.photoUrl]" fit="cover"
              style="width: 60px; height: 45px; border-radius: 4px" />
            <span v-else class="no-photo">暂无</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="类型名称" width="120" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="price" label="对外报价" width="120">
          <template #default="{ row }">
            <span class="price-text">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="capacity" label="容纳人数" width="100" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @change="loadData"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑房型' : '新增房型'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="类型名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入类型名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="房型照片">
          <el-upload
            class="photo-uploader"
            action="/api/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            accept="image/*"
          >
            <el-image v-if="form.photoUrl" :src="form.photoUrl" fit="cover" class="photo-preview" />
            <div v-else class="photo-placeholder">
              <el-icon :size="28"><Plus /></el-icon>
              <span>点击上传</span>
            </div>
          </el-upload>
          <div v-if="form.photoUrl" class="photo-actions">
            <el-button type="danger" link size="small" @click="form.photoUrl = ''">移除图片</el-button>
          </div>
        </el-form-item>
        <el-form-item label="对外报价" prop="price">
          <el-input-number v-model="form.price" :min="1" :precision="2" :step="10" style="width: 100%" />
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" :max="10" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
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
import { getRoomTypePage, addRoomType, updateRoomType, deleteRoomType } from '../api/roomType'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchName = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const editId = ref(null)

const form = reactive({
  name: '', description: '', photoUrl: '', price: 200, capacity: 2, status: 1
})

const rules = {
  name: [{ required: true, message: '请输入类型名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容纳人数', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getRoomTypePage({ pageNum: pageNum.value, pageSize: pageSize.value, name: searchName.value })
    tableData.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {} finally { loading.value = false }
}

const openDialog = (row) => {
  isEdit.value = !!row
  editId.value = row?.id || null
  Object.assign(form, row ? { ...row } : { name: '', description: '', photoUrl: '', price: 200, capacity: 2, status: 1 })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateRoomType(editId.value, form)
    } else {
      await addRoomType(form)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {} finally { submitLoading.value = false }
}

const beforeUpload = (file) => {
  const isImage = /^image\/(jpeg|png|gif|webp)$/.test(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('仅支持 JPG/PNG/GIF/WEBP 格式图片')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    form.photoUrl = res.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除房型「${row.name}」吗？`, '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    try {
      await deleteRoomType(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (e) {}
  }).catch(() => {})
}

onMounted(loadData)
</script>

<style scoped>
.page-container { min-height: 100%; }
.page-card { border-radius: 12px; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.card-title { font-size: 16px; font-weight: 600; color: #303133; }
.search-bar { display: flex; gap: 12px; margin-bottom: 16px; }
.price-text { color: #E6A23C; font-weight: 600; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
.no-photo { color: #c0c4cc; font-size: 12px; }
.photo-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  overflow: hidden;
  transition: border-color 0.3s;
  width: 180px;
  height: 120px;
}
.photo-uploader :deep(.el-upload:hover) {
  border-color: #409eff;
}
.photo-preview {
  width: 180px;
  height: 120px;
  display: block;
}
.photo-placeholder {
  width: 180px;
  height: 120px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8c939d;
  gap: 4px;
  font-size: 13px;
}
.photo-actions {
  margin-top: 4px;
}
</style>
