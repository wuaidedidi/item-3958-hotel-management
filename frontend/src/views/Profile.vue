<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover" class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">个人信息</span>
            </div>
          </template>
          <div class="profile-avatar">
            <el-avatar :size="80" class="avatar-big">
              {{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}
            </el-avatar>
            <div class="avatar-info">
              <h3>{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</h3>
              <el-tag :type="userStore.userInfo?.role === 'ADMIN' ? 'danger' : 'primary'" size="small">
                {{ userStore.userInfo?.role === 'ADMIN' ? '管理员' : '普通用户' }}
              </el-tag>
            </div>
          </div>
          <el-form ref="profileRef" :model="profileForm" :rules="profileRules" label-width="80px" style="margin-top: 24px">
            <el-form-item label="用户名">
              <el-input :model-value="userStore.userInfo?.username" disabled />
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号（选填）" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱（选填）" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="profileLoading" @click="handleUpdateProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="hover" class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">修改密码</span>
            </div>
          </template>
          <el-form ref="passwordRef" :model="passwordForm" :rules="passwordRules" label-width="90px">
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入当前密码" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码（至少6位）" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="pwdLoading" @click="handleChangePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '../store/user'
import { updateUser, changePassword, getUserById } from '../api/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const profileRef = ref(null)
const passwordRef = ref(null)
const profileLoading = ref(false)
const pwdLoading = ref(false)

const profileForm = reactive({ nickname: '', phone: '', email: '' })
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const validatePhone = (rule, value, callback) => {
  if (!value) { callback(); return }
  if (!/^1[3-9]\d{9}$/.test(value)) { callback(new Error('手机号格式不正确')) }
  else { callback() }
}

const validateEmail = (rule, value, callback) => {
  if (!value) { callback(); return }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) { callback(new Error('邮箱格式不正确')) }
  else { callback() }
}

const validateConfirm = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) { callback(new Error('两次输入的密码不一致')) }
  else { callback() }
}

const profileRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ validator: validatePhone, trigger: 'blur' }],
  email: [{ validator: validateEmail, trigger: 'blur' }]
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const loadProfile = () => {
  if (userStore.userInfo) {
    profileForm.nickname = userStore.userInfo.nickname || ''
    profileForm.phone = userStore.userInfo.phone || ''
    profileForm.email = userStore.userInfo.email || ''
  }
}

const handleUpdateProfile = async () => {
  const valid = await profileRef.value?.validate().catch(() => false)
  if (!valid) return
  profileLoading.value = true
  try {
    await updateUser(userStore.userInfo.id, {
      nickname: profileForm.nickname,
      phone: profileForm.phone || null,
      email: profileForm.email || null
    })
    userStore.updateUserInfo({
      nickname: profileForm.nickname,
      phone: profileForm.phone,
      email: profileForm.email
    })
    ElMessage.success('个人信息更新成功')
  } catch (e) {} finally { profileLoading.value = false }
}

const handleChangePassword = async () => {
  const valid = await passwordRef.value?.validate().catch(() => false)
  if (!valid) return
  pwdLoading.value = true
  try {
    await changePassword(userStore.userInfo.id, {
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordRef.value?.resetFields()
  } catch (e) {} finally { pwdLoading.value = false }
}

onMounted(loadProfile)
</script>

<style scoped>
.page-container { min-height: 100%; }
.page-card { border-radius: 12px; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.card-title { font-size: 16px; font-weight: 600; color: #303133; }

.profile-avatar { display: flex; align-items: center; gap: 20px; padding: 16px; background: #f5f7fa; border-radius: 12px; }
.avatar-big { background: linear-gradient(135deg, #409EFF, #337ecc); color: #fff; font-size: 28px; font-weight: 700; }
.avatar-info h3 { font-size: 18px; color: #303133; margin-bottom: 6px; }
</style>
