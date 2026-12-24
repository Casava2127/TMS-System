<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Delete, Edit, Plus, Refresh } from '@element-plus/icons-vue'
import {
  LOAI_DM_OPTIONS,
  createDanhMuc,
  deleteDanhMuc,
  listByLoai,
  updateDanhMuc,
  type DanhMuc,
} from '../api/danhMuc'

const loai = ref('TRINH_DO')
const loading = ref(false)
const rows = ref<DanhMuc[]>([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const form = reactive({ loaiDm: 'TRINH_DO', ma: '', ten: '', thuTu: 0, trangThai: 1 })

const rules: FormRules = {
  ma: [{ required: true, message: 'Nhập mã', trigger: 'blur' }],
  ten: [{ required: true, message: 'Nhập tên', trigger: 'blur' }],
}

async function load() {
  loading.value = true
  try {
    rows.value = (await listByLoai(loai.value)) || []
  } catch {
    rows.value = []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  isEdit.value = false
  editingId.value = null
  Object.assign(form, { loaiDm: loai.value, ma: '', ten: '', thuTu: 0, trangThai: 1 })
  dialogVisible.value = true
}

function openEdit(row: DanhMuc) {
  isEdit.value = true
  editingId.value = row.id
  Object.assign(form, {
    loaiDm: row.loai_dm,
    ma: row.ma,
    ten: row.ten,
    thuTu: row.thu_tu ?? 0,
    trangThai: row.trang_thai ?? 1,
  })
  dialogVisible.value = true
}

async function submit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value && editingId.value != null) {
        await updateDanhMuc(editingId.value, { ...form })
        ElMessage.success('Cập nhật thành công')
      } else {
        await createDanhMuc({ ...form })
        ElMessage.success('Thêm mới thành công')
      }
      dialogVisible.value = false
      await load()
    } catch {
      /* lỗi đã hiển thị qua interceptor */
    }
  })
}

async function remove(row: DanhMuc) {
  try {
    await ElMessageBox.confirm(`Xoá danh mục "${row.ten}"?`, 'Xác nhận', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteDanhMuc(row.id)
    ElMessage.success('Đã xoá')
    await load()
  } catch {
    /* interceptor đã báo lỗi (vd đang được tham chiếu) */
  }
}

onMounted(load)
</script>

<template>
  <h3 class="page-title">Danh mục dùng chung</h3>

  <div class="page-toolbar">
    <el-select v-model="loai" style="width: 220px" @change="load">
      <el-option v-for="o in LOAI_DM_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
    </el-select>
    <el-button type="primary" :icon="Plus" @click="openCreate">Thêm</el-button>
    <el-button :icon="Refresh" @click="load">Tải lại</el-button>
  </div>

  <el-table :data="rows" v-loading="loading" border stripe>
    <el-table-column prop="ma" label="Mã" width="160" />
    <el-table-column prop="ten" label="Tên" />
    <el-table-column prop="thu_tu" label="Thứ tự" width="100" align="center" />
    <el-table-column label="Trạng thái" width="140" align="center">
      <template #default="{ row }">
        <el-tag :type="row.trang_thai === 1 ? 'success' : 'info'">
          {{ row.trang_thai === 1 ? 'Hoạt động' : 'Khoá' }}
        </el-tag>
      </template>
    </el-table-column>
    <el-table-column label="Thao tác" width="170" align="center">
      <template #default="{ row }">
        <el-button size="small" :icon="Edit" @click="openEdit(row)">Sửa</el-button>
        <el-button size="small" type="danger" :icon="Delete" @click="remove(row)">Xoá</el-button>
      </template>
    </el-table-column>
  </el-table>

  <el-dialog v-model="dialogVisible" :title="isEdit ? 'Sửa danh mục' : 'Thêm danh mục'" width="480px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="Loại">
        <el-select v-model="form.loaiDm" style="width: 100%" :disabled="isEdit">
          <el-option v-for="o in LOAI_DM_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="Mã" prop="ma">
        <el-input v-model="form.ma" placeholder="Vd: A1, SANG, P101..." />
      </el-form-item>
      <el-form-item label="Tên" prop="ten">
        <el-input v-model="form.ten" />
      </el-form-item>
      <el-form-item label="Thứ tự">
        <el-input-number v-model="form.thuTu" :min="0" />
      </el-form-item>
      <el-form-item v-if="isEdit" label="Trạng thái">
        <el-switch v-model="form.trangThai" :active-value="1" :inactive-value="0" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">Huỷ</el-button>
      <el-button type="primary" @click="submit">Lưu</el-button>
    </template>
  </el-dialog>
</template>
