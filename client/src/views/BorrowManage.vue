<template>
  <el-card>
    <template #header><el-button @click="$router.push('/home')" size="small" style="margin-right:10px">← 返回</el-button>我的借阅记录</template>
    <el-table :data="records" stripe empty-text="没有借阅记录">
      <el-table-column prop="bookTitle" label="图书名称" />
      <el-table-column label="借阅时间" width="180">
        <template #default="{row}">{{ row.borrowTime?.substring(0,16) }}</template>
      </el-table-column>
      <el-table-column label="应还时间" width="180">
        <template #default="{row}">{{ row.dueTime?.substring(0,16) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{row}">
          <el-tag v-if="row.status === 0" type="warning">借阅中</el-tag>
          <el-tag v-else-if="row.status === 1" type="success">已归还</el-tag>
          <el-tag v-else type="danger">已逾期</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{row}">
          <el-button v-if="row.status === 0" size="small" type="primary" @click="renewBook(row.id)">续借</el-button>
          <el-button v-if="row.status === 0" size="small" type="success" @click="returnBook(row.id)">还书</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :total="total" :page-size="pageSize" :current-page="pageNum" layout="prev,pager,next" @current-change="load" style="margin-top:20px;justify-content:center" />
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/api/request'
import { ElMessage } from 'element-plus'

const records = ref([])
const total = ref(0), pageNum = ref(1), pageSize = ref(10)

onMounted(() => load())

async function load(page = 1) {
  pageNum.value = page
  const res = await request.get('/borrows', { params: { pageNum: page, pageSize: pageSize.value } })
  records.value = res.data.records || []
  total.value = res.data.total
}

async function returnBook(id) {
  await request.put('/borrows/' + id + '/return')
  ElMessage.success('归还成功')
  load()
}

async function renewBook(id) {
  await request.put('/borrows/' + id + '/renew')
  ElMessage.success('续借成功（延期30天）')
  load()
}
</script>
