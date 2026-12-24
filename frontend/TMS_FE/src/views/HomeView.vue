<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const modules = [
  { path: '/danh-muc', title: 'Danh mục', desc: 'CRUD + chống trùng (SIGNAL)', done: true },
  { path: '/hoc-vien', title: 'Học viên', desc: 'Search, phân trang, import/export, ảnh', done: true },
  { path: '/giao-vien', title: 'Giáo viên', desc: 'Trạng thái + ràng buộc', done: true },
  { path: '/khoa-hoc', title: 'Khóa học', desc: 'RowMapper + sanitize XSS', done: true },
  { path: '/lop-hoc', title: 'Lớp học', desc: 'Master-detail + JSON_TABLE', done: true },
  { path: '/dang-ky', title: 'Đăng ký', desc: 'Transaction đa bảng', done: true },
  { path: '/hoc-phi', title: 'Học phí', desc: 'Thanh toán + báo cáo', done: true },
  { path: '/diem-danh', title: 'Điểm danh', desc: 'Ghi batch + upsert', done: true },
  { path: '/diem-thi', title: 'Điểm thi', desc: 'Tính toán + xếp loại', done: true },
  { path: '/chung-chi', title: 'Chứng chỉ', desc: 'Điều kiện cấp + file PDF', done: true },
]
</script>

<template>
  <el-card shadow="never" style="margin-bottom: 16px">
    <h2 style="margin: 0 0 8px">Hệ thống Quản lý Trung tâm Đào tạo (TMS)</h2>
    <p style="margin: 0; color: #606266">
      Kiến trúc: Vue 3 + Element Plus · Spring Boot (Controller → Service → Stored Procedure) · MySQL 8.
      Chọn một module ở menu bên trái để bắt đầu.
    </p>
  </el-card>

  <el-row :gutter="16">
    <el-col v-for="m in modules" :key="m.path" :span="6" style="margin-bottom: 16px">
      <el-card shadow="hover" style="cursor: pointer; height: 120px" @click="router.push(m.path)">
        <div style="display: flex; justify-content: space-between; align-items: center">
          <b>{{ m.title }}</b>
          <el-tag :type="m.done ? 'success' : 'info'" size="small">
            {{ m.done ? 'Đã có UI' : 'Sắp có' }}
          </el-tag>
        </div>
        <p style="color: #909399; font-size: 13px; margin-top: 10px">{{ m.desc }}</p>
      </el-card>
    </el-col>
  </el-row>
</template>
