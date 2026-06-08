<template>
  <el-card>
    <template #header><el-button @click="$router.push('/admin/dashboard')" size="small" style="margin-right:10px">← 返回</el-button>用户管理</template>
    <el-table :data="users" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="role" label="角色" width="100">
        <template #default="{row}">
          <el-tag v-if="row.role === 'ADMIN'" type="danger">管理员</el-tag>
          <el-tag v-else-if="row.role === 'AUTHOR'" type="warning">作者</el-tag>
          <el-tag v-else>读者</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{row}">
          <el-switch :model-value="row.status === 1" @change="toggleStatus(row)" />
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/api/request'
import { ElMessage } from 'element-plus'

const users = ref([])

onMounted(() => load())

async function load() {
  const res = await request.get('/auth/users', { params: { pageNum: 1, pageSize: 100 } })
  users.value = res.data.records
}

async function toggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  await request.put('/auth/users/' + row.id + '/status', null, { params: { status: newStatus } })
  ElMessage.success('更新成功')
  load()
}
</script>
