<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Delete, Document, Plus, Refresh, Search } from '@element-plus/icons-vue'
import * as api from '../api/lopHoc'
import { refDanhMuc, refGiaoVien, refKhoaHoc } from '../api/refs'

const THU = [
  { v: 2, l: 'Thứ 2' }, { v: 3, l: 'Thứ 3' }, { v: 4, l: 'Thứ 4' },
  { v: 5, l: 'Thứ 5' }, { v: 6, l: 'Thứ 6' }, { v: 7, l: 'Thứ 7' }, { v: 8, l: 'Chủ nhật' },
]

const loading = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const search = reactive<any>({ maLop: '', khoaHocId: null, pageNumber: 1, pageSize: 10 })

const khoaOpts = ref<any[]>([])
const gvOpts = ref<any[]>([])
const caOpts = ref<any[]>([])
const phongOpts = ref<any[]>([])

const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const form = reactive<any>({ khoaHocId: null, giaoVienId: null, phongHocId: null, ngayKhaiGiang: '', siSoMax: 20, lichHoc: [] as any[] })
const rules: FormRules = {
  khoaHocId: [{ required: true, message: 'Chọn khóa học', trigger: 'change' }],
  giaoVienId: [{ required: true, message: 'Chọn giáo viên', trigger: 'change' }],
}

const detailVisible = ref(false)
const detail = ref<any>({ lop: null, lichHoc: [] })

function thuLabel(v: number) {
  return THU.find((t) => t.v === v)?.l || v
}

async function load() {
  loading.value = true
  try {
    const res: any = await api.searchLopHoc({ ...search })
    rows.value = res?.items || []
    total.value = res?.totalElement || 0
  } finally {
    loading.value = false
  }
}
function openCreate() {
  Object.assign(form, { khoaHocId: null, giaoVienId: null, phongHocId: null, ngayKhaiGiang: '', siSoMax: 20, lichHoc: [{ thu: 2, caHocId: null, phongId: null }] })
  dialogVisible.value = true
}
function addLich() {
  form.lichHoc.push({ thu: 2, caHocId: null, phongId: null })
}
function removeLich(i: number) {
  form.lichHoc.splice(i, 1)
}
async function submit() {
  if (!formRef.value) return
  await formRef.value.validate(async (ok) => {
    if (!ok) return
    try {
      await api.createLopHoc({ ...form })
      ElMessage.success('Tạo lớp thành công')
      dialogVisible.value = false
      await load()
    } catch { /* interceptor */ }
  })
}
async function openDetail(r: any) {
  const d: any = await api.detailLopHoc(r.id)
  detail.value = d || { lop: null, lichHoc: [] }
  detailVisible.value = true
}

onMounted(async () => {
  khoaOpts.value = (await refKhoaHoc()) || []
  gvOpts.value = (await refGiaoVien()) || []
  caOpts.value = (await refDanhMuc('CA_HOC')) || []
  phongOpts.value = (await refDanhMuc('PHONG_HOC')) || []
  await load()
})
</script>

