<template>
  <div>
    <!-- 公告栏 -->
    <el-card class="notice-card" v-if="notices.length > 0">
      <template #header>📢 最新公告</template>
      <div v-for="n in notices" :key="n.id" class="notice-item" @click="showNotice(n)" style="cursor:pointer;padding:4px 0;border-bottom:1px solid #eee">
        <strong>{{ n.title }}</strong>
        <span style="color:#999;font-size:12px;margin-left:10px">{{ n.createTime?.substring(0,10) }}</span>
      </div>
    </el-card>

    <!-- 搜索 -->
    <el-card style="margin-top:20px">
      <el-input v-model="keyword" placeholder="输入书名/作者/ISBN搜索" clearable @keyup.enter="search" style="width:400px">
        <template #append><el-button @click="search" :icon="Search">搜索</el-button></template>
      </el-input>
      <el-select v-model="categoryId" placeholder="全部分类" clearable style="width:150px;margin-left:10px" @change="search">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
    </el-card>

    <!-- 图书列表 -->
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="6" v-for="book in books" :key="book.id" style="margin-bottom:20px">
        <el-card :body-style="{ padding: '0' }" shadow="hover" @click="$router.push('/books/'+book.id)" style="cursor:pointer">
          <div style="padding:20px 14px 10px">
            <h4 style="margin-bottom:6px">{{ book.title }}</h4>
            <p style="color:#999;font-size:13px;margin-bottom:8px">{{ book.author }} / {{ book.publisher }}</p>
            <p style="color:#666;font-size:12px">ISBN: {{ book.isbn }}</p>
            <el-tag :type="book.stock > 0 ? 'success' : 'danger'" size="small" style="margin-top:6px">
              库存: {{ book.stock }}
            </el-tag>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-pagination v-if="total > 0" :total="total" :page-size="pageSize" :current-page="pageNum" layout="prev,pager,next" @current-change="loadBooks" style="margin-top:20px;justify-content:center" />

    <!-- 借阅排行榜 -->
    <el-card style="margin-top:20px" v-if="ranking.length > 0">
      <template #header>📊 借阅排行榜</template>
      <el-table :data="ranking" size="small" max-height="300">
        <el-table-column type="index" label="排名" width="60" />
        <el-table-column prop="title" label="书名" />
        <el-table-column prop="borrowCount" label="借阅量" width="100">
          <template #default="{row}">
            <el-tag type="primary">{{ row.borrowCount }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 公告详情弹窗 -->
    <el-dialog :title="noticeDetail.title" v-model="noticeVisible" width="500px">
      <p style="color:#999;font-size:12px;margin-bottom:10px">发布时间：{{ noticeDetail.createTime?.substring(0,16) }}</p>
      <div style="line-height:1.8">{{ noticeDetail.content }}</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/api/request'
import { Search } from '@element-plus/icons-vue'

const books = ref([])
const categories = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const keyword = ref('')
const categoryId = ref(null)
const notices = ref([])
const noticeVisible = ref(false)
const noticeDetail = ref({})
const ranking = ref([])

onMounted(() => {
  loadBooks()
  loadCategories()
  loadNotices()
  loadRanking()
})

async function loadBooks(page = 1) {
  pageNum.value = page
  const res = await request.get('/books', { params: { pageNum: page, pageSize: pageSize.value, keyword: keyword.value, categoryId: categoryId.value } })
  books.value = res.data.records
  total.value = res.data.total
}

async function loadCategories() {
  const res = await request.get('/categories')
  categories.value = res.data || []
}

async function loadNotices() {
  const res = await request.get('/notices', { params: { pageNum: 1, pageSize: 3 } })
  notices.value = (res.data && res.data.records) || []
}

function search() {
  loadBooks(1)
}

async function loadRanking() {
  try {
    const r = await request.get('/borrows/all', { params: { pageNum: 1, pageSize: 100 } })
    const records = (r.data && r.data.records) || []
    const map = {}
    records.forEach(item => { const t = item.bookTitle; map[t] = (map[t]||0)+1 })
    ranking.value = Object.entries(map).map(([title, count]) => ({ title, borrowCount: count }))
    ranking.value.sort((a,b) => b.borrowCount - a.borrowCount)
    ranking.value = ranking.value.slice(0, 10)
  } catch (e) { /* ignore */ }
}

function showNotice(n) {
  noticeDetail.value = n
  noticeVisible.value = true
}
</script>
