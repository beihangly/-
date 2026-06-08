<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="logo">📚 图书管理系统</div>
      <el-menu mode="horizontal" :default-active="activeMenu" router background-color="#545c64" text-color="#fff" active-text-color="#ffd04b">
        <el-menu-item index="/home">首页</el-menu-item>
        <el-menu-item index="/books">图书列表</el-menu-item>
        <el-menu-item index="/borrows">我的借阅</el-menu-item>
        <el-menu-item v-if="userStore.role === 'ADMIN'" index="/admin/dashboard">管理后台</el-menu-item>
      </el-menu>
      <div class="user-info">
        <el-dropdown @command="handleCommand">
          <span class="el-dropdown-link">
            👤 {{ userStore.username }}
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const activeMenu = computed(() => '/' + route.path.split('/')[1])

async function handleCommand(cmd) {
  if (cmd === 'logout') {
    await request.post('/auth/logout')
    userStore.logout()
    router.push('/login')
  } else if (cmd === 'profile') {
    router.push('/user')
  }
}
</script>

<style scoped>
.header {
  display: flex;
  align-items: center;
  background: #545c64;
  padding: 0 20px;
}
.logo {
  color: #fff;
  font-size: 20px;
  font-weight: bold;
  margin-right: 30px;
  white-space: nowrap;
}
.el-menu { flex: 1; border-bottom: none; }
.user-info { color: #fff; cursor: pointer; }
.el-dropdown-link { display: flex; align-items: center; gap: 6px; background: rgba(255,255,255,0.15); padding: 6px 14px; border-radius: 20px; font-size: 14px; font-weight: bold; border: 1px solid rgba(255,255,255,0.3); transition: all 0.2s; }
.el-dropdown-link:hover { background: rgba(255,255,255,0.25); }
.layout { min-height: 100vh; }
.el-main { background: #f5f7fa; padding: 20px; }
</style>
