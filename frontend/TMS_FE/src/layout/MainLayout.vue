<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)

const menus = [
  { index: '/', title: 'Trang chủ', icon: 'HomeFilled' },
  { index: '/danh-muc', title: 'Danh mục', icon: 'Files' },
  { index: '/hoc-vien', title: 'Học viên', icon: 'User' },
  { index: '/giao-vien', title: 'Giáo viên', icon: 'Avatar' },
  { index: '/khoa-hoc', title: 'Khóa học', icon: 'Reading' },
  { index: '/lop-hoc', title: 'Lớp học', icon: 'School' },
  { index: '/dang-ky', title: 'Đăng ký học', icon: 'DocumentAdd' },
  { index: '/hoc-phi', title: 'Học phí', icon: 'Money' },
  { index: '/diem-danh', title: 'Điểm danh', icon: 'Checked' },
  { index: '/diem-thi', title: 'Điểm thi', icon: 'EditPen' },
  { index: '/chung-chi', title: 'Chứng chỉ', icon: 'Medal' },
]
</script>

<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" style="background: #304156; overflow-y: auto">
      <div style="height: 56px; display: flex; align-items: center; justify-content: center; color: #fff; font-weight: 700; font-size: 18px; letter-spacing: 1px">
        TMS
      </div>
      <el-menu :default-active="activeMenu" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
        <el-menu-item v-for="m in menus" :key="m.index" :index="m.index">
          <el-icon><component :is="m.icon" /></el-icon>
          <span>{{ m.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="display: flex; align-items: center; border-bottom: 1px solid #e4e7ed; background: #fff">
        <span style="font-weight: 600; font-size: 16px">Hệ thống Quản lý Trung tâm Đào tạo</span>
        <div class="flex-spacer" />
        <el-tag type="success" effect="plain">API: {{ apiBase }}</el-tag>
      </el-header>
      <el-main style="background: #f0f2f5">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script lang="ts">
export default {
  computed: {
    apiBase() {
      return import.meta.env.VITE_API_BASE || '/api'
    },
  },
}
</script>
