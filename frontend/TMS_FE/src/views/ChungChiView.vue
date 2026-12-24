<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, type UploadFile } from 'element-plus'
import { Download, Medal, Plus, Search } from '@element-plus/icons-vue'
import * as api from '../api/chungChi'

const loading = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const search = reactive<any>({ maCc: '', pageNumber: 1, pageSize: 10 })

const dialogVisible = ref(false)
const cap = reactive<any>({ dangKyId: null, nguoiKy: 'Hiệu trưởng' })
const dieuKien = ref<any>(null)
const capFile = ref<File | null>(null)

async function load() {
  loading.value = true
  try {
    const res: any = await api.searchChungChi({ ...search })
    rows.value = res?.items || []
    total.value = res?.totalElement || 0
  } finally {
    loading.value = false
  }
}
function openCap() {
  Object.assign(cap, { dangKyId: null, nguoiKy: 'Hiệu trưởng' })
  dieuKien.value = null
  capFile.value = null
  dialogVisible.value = true
}
async function kiemTra() {
  if (!cap.dangKyId) {
    ElMessage.warning('Nhập mã đăng ký')
    return
  }
  try {
    dieuKien.value = await api.kiemTraChungChi(cap.dangKyId)
  } catch { dieuKien.value = null }
}
function onPickFile(f: UploadFile) {
  capFile.value = f.raw || null
}
async function doCap() {
  if (!cap.dangKyId) return
  try {
    const res: any = await api.capChungChi(cap.dangKyId, cap.nguoiKy, capFile.value || undefined)
    ElMessage.success('Cấp chứng chỉ: ' + (res?.ma_cc || 'thành công'))
    dialogVisible.value = false
    await load()
  } catch { /* SP chặn khi chưa đủ điều kiện / đã cấp */ }
}
async function download(r: any) {
  try {
    const blob = await api.downloadChungChi(r.id)
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = (r.ma_cc || 'chung-chi') + '.pdf'
    a.click()
    URL.revokeObjectURL(url)
  } catch {
    ElMessage.error('Chứng chỉ chưa có file đính kèm')
  }
}

onMounted(load)
</script>

<template>
  <h3 class="page-title">Chứng chỉ</h3>
  <div class="page-toolbar">
    <el-input v-model="search.maCc" placeholder="Mã chứng chỉ" clearable style="width: 200px" @keyup.enter="load" />
    <el-button type="primary" :icon="Search" @click="() => { search.pageNumber = 1; load() }">Tìm</el-button>
    <el-button :icon="Plus" @click="openCap">Cấp chứng chỉ</el-button>
  </div>

  <el-table :data="rows" v-loading="loading" border stripe>
    <el-table-column prop="ma_cc" label="Mã CC" width="160" />
    <el-table-column prop="hoc_vien_ten" label="Học viên" min-width="160" />
    <el-table-column prop="ma_lop" label="Lớp" width="100" />
    <el-table-column prop="ngay_cap" label="Ngày cấp" width="120" align="center" />
    <el-table-column prop="xep_loai" label="Xếp loại" width="110" align="center" />
    <el-table-column prop="nguoi_ky" label="Người ký" width="140" />
    <el-table-column label="Thao tác" width="140" align="center">
      <template #default="{ row }">
        <el-button size="small" :icon="Download" @click="download(row)">Tải PDF</el-button>
      </template>
    </el-table-column>
  </el-table>
  <el-pagination style="margin-top: 12px; justify-content: flex-end" background layout="total, prev, pager, next"
    :total="total" :current-page="search.pageNumber" :page-size="search.pageSize"
    @current-change="(p: number) => { search.pageNumber = p; load() }" />

  <el-dialog v-model="dialogVisible" title="Cấp chứng chỉ" width="520px">
    <el-form label-width="120px">
      <el-form-item label="Mã đăng ký">
        <el-input v-model.number="cap.dangKyId" style="width: 160px" placeholder="dangKyId" />
        <el-button :icon="Medal" style="margin-left: 8px" @click="kiemTra">Kiểm tra điều kiện</el-button>
      </el-form-item>
      <el-alert v-if="dieuKien" :type="dieuKien.du_dieu_kien ? 'success' : 'warning'" :closable="false" style="margin-bottom: 12px"
        :title="dieuKien.ly_do" :description="`Điểm TK: ${dieuKien.diem_tk ?? '-'} · Vắng: ${dieuKien.so_buoi_vang}/${dieuKien.tong_so_buoi} (${dieuKien.ty_le_vang}%)`" />
      <el-form-item label="Người ký"><el-input v-model="cap.nguoiKy" /></el-form-item>
      <el-form-item label="File PDF">
        <el-upload :auto-upload="false" :show-file-list="true" :limit="1" accept="application/pdf" :on-change="onPickFile">
          <el-button>Chọn file (tuỳ chọn)</el-button>
        </el-upload>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">Huỷ</el-button>
      <el-button type="primary" :disabled="!dieuKien || !dieuKien.du_dieu_kien" @click="doCap">Cấp</el-button>
    </template>
  </el-dialog>
</template>
