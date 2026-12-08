<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand">
        <div class="brand-logo">静</div>
        <div>
          <div class="brand-name">静舍自习室</div>
          <div class="brand-sub">管理后台</div>
        </div>
      </div>

      <el-menu
        :default-active="activeMenu"
        router
        class="menu"
        background-color="#132b28"
        text-color="#a9c3bf"
        active-text-color="#4fd1c5"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon><span>工作台</span>
        </el-menu-item>
        <el-menu-item index="/store">
          <el-icon><Shop /></el-icon><span>门店管理</span>
        </el-menu-item>
        <el-menu-item index="/area">
          <el-icon><Grid /></el-icon><span>区域管理</span>
        </el-menu-item>
        <el-menu-item index="/seat">
          <el-icon><Coordinate /></el-icon><span>座位管理</span>
        </el-menu-item>
        <el-menu-item index="/reservation">
          <el-icon><Tickets /></el-icon><span>预约管理</span>
        </el-menu-item>
      </el-menu>

      <div class="aside-footer">Spring Boot 3 · Vue 3</div>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-title">{{ pageTitle }}</div>
        <div class="header-right">
          <span class="admin-name">{{ adminName }}</span>
          <el-dropdown @command="handleCommand">
            <span class="avatar">管</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const adminName = localStorage.getItem('admin_name') || '管理员'

const activeMenu = computed(() => route.path)
const pageTitle = computed(() => route.meta.title || '')

const handleCommand = command => {
  if (command !== 'logout') return
  ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
    .then(() => {
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_name')
      router.push('/login')
    })
    .catch(() => {})
}
</script>

<style scoped>
.layout {
  height: 100%;
}

.aside {
  background: #132b28;
  display: flex;
  flex-direction: column;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 22px 20px;
}

.brand-logo {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, #4fd1c5, #2f9e8f);
  color: #0b1f1c;
  font-weight: 700;
  font-size: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.brand-name {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 1px;
}

.brand-sub {
  color: #6f8f8a;
  font-size: 12px;
  margin-top: 2px;
}

.menu {
  border-right: none;
  flex: 1;
}

.menu :deep(.el-menu-item) {
  margin: 4px 12px;
  border-radius: 10px;
}

.menu :deep(.el-menu-item.is-active) {
  background: rgba(79, 209, 197, 0.12);
}

.aside-footer {
  padding: 16px 20px;
  color: #4d6b66;
  font-size: 12px;
}

.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 2px 12px rgba(15, 46, 43, 0.05);
  z-index: 1;
}

.header-title {
  font-size: 17px;
  font-weight: 600;
  color: #12302c;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-name {
  color: #45605c;
  font-size: 14px;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #e6f6f3;
  color: #2f9e8f;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.main {
  padding: 20px;
  background: #f2f6f5;
}
</style>
