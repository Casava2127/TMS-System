<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules, type UploadFile } from 'element-plus'
import { Delete, Download, Edit, Picture, Plus, Refresh, Search, Upload } from '@element-plus/icons-vue'
import * as api from '../api/hocVien'
import type { DiaGioi } from '../api/hocVien'

const loading = ref(false)
const rows = ref<any[]>([])
const total = ref(0)

const search = reactive<any>({
  hoTen: '', sdt: '', gioiTinh: null,
  tinhId: null, quanHuyenId: null, xaPhuongId: null,
  pageNumber: 1, pageSize: 10,
})
const sTinh = ref<DiaGioi[]>([])
const sHuyen = ref<DiaGioi[]>([])
const sXa = ref<DiaGioi[]>([])

// ----- Dialog thêm/sửa -----
const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const form = reactive<any>({
  hoTen: '', gioiTinh: 1, ngaySinh: '', email: '', sdt: '', diaChi: '',
  tinhId: null, huyenId: null, xaphuongId: null,
})
const curXaTen = ref('')
const fTinh = ref<DiaGioi[]>([])
const fHuyen = ref<DiaGioi[]>([])
const fXa = ref<DiaGioi[]>([])

const rules: FormRules = {
  hoTen: [{ required: true, message: 'Nhập họ tên', trigger: 'blur' }],
  sdt: [{ pattern: /^\d{10}$/, message: 'Số điện thoại gồm 10 chữ số', trigger: 'blur' }],
  ngaySinh: [{ required: true, message: 'Chọn ngày sinh', trigger: 'change' }],
  xaphuongId: [{ required: true, message: 'Chọn xã/phường', trigger: 'change' }],
}

// ----- Avatar -----
const avatarVisible = ref(false)
const avatarId = ref<number | null>(null)

function gioiTinhText(v: number) {
  return v === 1 ? 'Nam' : v === 2 ? 'Nữ' : '-'
}

async function load() {
  loading.value = true
  try {
    const res: any = await api.searchHocVien({ ...search })
    rows.value = res?.items || []
    total.value = res?.totalElement || 0
  } catch {
    rows.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function doSearch() {
  search.pageNumber = 1
  load()
}
function resetSearch() {
  Object.assign(search, { hoTen: '', sdt: '', gioiTinh: null, tinhId: null, quanHuyenId: null, xaPhuongId: null, pageNumber: 1 })
  sHuyen.value = []
  sXa.value = []
  load()
}

// cascading cho ô tìm kiếm
async function onSearchTinh(v: number) {
  search.quanHuyenId = null
  search.xaPhuongId = null
  sHuyen.value = []
  sXa.value = []
  if (v) sHuyen.value = (await api.districts(v)) || []
}
async function onSearchHuyen(v: number) {
  search.xaPhuongId = null
  sXa.value = []
  if (v) sXa.value = (await api.wards(v)) || []
}

// cascading cho form
async function onFormTinh(v: number) {
  form.huyenId = null
  form.xaphuongId = null
  fHuyen.value = []
  fXa.value = []
  if (v) fHuyen.value = (await api.districts(v)) || []
}
async function onFormHuyen(v: number) {
  form.xaphuongId = null
  fXa.value = []
  if (v) fXa.value = (await api.wards(v)) || []
}

async function ensureProvinces() {
  if (sTinh.value.length === 0) sTinh.value = (await api.provinces()) || []
  if (fTinh.value.length === 0) fTinh.value = sTinh.value
}

function openCreate() {
  isEdit.value = false
  editingId.value = null
  curXaTen.value = ''
  Object.assign(form, { hoTen: '', gioiTinh: 1, ngaySinh: '', email: '', sdt: '', diaChi: '', tinhId: null, huyenId: null, xaphuongId: null })
  fHuyen.value = []
  fXa.value = []
  dialogVisible.value = true
}

function openEdit(row: any) {
  isEdit.value = true
  editingId.value = row.id
  curXaTen.value = row.xa_phuong_ten || ''
  Object.assign(form, {
    hoTen: row.ho_ten, gioiTinh: row.gioi_tinh ?? 1, ngaySinh: row.ngay_sinh || '',
    email: row.email || '', sdt: row.sdt || '', diaChi: row.dia_chi || '',
    tinhId: null, huyenId: null, xaphuongId: row.xaphuong_id ?? null,
  })
  fHuyen.value = []
  fXa.value = []
  dialogVisible.value = true
}

async function submit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    const payload = {
      hoTen: form.hoTen, gioiTinh: form.gioiTinh, ngaySinh: form.ngaySinh,
      email: form.email, sdt: form.sdt, diaChi: form.diaChi, xaphuongId: form.xaphuongId,
    }
    try {
      if (isEdit.value && editingId.value != null) {
        await api.updateHocVien(editingId.value, payload)
        ElMessage.success('Cập nhật thành công')
      } else {
        await api.createHocVien(payload)
        ElMessage.success('Thêm học viên thành công')
      }
      dialogVisible.value = false
      await load()
    } catch {
      /* interceptor đã báo lỗi */
    }
  })
}

