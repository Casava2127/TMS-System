import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import MainLayout from '../layout/MainLayout.vue'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: MainLayout,
    children: [
      { path: '', name: 'home', component: () => import('../views/HomeView.vue'), meta: { title: 'Trang chủ' } },
      { path: 'danh-muc', name: 'danh-muc', component: () => import('../views/DanhMucView.vue'), meta: { title: 'Danh mục dùng chung' } },
      { path: 'hoc-vien', name: 'hoc-vien', component: () => import('../views/HocVienView.vue'), meta: { title: 'Học viên' } },
      { path: 'giao-vien', name: 'giao-vien', component: () => import('../views/GiaoVienView.vue'), meta: { title: 'Giáo viên' } },
      { path: 'khoa-hoc', name: 'khoa-hoc', component: () => import('../views/KhoaHocView.vue'), meta: { title: 'Khóa học' } },
      { path: 'lop-hoc', name: 'lop-hoc', component: () => import('../views/LopHocView.vue'), meta: { title: 'Lớp học' } },
      { path: 'dang-ky', name: 'dang-ky', component: () => import('../views/DangKyView.vue'), meta: { title: 'Đăng ký học' } },
      { path: 'hoc-phi', name: 'hoc-phi', component: () => import('../views/HocPhiView.vue'), meta: { title: 'Học phí' } },
      { path: 'diem-danh', name: 'diem-danh', component: () => import('../views/DiemDanhView.vue'), meta: { title: 'Điểm danh' } },
      { path: 'diem-thi', name: 'diem-thi', component: () => import('../views/DiemThiView.vue'), meta: { title: 'Điểm thi' } },
      { path: 'chung-chi', name: 'chung-chi', component: () => import('../views/ChungChiView.vue'), meta: { title: 'Chứng chỉ' } },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.afterEach((to) => {
  const title = (to.meta?.title as string) || 'TMS'
  document.title = `TMS — ${title}`
})

export default router
