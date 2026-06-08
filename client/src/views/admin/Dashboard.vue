<template>
  <el-card>
    <template #header>🔗 快捷入口</template>
    <el-row :gutter="15">
      <el-col :span="8">
        <el-button @click="$router.push('/admin/books')" type="primary" style="width:100%;height:60px;font-size:16px">📖 图书管理</el-button>
      </el-col>
      <el-col :span="8">
        <el-button @click="$router.push('/admin/users')" type="success" style="width:100%;height:60px;font-size:16px">👤 用户管理</el-button>
      </el-col>
      <el-col :span="8">
        <el-button @click="$router.push('/admin/notices')" type="warning" style="width:100%;height:60px;font-size:16px">📢 公告管理</el-button>
      </el-col>
    </el-row>
  </el-card>
</template>

