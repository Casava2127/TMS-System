<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Edit, Plus, Refresh, Search, SwitchButton } from '@element-plus/icons-vue'
import * as api from '../api/giaoVien'
import { refDanhMuc } from '../api/refs'

const loading = ref(false)
const rows = ref<any[]>([])
const filter = reactive<any>({ hoTen: '', trangThai: null })
const trinhDoOpts = ref<any[]>([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const form = reactive<any>({ hoTen: '', chuyenMon: '', trinhDoId: null, soNamKn: 0, ngayVaoLam: '' })
const rules: FormRules = {
  hoTen: [{ required: true, message: 'Nhập họ tên', trigger: 'blur' }],
  trinhDoId: [{ required: true, message: 'Chọn trình độ', trigger: 'change' }],
}

const ttVisible = ref(false)
const ttForm = reactive<any>({ id: null, trangThai: 1, lyDo: '' })

async function load() {
  loading.value = true
  try {
    rows.value = (await api.listGiaoVien(filter.hoTen, filter.trangThai)) || []
  } finally {
    loading.value = false
  }
}
function openCreate() {
  isEdit.value = false
  editingId.value = null
  Object.assign(form, { hoTen: '', chuyenMon: '', trinhDoId: null, soNamKn: 0, ngayVaoLam: '' })
  dialogVisible.value = true
}
function openEdit(r: any) {
  isEdit.value = true
  editingId.value = r.id
  Object.assign(form, { hoTen: r.ho_ten, chuyenMon: r.chuyen_mon, trinhDoId: r.trinh_do_id, soNamKn: r.so_nam_kn ?? 0, ngayVaoLam: r.ngay_vao_lam || '' })
  dialogVisible.value = true
}
async function submit() {
  if (!formRef.value) return
  await formRef.value.validate(async (ok) => {
    if (!ok) return
    try {
      if (isEdit.value && editingId.value != null) await api.updateGiaoVien(editingId.value, { ...form })
      else await api.createGiaoVien({ ...form })
      ElMessage.success('Lưu thành công')
      dialogVisible.value = false
      await load()
    } catch { /* interceptor */ }
  })
}
function openTt(r: any) {
  Object.assign(ttForm, { id: r.id, trangThai: r.trang_thai, lyDo: '' })
  ttVisible.value = true
}
async function submitTt() {
  try {
    await api.doiTrangThaiGiaoVien({ ...ttForm })
    ElMessage.success('Đổi trạng thái thành công')
    ttVisible.value = false
    await load()
  } catch { /* SP có thể chặn Nghỉ khi còn lớp */ }
}

onMounted(async () => {
  trinhDoOpts.value = (await refDanhMuc('TRINH_DO')) || []
  await load()
})
</script>

<template>
  <h3 class="page-title">Giáo viên</h3>
  <div class="page-toolbar">
    <el-input v-model="filter.hoTen" placeholder="Họ tên" clearable style="width: 180px" @keyup.enter="load" />
    <el-select v-model="filter.trangThai" clearable placeholder="Trạng thái" style="width: 140px">
      <el-option :value="1" label="Đang làm" />
      <el-option :value="0" label="Nghỉ" />
    </el-select>
    <el-button type="primary" :icon="Search" @click="load">Tìm</el-button>
    <el-button :icon="Plus" @click="openCreate">Thêm</el-button>
    <el-button :icon="Refresh" @click="load">Tải lại</el-button>
  </div>

  <el-table :data="rows" v-loading="loading" border stripe>
    <el-table-column prop="ma_gv" label="Mã GV" width="110" />
    <el-table-column prop="ho_ten" label="Họ tên" min-width="150" />
    <el-table-column prop="chuyen_mon" label="Chuyên môn" min-width="130" />
    <el-table-column prop="trinh_do_ten" label="Trình độ" width="130" />
    <el-table-column prop="so_nam_kn" label="Năm KN" width="90" align="center" />
    <el-table-column label="Trạng thái" width="120" align="center">
      <template #default="{ row }">
        <el-tag :type="row.trang_thai === 1 ? 'success' : 'info'">{{ row.trang_thai === 1 ? 'Đang làm' : 'Nghỉ' }}</el-tag>
      </template>
    </el-table-column>
    <el-table-column label="Thao tác" width="220" align="center">
      <template #default="{ row }">
        <el-button size="small" :icon="Edit" @click="openEdit(row)">Sửa</el-button>
        <el-button size="small" type="warning" :icon="SwitchButton" @click="openTt(row)">Đổi TT</el-button>
      </template>
    </el-table-column>
  </el-table>

  <el-dialog v-model="dialogVisible" :title="isEdit ? 'Sửa giáo viên' : 'Thêm giáo viên'" width="520px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="Họ tên" prop="hoTen"><el-input v-model="form.hoTen" /></el-form-item>
      <el-form-item label="Chuyên môn"><el-input v-model="form.chuyenMon" /></el-form-item>
      <el-form-item label="Trình độ" prop="trinhDoId">
        <el-select v-model="form.trinhDoId" style="width: 100%">
          <el-option v-for="t in trinhDoOpts" :key="t.id" :label="t.ten" :value="t.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="Năm kinh nghiệm"><el-input-number v-model="form.soNamKn" :min="0" /></el-form-item>
      <el-form-item label="Ngày vào làm">
        <el-date-picker v-model="form.ngayVaoLam" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">Huỷ</el-button>
      <el-button type="primary" @click="submit">Lưu</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="ttVisible" title="Đổi trạng thái công tác" width="460px">
    <el-form :model="ttForm" label-width="110px">
      <el-form-item label="Trạng thái">
        <el-select v-model="ttForm.trangThai" style="width: 100%">
          <el-option :value="1" label="Đang làm" />
          <el-option :value="0" label="Nghỉ" />
        </el-select>
      </el-form-item>
      <el-form-item label="Lý do"><el-input v-model="ttForm.lyDo" type="textarea" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="ttVisible = false">Huỷ</el-button>
      <el-button type="primary" @click="submitTt">Xác nhận</el-button>
    </template>
  </el-dialog>
</template>
