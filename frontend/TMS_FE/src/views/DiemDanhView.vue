<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Check, Loading } from '@element-plus/icons-vue'
import { batchDiemDanh, theoBuoi } from '../api/diemDanh'
import { searchDangKy } from '../api/dangKy'
import { refLopHoc } from '../api/refs'

const TT = [
  { v: 'CO_MAT', l: 'Có mặt' },
  { v: 'VANG', l: 'Vắng' },
  { v: 'TRE', l: 'Trễ' },
]
const lopOpts = ref<any[]>([])
const sel = reactive<any>({ lopHocId: null, buoiSo: 1, ngay: '' })
const rows = ref<any[]>([])
const loading = ref(false)
const saving = ref(false)

async function loadDanhSach() {
  if (!sel.lopHocId) {
    ElMessage.warning('Chọn lớp trước')
    return
  }
  loading.value = true
  try {
    const dk: any = await searchDangKy({ lopHocId: sel.lopHocId, pageNumber: 1, pageSize: 500 })
    const hvs = (dk?.items || []).filter((x: any) => x.trang_thai !== 'HUY')
    const existing: any[] = (await theoBuoi(sel.lopHocId, sel.buoiSo)) || []
    const map = new Map(existing.map((e: any) => [e.hoc_vien_id, e]))
    rows.value = hvs.map((x: any) => {
      const e = map.get(x.hoc_vien_id)
      return {
        hocVienId: x.hoc_vien_id,
        hoTen: x.hoc_vien_ten,
        trangThai: e?.trang_thai || 'CO_MAT',
        ghiChu: e?.ghi_chu || '',
      }
    })
  } finally {
    loading.value = false
  }
}

async function save() {
  if (!sel.lopHocId || rows.value.length === 0) {
    ElMessage.warning('Chưa có danh sách để lưu')
    return
  }
  saving.value = true
  try {
    await batchDiemDanh({
      lopHocId: sel.lopHocId,
      buoiSo: sel.buoiSo,
      ngay: sel.ngay || null,
      danhSach: rows.value.map((r) => ({ hocVienId: r.hocVienId, trangThai: r.trangThai, ghiChu: r.ghiChu })),
    })
    ElMessage.success('Lưu điểm danh thành công')
  } catch { /* interceptor */ } finally {
    saving.value = false
  }
}

onMounted(async () => {
  lopOpts.value = ((await refLopHoc()) as any)?.items || []
})
</script>

<template>
  <h3 class="page-title">Điểm danh</h3>
  <div class="page-toolbar">
    <el-select v-model="sel.lopHocId" filterable placeholder="Chọn lớp" style="width: 240px">
      <el-option v-for="l in lopOpts" :key="l.id" :label="l.ma_lop + ' - ' + l.ten_kh" :value="l.id" />
    </el-select>
    <span>Buổi</span>
    <el-input-number v-model="sel.buoiSo" :min="1" />
    <el-date-picker v-model="sel.ngay" type="date" value-format="YYYY-MM-DD" placeholder="Ngày học" style="width: 160px" />
    <el-button type="primary" :icon="Loading" @click="loadDanhSach">Tải danh sách</el-button>
    <el-button type="success" :icon="Check" :loading="saving" :disabled="rows.length === 0" @click="save">Lưu điểm danh</el-button>
  </div>

  <el-table :data="rows" v-loading="loading" border stripe>
    <el-table-column type="index" label="#" width="50" />
    <el-table-column prop="hoTen" label="Học viên" min-width="180" />
    <el-table-column label="Trạng thái" width="260">
      <template #default="{ row }">
        <el-radio-group v-model="row.trangThai">
          <el-radio-button v-for="t in TT" :key="t.v" :value="t.v">{{ t.l }}</el-radio-button>
        </el-radio-group>
      </template>
    </el-table-column>
    <el-table-column label="Ghi chú" min-width="180">
      <template #default="{ row }"><el-input v-model="row.ghiChu" size="small" /></template>
    </el-table-column>
  </el-table>
  <el-empty v-if="rows.length === 0" description="Chọn lớp + buổi rồi bấm 'Tải danh sách'" />
</template>