async function remove(row: any) {
  try {
    await ElMessageBox.confirm(`Xoá học viên "${row.ho_ten}"?`, 'Xác nhận', { type: 'warning' })
  } catch {
    return
  }
  try {
    await api.deleteHocVien(row.id)
    ElMessage.success('Đã xoá')
    await load()
  } catch {
    /* interceptor đã báo lỗi */
  }
}

// ----- Import / Export -----
async function handleImport(uploadFile: UploadFile) {
  const file = uploadFile.raw
  if (!file) return
  try {
    const res: any = await api.importExcel(file)
    ElMessage.success(`Import xong: đọc ${res?.soDongDocDuoc ?? '?'} dòng, ghi ${res?.soDongDaGhi ?? '?'} dòng`)
    await load()
  } catch {
    /* interceptor đã báo lỗi */
  }
}

async function doExport() {
  try {
    const blob = await api.exportExcel()
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = 'hoc-vien.xlsx'
    a.click()
    URL.revokeObjectURL(url)
  } catch {
    ElMessage.error('Xuất Excel thất bại')
  }
}

// ----- Avatar -----
function openAvatar(row: any) {
  avatarId.value = row.id
  avatarVisible.value = true
}
async function handleAvatar(uploadFile: UploadFile) {
  const file = uploadFile.raw
  if (!file || avatarId.value == null) return
  try {
    await api.uploadAvatar(avatarId.value, file)
    ElMessage.success('Tải ảnh thành công')
    avatarVisible.value = false
    await load()
  } catch {
    /* interceptor đã báo lỗi (vd MinIO chưa chạy) */
  }
}

onMounted(async () => {
  await ensureProvinces()
  await load()
})
</script>

