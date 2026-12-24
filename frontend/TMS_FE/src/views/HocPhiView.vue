<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Money, Search } from '@element-plus/icons-vue'
import * as api from '../api/hocPhi'
import { refDanhMuc, refHocVien, refKhoaHoc } from '../api/refs'

const tab = ref('congno')
const hvOpts = ref<any[]>([])
const khoaOpts = ref<any[]>([])
const httOpts = ref<any[]>([])

// --- Công nợ ---
const hocVienId = ref<number | null>(null)
const congNoRows = ref<any[]>([])
const loadingCn = ref(false)

const payVisible = ref(false)
const payRef = ref<FormInstance>()
const pay = reactive<any>({ hocPhiId: null, conLai: 0, soTien: 0, hinhThucTtId: null })
const payRules: FormRules = {
  soTien: [{ required: true, message: 'Nhập số tiền', trigger: 'blur' }],
  hinhThucTtId: [{ required: true, message: 'Chọn hình thức', trigger: 'change' }],
}

// --- Doanh thu ---
const dt = reactive<any>({ tuNgay: '', denNgay: '', khoaHocId: null })
const dtRows = ref<any[]>([])
const loadingDt = ref(false)

function money(v: any) {
  return v == null ? '' : Number(v).toLocaleString('vi-VN')
}

async function loadCongNo() {
  if (!hocVienId.value) return
  loadingCn.value = true
  try {
    congNoRows.value = (await api.congNo(hocVienId.value)) || []
  } finally {
    loadingCn.value = false
  }
}
function openPay(r: any) {
  Object.assign(pay, { hocPhiId: r.hoc_phi_id, conLai: r.con_no, soTien: r.con_no, hinhThucTtId: null })
  payVisible.value = true
}
async function submitPay() {
  if (!payRef.value) return
  await payRef.value.validate(async (ok) => {
    if (!ok) return
    try {
      await api.thanhToan({ hocPhiId: pay.hocPhiId, soTien: pay.soTien, hinhThucTtId: pay.hinhThucTtId })
      ElMessage.success('Thu học phí thành công')
      payVisible.value = false
      await loadCongNo()
    } catch { /* SP chặn thu vượt */ }
  })
}
async function loadDoanhThu() {
  loadingDt.value = true
  try {
    dtRows.value = (await api.doanhThu({ ...dt })) || []
  } finally {
    loadingDt.value = false
  }
}

onMounted(async () => {
  hvOpts.value = ((await refHocVien()) as any)?.items || []
  khoaOpts.value = (await refKhoaHoc()) || []
  httOpts.value = (await refDanhMuc('HINH_THUC_TT')) || []
})
</script>

<template>
  <h3 class="page-title">Học phí</h3>
  <el-tabs v-model="tab">
    <el-tab-pane label="Công nợ & Thanh toán" name="congno">
      <div class="page-toolbar">
        <el-select v-model="hocVienId" filterable placeholder="Chọn học viên" style="width: 280px">
          <el-option v-for="h in hvOpts" :key="h.id" :label="h.ma_hv + ' - ' + h.ho_ten" :value="h.id" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="loadCongNo">Xem công nợ</el-button>
      </div>
      <el-table :data="congNoRows" v-loading="loadingCn" border stripe>
        <el-table-column prop="ma_lop" label="Lớp" width="100" />
        <el-table-column prop="ten_kh" label="Khóa học" min-width="160" />
        <el-table-column label="Phải thu" align="right"><template #default="{ row }">{{ money(row.so_tien_phai_thu) }}</template></el-table-column>
        <el-table-column label="Đã thu" align="right"><template #default="{ row }">{{ money(row.so_tien_da_thu) }}</template></el-table-column>
        <el-table-column label="Còn nợ" align="right"><template #default="{ row }">{{ money(row.con_no) }}</template></el-table-column>
        <el-table-column prop="trang_thai" label="Trạng thái" width="130" align="center" />
        <el-table-column label="Thao tác" width="110" align="center">
          <template #default="{ row }">
            <el-button size="small" type="primary" :icon="Money" :disabled="row.con_no <= 0" @click="openPay(row)">Thu</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-tab-pane>

    <el-tab-pane label="Báo cáo doanh thu" name="doanhthu">
      <div class="page-toolbar">
        <el-date-picker v-model="dt.tuNgay" type="date" value-format="YYYY-MM-DD" placeholder="Từ ngày" style="width: 160px" />
        <el-date-picker v-model="dt.denNgay" type="date" value-format="YYYY-MM-DD" placeholder="Đến ngày" style="width: 160px" />
        <el-select v-model="dt.khoaHocId" clearable placeholder="Khóa học" style="width: 200px">
          <el-option v-for="k in khoaOpts" :key="k.id" :label="k.tenKh" :value="k.id" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="loadDoanhThu">Xem báo cáo</el-button>
      </div>
      <el-table :data="dtRows" v-loading="loadingDt" border stripe>
        <el-table-column prop="thang" label="Tháng" width="140" align="center" />
        <el-table-column prop="so_phieu" label="Số phiếu thu" width="160" align="center" />
        <el-table-column label="Doanh thu" align="right"><template #default="{ row }">{{ money(row.doanh_thu) }}</template></el-table-column>
      </el-table>
    </el-tab-pane>
  </el-tabs>

  <el-dialog v-model="payVisible" title="Thu học phí" width="420px">
    <el-form ref="payRef" :model="pay" :rules="payRules" label-width="110px">
      <el-form-item label="Còn nợ">{{ money(pay.conLai) }}</el-form-item>
      <el-form-item label="Số tiền thu" prop="soTien">
        <el-input-number v-model="pay.soTien" :min="1" :max="pay.conLai" :step="100000" style="width: 200px" />
      </el-form-item>
      <el-form-item label="Hình thức" prop="hinhThucTtId">
        <el-select v-model="pay.hinhThucTtId" style="width: 100%">
          <el-option v-for="h in httOpts" :key="h.id" :label="h.ten" :value="h.id" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="payVisible = false">Huỷ</el-button>
      <el-button type="primary" @click="submitPay">Xác nhận thu</el-button>
    </template>
  </el-dialog>
</template>
