<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { EditPen, Loading } from '@element-plus/icons-vue'
import { bangDiemLop, nhapDiem } from '../api/diemThi'
import { refLopHoc } from '../api/refs'

const lopOpts = ref<any[]>([])
const lopHocId = ref<number | null>(null)
const rows = ref<any[]>([])
const loading = ref(false)

const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const form = reactive<any>({ dangKyId: null, hoTen: '', diemGk: 0, diemCk: 0 })
const rules: FormRules = {
  diemGk: [{ required: true, message: 'Nhập điểm GK', trigger: 'blur' }],
  diemCk: [{ required: true, message: 'Nhập điểm CK', trigger: 'blur' }],
}

async function load() {
  if (!lopHocId.value) {
    ElMessage.warning('Chọn lớp trước')
    return
  }
  loading.value = true
  try {
    rows.value = (await bangDiemLop(lopHocId.value)) || []
  } finally {
    loading.value = false
  }
}
function openNhap(r: any) {
  Object.assign(form, { dangKyId: r.dang_ky_id, hoTen: r.ho_ten, diemGk: r.diem_gk ?? 0, diemCk: r.diem_ck ?? 0 })
  dialogVisible.value = true
}
async function submit() {
  if (!formRef.value) return
  await formRef.value.validate(async (ok) => {
    if (!ok) return
    try {
      await nhapDiem({ dangKyId: form.dangKyId, diemGk: form.diemGk, diemCk: form.diemCk })
      ElMessage.success('Nhập điểm thành công')
      dialogVisible.value = false
      await load()
    } catch { /* SP validate biên 0..10 */ }
  })
}

onMounted(async () => {
  lopOpts.value = ((await refLopHoc()) as any)?.items || []
})
</script>

<template>
  <h3 class="page-title">Điểm thi</h3>
  <div class="page-toolbar">
    <el-select v-model="lopHocId" filterable placeholder="Chọn lớp" style="width: 260px">
      <el-option v-for="l in lopOpts" :key="l.id" :label="l.ma_lop + ' - ' + l.ten_kh" :value="l.id" />
    </el-select>
    <el-button type="primary" :icon="Loading" @click="load">Xem bảng điểm</el-button>
  </div>

  <el-table :data="rows" v-loading="loading" border stripe>
    <el-table-column prop="ho_ten" label="Học viên" min-width="180" />
    <el-table-column prop="diem_gk" label="Giữa kỳ" width="110" align="center" />
    <el-table-column prop="diem_ck" label="Cuối kỳ" width="110" align="center" />
    <el-table-column prop="diem_tk" label="Tổng kết" width="110" align="center" />
    <el-table-column label="Xếp loại" width="120" align="center">
      <template #default="{ row }">
        <el-tag v-if="row.xep_loai" :type="row.xep_loai === 'Giỏi' ? 'success' : row.xep_loai === 'Khá' ? 'primary' : row.xep_loai === 'Yếu' ? 'danger' : 'warning'">{{ row.xep_loai }}</el-tag>
        <span v-else>-</span>
      </template>
    </el-table-column>
    <el-table-column label="Thao tác" width="150" align="center">
      <template #default="{ row }">
        <el-button size="small" :icon="EditPen" @click="openNhap(row)">Nhập điểm</el-button>
      </template>
    </el-table-column>
  </el-table>

  <el-dialog v-model="dialogVisible" title="Nhập điểm" width="420px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="130px">
      <el-form-item label="Học viên">{{ form.hoTen }}</el-form-item>
      <el-form-item label="Điểm giữa kỳ" prop="diemGk"><el-input-number v-model="form.diemGk" :min="0" :max="10" :step="0.5" :precision="2" /></el-form-item>
      <el-form-item label="Điểm cuối kỳ" prop="diemCk"><el-input-number v-model="form.diemCk" :min="0" :max="10" :step="0.5" :precision="2" /></el-form-item>
      <el-form-item><el-text type="info">Tổng kết = GK×0.4 + CK×0.6 (do SP tính + xếp loại)</el-text></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">Huỷ</el-button>
      <el-button type="primary" @click="submit">Lưu</el-button>
    </template>
  </el-dialog>
</template>
