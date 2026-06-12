<template>
  <div>
    <el-card>
      <el-input v-model="keyword" placeholder="搜索书名/作者/ISBN" clearable @keyup.enter="search" style="width:400px">
        <template #append><el-button @click="search">搜索</el-button></template>
      </el-input>
    </el-card>
    <el-table :data="books" style="margin-top:20px" stripe empty-text="没有图书">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="书名" />
      <el-table-column prop="author" label="作者" width="120" />
      <el-table-column prop="publisher" label="出版社" width="150" />
      <el-table-column prop="isbn" label="ISBN" width="150" />
      <el-table-column label="库存" width="80">
        <template #default="{ row }">
          <el-tag :type="row.stock > 0 ? 'success' : 'danger'">{{ row.stock }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" @click="$router.push('/books/'+row.id)">详情</el-button>
          <el-button size="small" type="primary" @click="borrowBook(row.id)" v-if="row.stock > 0">借阅</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :total="total" :page-size="pageSize" :current-page="pageNum" layout="prev,pager,next" @current-change="load" style="margin-top:20px;justify-content:center" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/api/request'
import { ElMessage } from 'element-plus'

const books = ref([])
const total = ref(0), pageNum = ref(1), pageSize = ref(10), keyword = ref('')

onMounted(() => load())

async function load(page = 1) {
  pageNum.value = page
  const res = await request.get('/books', { params: { pageNum: page, pageSize: pageSize.value, keyword: keyword.value } })
  books.value = res.data.records || []
  total.value = res.data.total
}

function search() { load(1) }

async function borrowBook(bookId) {
  try {
    await request.post('/borrows', null, { params: { bookId } })
    ElMessage.success('借阅成功')
    load()
  } catch (e) { /* 错误在拦截器处理 */ }
}
</script>
