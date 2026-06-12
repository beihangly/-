<template>
  <el-card>
    <template #header>
      <div style="display:flex;justify-content:space-between">
        <span><el-button @click="$router.push('/admin/dashboard')" size="small" style="margin-right:10px">← 返回</el-button>图书管理</span>
        <el-button type="primary" @click="showAdd">新增图书</el-button>
      </div>
    </template>
    <el-table :data="books" stripe empty-text="没有图书">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="书名" />
      <el-table-column prop="author" label="作者" width="120" />
      <el-table-column prop="isbn" label="ISBN" width="150" />
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column label="操作" width="180">
        <template #default="{row}">
          <el-button size="small" @click="showEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="书名"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="作者"><el-input v-model="form.author" /></el-form-item>
        <el-form-item label="ISBN"><el-input v-model="form.isbn" /></el-form-item>
        <el-form-item label="出版社"><el-input v-model="form.publisher" /></el-form-item>
        <el-form-item label="总数量"><el-input-number v-model="form.total" :min="0" /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="选择分类">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="简介"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/api/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const books = ref([])
const categories = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const form = ref({})

onMounted(() => { loadBooks(); loadCategories() })

async function loadBooks() {
  const res = await request.get('/books', { params: { pageNum: 1, pageSize: 100 } })
  books.value = res.data.records || []
}

async function loadCategories() {
  const res = await request.get('/categories')
  categories.value = res.data || []
}

function showAdd() {
  dialogTitle.value = '新增图书'
  isEdit.value = false
  form.value = { title: '', author: '', isbn: '', publisher: '', total: 1, categoryId: null, description: '' }
  dialogVisible.value = true
}

function showEdit(row) {
  dialogTitle.value = '编辑图书'
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

async function save() {
  if (isEdit.value) {
    await request.put('/books/' + form.value.id, form.value)
  } else {
    await request.post('/books', form.value)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadBooks()
}

async function del(id) {
  try {
    await ElMessageBox.confirm('确定删除该图书？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    await request.delete('/books/' + id)
    ElMessage.success('删除成功')
    loadBooks()
  } catch (e) { /* 取消 */ }
}
</script>