<template>
  <h3 class="page-title">Học viên</h3>

  <!-- Bộ lọc tìm kiếm -->
  <el-card shadow="never" style="margin-bottom: 12px">
    <el-form :inline="true" :model="search">
      <el-form-item label="Họ tên">
        <el-input v-model="search.hoTen" clearable style="width: 160px" @keyup.enter="doSearch" />
      </el-form-item>
      <el-form-item label="SĐT">
        <el-input v-model="search.sdt" clearable style="width: 140px" @keyup.enter="doSearch" />
      </el-form-item>
      <el-form-item label="Giới tính">
        <el-select v-model="search.gioiTinh" clearable placeholder="Tất cả" style="width: 110px">
          <el-option :value="1" label="Nam" />
          <el-option :value="2" label="Nữ" />
        </el-select>
      </el-form-item>
      <el-form-item label="Tỉnh">
        <el-select v-model="search.tinhId" clearable placeholder="Tỉnh/TP" style="width: 150px" @change="onSearchTinh">
          <el-option v-for="t in sTinh" :key="t.id" :label="t.ten" :value="t.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="Huyện">
        <el-select v-model="search.quanHuyenId" clearable placeholder="Quận/Huyện" style="width: 150px" @change="onSearchHuyen">
          <el-option v-for="h in sHuyen" :key="h.id" :label="h.ten" :value="h.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="Xã">
        <el-select v-model="search.xaPhuongId" clearable placeholder="Xã/Phường" style="width: 150px">
          <el-option v-for="x in sXa" :key="x.id" :label="x.ten" :value="x.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="doSearch">Tìm</el-button>
        <el-button :icon="Refresh" @click="resetSearch">Xoá lọc</el-button>
      </el-form-item>
    </el-form>
  </el-card>

  <!-- Thanh công cụ -->
  <div class="page-toolbar">
    <el-button type="primary" :icon="Plus" @click="openCreate">Thêm học viên</el-button>
    <el-upload :auto-upload="false" :show-file-list="false" accept=".xlsx" :on-change="handleImport">
      <el-button :icon="Upload">Import Excel</el-button>
    </el-upload>
    <el-button :icon="Download" @click="doExport">Export Excel</el-button>
  </div>

  <!-- Bảng -->
  <el-table :data="rows" v-loading="loading" border stripe>
    <el-table-column prop="ma_hv" label="Mã HV" width="120" />
    <el-table-column prop="ho_ten" label="Họ tên" min-width="160" />
    <el-table-column label="Giới tính" width="100" align="center">
      <template #default="{ row }">{{ gioiTinhText(row.gioi_tinh) }}</template>
    </el-table-column>
    <el-table-column prop="ngay_sinh" label="Ngày sinh" width="120" align="center" />
    <el-table-column prop="sdt" label="SĐT" width="130" />
    <el-table-column prop="xa_phuong_ten" label="Xã/Phường" min-width="140" />
    <el-table-column label="Thao tác" width="260" align="center">
      <template #default="{ row }">
        <el-button size="small" :icon="Edit" @click="openEdit(row)">Sửa</el-button>
        <el-button size="small" :icon="Picture" @click="openAvatar(row)">Ảnh</el-button>
        <el-button size="small" type="danger" :icon="Delete" @click="remove(row)">Xoá</el-button>
      </template>
    </el-table-column>
  </el-table>

  <el-pagination
    style="margin-top: 12px; justify-content: flex-end"
    background
    layout="total, sizes, prev, pager, next"
    :total="total"
    :current-page="search.pageNumber"
    :page-size="search.pageSize"
    :page-sizes="[10, 20, 50]"
    @current-change="(p: number) => { search.pageNumber = p; load() }"
    @size-change="(s: number) => { search.pageSize = s; search.pageNumber = 1; load() }"
  />

  <!-- Dialog thêm/sửa -->
  <el-dialog v-model="dialogVisible" :title="isEdit ? 'Sửa học viên' : 'Thêm học viên'" width="620px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="Họ tên" prop="hoTen">
        <el-input v-model="form.hoTen" />
      </el-form-item>
      <el-form-item label="Giới tính">
        <el-radio-group v-model="form.gioiTinh">
          <el-radio :value="1">Nam</el-radio>
          <el-radio :value="2">Nữ</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="Ngày sinh" prop="ngaySinh">
        <el-date-picker v-model="form.ngaySinh" type="date" value-format="YYYY-MM-DD" placeholder="yyyy-MM-dd" style="width: 100%" />
      </el-form-item>
      <el-form-item label="Email">
        <el-input v-model="form.email" />
      </el-form-item>
      <el-form-item label="Điện thoại" prop="sdt">
        <el-input v-model="form.sdt" maxlength="10" />
      </el-form-item>
      <el-form-item label="Địa chỉ">
        <el-input v-model="form.diaChi" />
      </el-form-item>
      <el-alert v-if="isEdit && curXaTen" :closable="false" type="info" style="margin-bottom: 10px"
        :title="`Xã/Phường hiện tại: ${curXaTen}. Chọn lại Tỉnh/Huyện/Xã bên dưới nếu muốn đổi.`" />
      <el-form-item label="Tỉnh/TP">
        <el-select v-model="form.tinhId" placeholder="Chọn tỉnh" style="width: 100%" @change="onFormTinh">
          <el-option v-for="t in fTinh" :key="t.id" :label="t.ten" :value="t.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="Quận/Huyện">
        <el-select v-model="form.huyenId" placeholder="Chọn quận/huyện" style="width: 100%" @change="onFormHuyen">
          <el-option v-for="h in fHuyen" :key="h.id" :label="h.ten" :value="h.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="Xã/Phường" prop="xaphuongId">
        <el-select v-model="form.xaphuongId" placeholder="Chọn xã/phường" style="width: 100%">
          <el-option v-for="x in fXa" :key="x.id" :label="x.ten" :value="x.id" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">Huỷ</el-button>
      <el-button type="primary" @click="submit">Lưu</el-button>
    </template>
  </el-dialog>

  <!-- Dialog avatar -->
  <el-dialog v-model="avatarVisible" title="Tải ảnh đại diện" width="420px">
    <el-upload :auto-upload="false" :show-file-list="false" accept="image/*" :on-change="handleAvatar" drag>
      <el-icon :size="40"><Upload /></el-icon>
      <div>Kéo thả ảnh vào đây hoặc bấm để chọn</div>
    </el-upload>
    <p style="color: #909399; font-size: 12px">Ảnh lưu trên MinIO; nếu MinIO chưa chạy sẽ báo lỗi nghiệp vụ.</p>
  </el-dialog>
</template>
