<template>
  <el-card v-loading="loading">
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <span>图书详情</span>
        <el-button @click="$router.back()">返回</el-button>
      </div>
    </template>
    <el-descriptions :column="2" border v-if="book">
      <el-descriptions-item label="书名">{{ book.title }}</el-descriptions-item>
      <el-descriptions-item label="作者">{{ book.author }}</el-descriptions-item>
      <el-descriptions-item label="ISBN">{{ book.isbn }}</el-descriptions-item>
      <el-descriptions-item label="出版社">{{ book.publisher }}</el-descriptions-item>
      <el-descriptions-item label="库存">{{ book.stock }} / {{ book.total }}</el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag :type="book.stock > 0 ? 'success' : 'danger'">{{ book.stock > 0 ? '可借阅' : '已借完' }}</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="简介" :span="2">{{ book.description || '暂无简介' }}</el-descriptions-item>
    </el-descriptions>
    <el-button type="primary" @click="borrow" :disabled="!book || book.stock <= 0" style="margin-top:20px">立即借阅</el-button>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/api/request'
import { ElMessage } from 'element-plus'

const route = useRoute()
const book = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await request.get('/books/' + route.params.id)
    book.value = res.data
  } finally { loading.value = false }
})

async function borrow() {
  await request.post('/borrows', null, { params: { bookId: book.value.id } })
  ElMessage.success('借阅成功')
  const res = await request.get('/books/' + route.params.id)
  book.value = res.data
}
</script>