<template>
  <h3 class="page-title">Lớp học</h3>
  <div class="page-toolbar">
    <el-input v-model="search.maLop" placeholder="Mã lớp" clearable style="width: 150px" @keyup.enter="load" />
    <el-select v-model="search.khoaHocId" clearable placeholder="Khóa học" style="width: 200px">
      <el-option v-for="k in khoaOpts" :key="k.id" :label="k.tenKh" :value="k.id" />
    </el-select>
    <el-button type="primary" :icon="Search" @click="() => { search.pageNumber = 1; load() }">Tìm</el-button>
    <el-button :icon="Plus" @click="openCreate">Thêm lớp</el-button>
    <el-button :icon="Refresh" @click="load">Tải lại</el-button>
  </div>

  <el-table :data="rows" v-loading="loading" border stripe>
    <el-table-column prop="ma_lop" label="Mã lớp" width="100" />
    <el-table-column prop="ten_kh" label="Khóa học" min-width="160" />
    <el-table-column prop="giao_vien_ten" label="Giáo viên" min-width="140" />
    <el-table-column prop="ngay_khai_giang" label="Khai giảng" width="120" align="center" />
    <el-table-column label="Sĩ số" width="90" align="center">
      <template #default="{ row }">{{ row.si_so }}/{{ row.si_so_max }}</template>
    </el-table-column>
    <el-table-column prop="trang_thai" label="Trạng thái" width="120" align="center" />
    <el-table-column label="Thao tác" width="140" align="center">
      <template #default="{ row }">
        <el-button size="small" :icon="Document" @click="openDetail(row)">Chi tiết</el-button>
      </template>
    </el-table-column>
  </el-table>
  <el-pagination style="margin-top: 12px; justify-content: flex-end" background layout="total, prev, pager, next"
    :total="total" :current-page="search.pageNumber" :page-size="search.pageSize"
    @current-change="(p: number) => { search.pageNumber = p; load() }" />

  <!-- Tạo lớp -->
  <el-dialog v-model="dialogVisible" title="Thêm lớp học" width="680px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="Khóa học" prop="khoaHocId">
        <el-select v-model="form.khoaHocId" style="width: 100%">
          <el-option v-for="k in khoaOpts" :key="k.id" :label="k.tenKh" :value="k.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="Giáo viên" prop="giaoVienId">
        <el-select v-model="form.giaoVienId" style="width: 100%">
          <el-option v-for="g in gvOpts" :key="g.id" :label="g.ho_ten" :value="g.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="Phòng học">
        <el-select v-model="form.phongHocId" clearable style="width: 100%">
          <el-option v-for="p in phongOpts" :key="p.id" :label="p.ten" :value="p.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="Khai giảng">
        <el-date-picker v-model="form.ngayKhaiGiang" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
      <el-form-item label="Sĩ số tối đa"><el-input-number v-model="form.siSoMax" :min="1" /></el-form-item>
      <el-divider>Lịch học</el-divider>
      <div v-for="(l, i) in form.lichHoc" :key="i" style="display: flex; gap: 8px; margin-bottom: 8px">
        <el-select v-model="l.thu" placeholder="Thứ" style="width: 120px">
          <el-option v-for="t in THU" :key="t.v" :label="t.l" :value="t.v" />
        </el-select>
        <el-select v-model="l.caHocId" placeholder="Ca học" style="width: 180px">
          <el-option v-for="c in caOpts" :key="c.id" :label="c.ten" :value="c.id" />
        </el-select>
        <el-select v-model="l.phongId" placeholder="Phòng" clearable style="width: 150px">
          <el-option v-for="p in phongOpts" :key="p.id" :label="p.ten" :value="p.id" />
        </el-select>
        <el-button type="danger" :icon="Delete" circle @click="removeLich(i)" />
      </div>
      <el-button :icon="Plus" @click="addLich">Thêm buổi lịch</el-button>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">Huỷ</el-button>
      <el-button type="primary" @click="submit">Lưu</el-button>
    </template>
  </el-dialog>

  <!-- Chi tiết -->
  <el-dialog v-model="detailVisible" title="Chi tiết lớp học" width="640px">
    <el-descriptions v-if="detail.lop" :column="2" border>
      <el-descriptions-item label="Mã lớp">{{ detail.lop.ma_lop }}</el-descriptions-item>
      <el-descriptions-item label="Khóa học">{{ detail.lop.ten_kh }}</el-descriptions-item>
      <el-descriptions-item label="Giáo viên">{{ detail.lop.giao_vien_ten }}</el-descriptions-item>
      <el-descriptions-item label="Khai giảng">{{ detail.lop.ngay_khai_giang }}</el-descriptions-item>
      <el-descriptions-item label="Sĩ số">{{ detail.lop.si_so }}/{{ detail.lop.si_so_max }}</el-descriptions-item>
      <el-descriptions-item label="Trạng thái">{{ detail.lop.trang_thai }}</el-descriptions-item>
    </el-descriptions>
    <h4>Lịch học</h4>
    <el-table :data="detail.lichHoc" border size="small">
      <el-table-column label="Thứ" width="120"><template #default="{ row }">{{ thuLabel(row.thu) }}</template></el-table-column>
      <el-table-column prop="ca_hoc_ten" label="Ca học" />
      <el-table-column prop="phong_id" label="Phòng" width="100" align="center" />
    </el-table>
  </el-dialog>
</template>
