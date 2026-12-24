<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import * as api from '../api/khoaHoc'
import { refDanhMuc } from '../api/refs'

const loading = ref(false)
const rows = ref<any[]>([])
const keyword = ref('')
const trinhDoOpts = ref<any[]>([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const form = reactive<any>({ tenKh: '', trinhDoId: null, soBuoi: 1, hocPhi: 0, moTa: '' })
const rules: FormRules = {
  tenKh: [{ required: true, message: 'Nhập tên khóa học', trigger: 'blur' }],
  trinhDoId: [{ required: true, message: 'Chọn trình độ', trigger: 'change' }],
  soBuoi: [{ required: true, message: 'Nhập số buổi', trigger: 'blur' }],
}

function trinhDoTen(id: number) {
  return trinhDoOpts.value.find((t) => t.id === id)?.ten || id
}
function money(v: any) {
  return v == null ? '' : Number(v).toLocaleString('vi-VN')
}

async function load() {
  loading.value = true
  try {
    rows.value = (await api.listKhoaHoc(keyword.value)) || []
  } finally {
    loading.value = false
  }
}
function openCreate() {
  isEdit.value = false
  editingId.value = null
  Object.assign(form, { tenKh: '', trinhDoId: null, soBuoi: 1, hocPhi: 0, moTa: '' })
  dialogVisible.value = true
}
function openEdit(r: any) {
  isEdit.value = true
  editingId.value = r.id
  Object.assign(form, { tenKh: r.tenKh ?? r.ten_kh, trinhDoId: r.trinhDoId ?? r.trinh_do_id, soBuoi: r.soBuoi ?? r.so_buoi, hocPhi: r.hocPhi ?? r.hoc_phi, moTa: r.moTa ?? r.mo_ta ?? '' })
  dialogVisible.value = true
}
async function submit() {
  if (!formRef.value) return
  await formRef.value.validate(async (ok) => {
    if (!ok) return
    try {
      if (isEdit.value && editingId.value != null) await api.updateKhoaHoc(editingId.value, { ...form })
      else await api.createKhoaHoc({ ...form })
      ElMessage.success('Lưu thành công')
      dialogVisible.value = false
      await load()
    } catch { /* interceptor */ }
  })
}
async function remove(r: any) {
  try {
    await ElMessageBox.confirm(`Xoá khóa học "${r.tenKh ?? r.ten_kh}"?`, 'Xác nhận', { type: 'warning' })
  } catch { return }
  try {
    await api.deleteKhoaHoc(r.id)
    ElMessage.success('Đã xoá')
    await load()
  } catch { /* SP chặn khi đã có lớp */ }
}

onMounted(async () => {
  trinhDoOpts.value = (await refDanhMuc('TRINH_DO')) || []
  await load()
})
</script>

<template>
  <h3 class="page-title">Khóa học</h3>
  <div class="page-toolbar">
    <el-input v-model="keyword" placeholder="Tên khóa học" clearable style="width: 200px" @keyup.enter="load" />
    <el-button type="primary" :icon="Search" @click="load">Tìm</el-button>
    <el-button :icon="Plus" @click="openCreate">Thêm</el-button>
    <el-button :icon="Refresh" @click="load">Tải lại</el-button>
  </div>

  <el-table :data="rows" v-loading="loading" border stripe>
    <el-table-column prop="maKh" label="Mã" width="100" />
    <el-table-column prop="tenKh" label="Tên khóa học" min-width="180" />
    <el-table-column label="Trình độ" width="130">
      <template #default="{ row }">{{ trinhDoTen(row.trinhDoId) }}</template>
    </el-table-column>
    <el-table-column prop="soBuoi" label="Số buổi" width="90" align="center" />
    <el-table-column label="Học phí" width="140" align="right">
      <template #default="{ row }">{{ money(row.hocPhi) }}</template>
    </el-table-column>
    <el-table-column label="Thao tác" width="170" align="center">
      <template #default="{ row }">
        <el-button size="small" :icon="Edit" @click="openEdit(row)">Sửa</el-button>
        <el-button size="small" type="danger" :icon="Delete" @click="remove(row)">Xoá</el-button>
      </template>
    </el-table-column>
  </el-table>

  <el-dialog v-model="dialogVisible" :title="isEdit ? 'Sửa khóa học' : 'Thêm khóa học'" width="560px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="Tên khóa học" prop="tenKh"><el-input v-model="form.tenKh" /></el-form-item>
      <el-form-item label="Trình độ" prop="trinhDoId">
        <el-select v-model="form.trinhDoId" style="width: 100%">
          <el-option v-for="t in trinhDoOpts" :key="t.id" :label="t.ten" :value="t.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="Số buổi" prop="soBuoi"><el-input-number v-model="form.soBuoi" :min="1" /></el-form-item>
      <el-form-item label="Học phí"><el-input-number v-model="form.hocPhi" :min="0" :step="100000" style="width: 200px" /></el-form-item>
      <el-form-item label="Mô tả"><el-input v-model="form.moTa" type="textarea" :rows="3" placeholder="Cho phép HTML cơ bản, sẽ được jsoup sanitize" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">Huỷ</el-button>
      <el-button type="primary" @click="submit">Lưu</el-button>
    </template>
  </el-dialog>
</template>
