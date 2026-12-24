<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { CircleClose, DocumentAdd, Refresh, Search } from '@element-plus/icons-vue'
import * as api from '../api/dangKy'
import { refHocVien, refLopHoc } from '../api/refs'

const loading = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const search = reactive<any>({ lopHocId: null, trangThai: '', pageNumber: 1, pageSize: 10 })

const hvOpts = ref<any[]>([])
const lopOpts = ref<any[]>([])

const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const form = reactive<any>({ hocVienId: null, lopHocId: null })
const rules: FormRules = {
  hocVienId: [{ required: true, message: 'Chọn học viên', trigger: 'change' }],
  lopHocId: [{ required: true, message: 'Chọn lớp', trigger: 'change' }],
}

function money(v: any) {
  return v == null ? '' : Number(v).toLocaleString('vi-VN')
}

async function load() {
  loading.value = true
  try {
    const res: any = await api.searchDangKy({ ...search })
    rows.value = res?.items || []
    total.value = res?.totalElement || 0
  } finally {
    loading.value = false
  }
}
function openCreate() {
  Object.assign(form, { hocVienId: null, lopHocId: null })
  dialogVisible.value = true
}
async function submit() {
  if (!formRef.value) return
  await formRef.value.validate(async (ok) => {
    if (!ok) return
    try {
      await api.enroll({ ...form })
      ElMessage.success('Đăng ký thành công')
      dialogVisible.value = false
      await load()
    } catch { /* SP chặn trùng/đủ sĩ số */ }
  })
}
async function huy(r: any) {
  try {
    await ElMessageBox.confirm(`Huỷ đăng ký của "${r.hoc_vien_ten}" (lớp ${r.ma_lop})?`, 'Xác nhận', { type: 'warning' })
  } catch { return }
  try {
    await api.huyDangKy(r.id)
    ElMessage.success('Đã huỷ')
    await load()
  } catch { /* SP chặn khi đã thanh toán */ }
}

onMounted(async () => {
  hvOpts.value = ((await refHocVien()) as any)?.items || []
  lopOpts.value = ((await refLopHoc()) as any)?.items || []
  await load()
})
</script>

<template>
  <h3 class="page-title">Đăng ký học</h3>
  <div class="page-toolbar">
    <el-select v-model="search.lopHocId" clearable placeholder="Lớp" style="width: 180px">
      <el-option v-for="l in lopOpts" :key="l.id" :label="l.ma_lop + ' - ' + l.ten_kh" :value="l.id" />
    </el-select>
    <el-select v-model="search.trangThai" clearable placeholder="Trạng thái" style="width: 150px">
      <el-option value="DANG_HOC" label="Đang học" />
      <el-option value="HOAN_THANH" label="Hoàn thành" />
      <el-option value="HUY" label="Đã huỷ" />
    </el-select>
    <el-button type="primary" :icon="Search" @click="() => { search.pageNumber = 1; load() }">Tìm</el-button>
    <el-button :icon="DocumentAdd" @click="openCreate">Đăng ký mới</el-button>
    <el-button :icon="Refresh" @click="load">Tải lại</el-button>
  </div>

  <el-table :data="rows" v-loading="loading" border stripe>
    <el-table-column prop="hoc_vien_ten" label="Học viên" min-width="150" />
    <el-table-column prop="ma_lop" label="Lớp" width="100" />
    <el-table-column prop="ngay_dk" label="Ngày ĐK" width="160" />
    <el-table-column label="Học phí" width="130" align="right">
      <template #default="{ row }">{{ money(row.so_tien_da_thu) }}/{{ money(row.so_tien_phai_thu) }}</template>
    </el-table-column>
    <el-table-column prop="trang_thai" label="Trạng thái" width="120" align="center" />
    <el-table-column label="Thao tác" width="120" align="center">
      <template #default="{ row }">
        <el-button size="small" type="danger" :icon="CircleClose" :disabled="row.trang_thai === 'HUY'" @click="huy(row)">Huỷ</el-button>
      </template>
    </el-table-column>
  </el-table>
  <el-pagination style="margin-top: 12px; justify-content: flex-end" background layout="total, prev, pager, next"
    :total="total" :current-page="search.pageNumber" :page-size="search.pageSize"
    @current-change="(p: number) => { search.pageNumber = p; load() }" />

  <el-dialog v-model="dialogVisible" title="Đăng ký học" width="520px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="Học viên" prop="hocVienId">
        <el-select v-model="form.hocVienId" filterable style="width: 100%">
          <el-option v-for="h in hvOpts" :key="h.id" :label="h.ma_hv + ' - ' + h.ho_ten" :value="h.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="Lớp" prop="lopHocId">
        <el-select v-model="form.lopHocId" filterable style="width: 100%">
          <el-option v-for="l in lopOpts" :key="l.id" :label="l.ma_lop + ' - ' + l.ten_kh" :value="l.id" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">Huỷ</el-button>
      <el-button type="primary" @click="submit">Đăng ký</el-button>
    </template>
  </el-dialog>
</template>
