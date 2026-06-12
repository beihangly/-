<template>
  <el-card>
    <template #header>
      <div style="display:flex;justify-content:space-between">
        <span><el-button @click="$router.push('/admin/dashboard')" size="small" style="margin-right:10px">← 返回</el-button>公告管理</span>
        <el-button type="primary" @click="showAdd">发布公告</el-button>
      </div>
    </template>
    <el-table :data="notices" stripe empty-text="没有公告">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="publisherName" label="发布者" width="120" />
      <el-table-column label="发布时间" width="180">
        <template #default="{row}">{{ row.createTime?.substring(0,16) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{row}">
          <el-button size="small" @click="showEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="form" label-width="60px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="5" /></el-form-item>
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

const notices = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const form = ref({})

onMounted(() => load())

async function load() {
  const res = await request.get('/notices', { params: { pageNum: 1, pageSize: 100 } })
  notices.value = res.data.records || []
}

function showAdd() {
  dialogTitle.value = '发布公告'
  isEdit.value = false
  form.value = { title: '', content: '' }
  dialogVisible.value = true
}

function showEdit(row) {
  dialogTitle.value = '编辑公告'
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

async function save() {
  if (isEdit.value) {
    await request.put('/notices/' + form.value.id, form.value)
  } else {
    await request.post('/notices', form.value)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

async function del(id) {
  try {
    await ElMessageBox.confirm('确定删除该公告？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    await request.delete('/notices/' + id)
    ElMessage.success('删除成功')
    load()
  } catch (e) { /* 取消 */ }
}
</script>
