<template>
  <el-card>
    <template #header><el-button @click="$router.push('/home')" size="small" style="margin-right:10px">← 返回</el-button>个人中心</template>
    <el-row :gutter="30">
      <el-col :span="12">
        <h4 style="margin-bottom:15px">基本信息</h4>
        <el-form :model="form" label-width="80px" style="max-width:400px">
          <el-form-item label="用户名"><el-input v-model="form.username" disabled /></el-form-item>
          <el-form-item label="角色"><el-tag>{{ form.role }}</el-tag></el-form-item>
          <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
          <el-form-item><el-button type="primary" @click="update">保存修改</el-button></el-form-item>
        </el-form>
      </el-col>
      <el-col :span="12">
        <h4 style="margin-bottom:15px">修改密码</h4>
        <el-form :model="pwdForm" :rules="pwdRules" ref="pwdRef" label-width="100px" style="max-width:400px">
          <el-form-item label="旧密码" prop="oldPassword">
            <el-input v-model="pwdForm.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="pwdForm.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
          </el-form-item>
          <el-form-item><el-button type="danger" @click="changePwd">修改密码</el-button></el-form-item>
        </el-form>
      </el-col>
    </el-row>
    <el-divider />
    <div style="text-align:center">
      <el-button type="danger" @click="logout">退出登录</el-button>
    </div>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import request from '@/api/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const form = ref({ username: '', nickname: '', role: '' })
const pwdRef = ref(null)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur', min: 6 }],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: (rule, value, callback) => { if (value !== pwdForm.newPassword) callback(new Error('两次密码不一致')); else callback() }, trigger: 'blur' }
  ]
}

onMounted(async () => {
  const res = await request.get('/auth/users/me')
  form.value = { username: res.data.username, nickname: res.data.nickname, role: res.data.role }
})

async function update() {
  await request.put('/auth/users/me', form.value)
  ElMessage.success('修改成功')
}

async function changePwd() {
  const valid = await pwdRef.value.validate().catch(() => false)
  if (!valid) return
  await request.put('/auth/users/me/password', { oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
  ElMessage.success('密码修改成功')
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
}

async function logout() {
  try { await request.post('/auth/logout') } catch (e) {}
  userStore.logout()
  router.push('/login')
}
</script>
