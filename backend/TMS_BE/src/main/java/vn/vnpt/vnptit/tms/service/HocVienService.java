package vn.vnpt.vnptit.tms.service;

import com.google.gson.Gson;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.database.DbContext;
import vn.vnpt.database.SqlParameter;
import vn.vnpt.message.PageResult;
import vn.vnpt.storage.MinioStorage;
import vn.vnpt.storage.StorageException;
import vn.vnpt.vnptit.tms.dto.HocVienDtoIn;
import vn.vnpt.vnptit.tms.dto.HocVienSearchDto;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service Học viên (Đối tượng 2) — search nâng cao + phân trang (LIMIT ?,? + OUT total),
 * import Excel (POI đọc, Tika kiểm MIME → SP import batch bằng JSON_TABLE), export Excel,
 * upload ảnh (MinIO), dropdown địa giới 3 cấp.
 */
@Service
public class HocVienService {

    private static final Gson GSON = new Gson();
    private static final DataFormatter FMT = new DataFormatter();

    private final DbContext dbContext;
    private final MinioStorage minioStorage;

    public HocVienService(DbContext dbContext, MinioStorage minioStorage) {
        this.dbContext = dbContext;
        this.minioStorage = minioStorage;
    }

    // ---------- Search + phân trang ----------
    public Map<String, Object> search(HocVienSearchDto dto) throws AppSqlException {
        SqlParameter total = new SqlParameter("p_total", Types.BIGINT);
        List<Map<String, Object>> items = doSearch(dto, total);
        return PageResult.of(items, total.getOutValue(), dto.getPageNumber(), dto.getPageSize());
    }

    private List<Map<String, Object>> doSearch(HocVienSearchDto dto, SqlParameter total) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_ho_ten", dto.getHoTen(), Types.NVARCHAR));
        p.add(new SqlParameter("p_sdt", dto.getSdt(), Types.VARCHAR));
        p.add(new SqlParameter("p_gioi_tinh", dto.getGioiTinh(), Types.INTEGER));
        p.add(new SqlParameter("p_ngay_sinh_min", dto.getNgaySinhMin(), Types.VARCHAR));
        p.add(new SqlParameter("p_ngay_sinh_max", dto.getNgaySinhMax(), Types.VARCHAR));
        p.add(new SqlParameter("p_tinh_id", dto.getTinhId(), Types.INTEGER));
        p.add(new SqlParameter("p_quan_huyen_id", dto.getQuanHuyenId(), Types.INTEGER));
        p.add(new SqlParameter("p_xa_phuong_id", dto.getXaPhuongId(), Types.INTEGER));
        p.add(new SqlParameter("p_page", dto.getPageNumber(), Types.INTEGER));
        p.add(new SqlParameter("p_size", dto.getPageSize(), Types.INTEGER));
        p.add(total);
        return dbContext.executeSpToListMap("sp_hocvien_search", p);
    }

    // ---------- CRUD ----------
    public Map<String, Object> get(Integer id) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        return dbContext.executeSpToMap("sp_hocvien_get", p);
    }

    public Map<String, Object> create(HocVienDtoIn dto) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_ma_hv", dto.getMaHv(), Types.VARCHAR));
        p.add(new SqlParameter("p_ho_ten", dto.getHoTen(), Types.NVARCHAR));
        p.add(new SqlParameter("p_gioi_tinh", dto.getGioiTinh(), Types.INTEGER));
        p.add(new SqlParameter("p_ngay_sinh", dto.getNgaySinh(), Types.VARCHAR));
        p.add(new SqlParameter("p_email", dto.getEmail(), Types.VARCHAR));
        p.add(new SqlParameter("p_sdt", dto.getSdt(), Types.VARCHAR));
        p.add(new SqlParameter("p_dia_chi", dto.getDiaChi(), Types.NVARCHAR));
        p.add(new SqlParameter("p_xaphuong_id", dto.getXaphuongId(), Types.INTEGER));
        p.add(new SqlParameter("p_nguoi_tao", CurrentUser.name(), Types.VARCHAR));
        return dbContext.executeSpToMap("sp_hocvien_create", p);
    }

    public Map<String, Object> update(Integer id, HocVienDtoIn dto) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        p.add(new SqlParameter("p_ho_ten", dto.getHoTen(), Types.NVARCHAR));
        p.add(new SqlParameter("p_gioi_tinh", dto.getGioiTinh(), Types.INTEGER));
        p.add(new SqlParameter("p_ngay_sinh", dto.getNgaySinh(), Types.VARCHAR));
        p.add(new SqlParameter("p_email", dto.getEmail(), Types.VARCHAR));
        p.add(new SqlParameter("p_sdt", dto.getSdt(), Types.VARCHAR));
        p.add(new SqlParameter("p_dia_chi", dto.getDiaChi(), Types.NVARCHAR));
        p.add(new SqlParameter("p_xaphuong_id", dto.getXaphuongId(), Types.INTEGER));
        return dbContext.executeSpToMap("sp_hocvien_update", p);
    }

    public Map<String, Object> delete(Integer id) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        return dbContext.executeSpToMap("sp_hocvien_delete", p);
    }

    // ---------- Import Excel (POI + Tika) ----------
    public Map<String, Object> importExcel(byte[] bytes) throws AppSqlException {
        String mime = new Tika().detect(bytes);
        if (!isExcel(mime)) {
            throw new AppSqlException("TMS_FILE_SAI_DINH_DANG: File tải lên không phải Excel (.xlsx). MIME=" + mime);
        }
        List<Map<String, Object>> rows = readExcel(bytes);
        if (rows.isEmpty()) {
            throw new AppSqlException("TMS_FILE_RONG: Không đọc được dòng dữ liệu hợp lệ nào từ file");
        }
        SqlParameter soDong = new SqlParameter("p_so_dong", Types.INTEGER);
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_json", GSON.toJson(rows), Types.CLOB));
        p.add(new SqlParameter("p_nguoi_tao", CurrentUser.name(), Types.VARCHAR));
        p.add(soDong);
        dbContext.executeNonQuery("sp_hocvien_import_batch", p);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("soDongDocDuoc", rows.size());
        result.put("soDongDaGhi", soDong.getOutValue());
        return result;
    }

    private boolean isExcel(String mime) {
        if (mime == null) {
            return false;
        }
        String m = mime.toLowerCase();
        return m.contains("sheet") || m.contains("excel") || m.contains("ooxml") || m.contains("zip");
    }

    private List<Map<String, Object>> readExcel(byte[] bytes) throws AppSqlException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Workbook wb = WorkbookFactory.create(new ByteArrayInputStream(bytes))) {
            Sheet sheet = wb.getSheetAt(0);
            int first = sheet.getFirstRowNum();
            for (int i = first + 1; i <= sheet.getLastRowNum(); i++) {
                Row r = sheet.getRow(i);
                if (r == null) {
                    continue;
                }
                String hoTen = cellStr(r.getCell(1));
                if (hoTen == null) {
                    continue;
                }
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("maHv", cellStr(r.getCell(0)));
                m.put("hoTen", hoTen);
                m.put("gioiTinh", cellInt(r.getCell(2)));
                m.put("ngaySinh", cellDate(r.getCell(3)));
                m.put("email", cellStr(r.getCell(4)));
                m.put("sdt", cellStr(r.getCell(5)));
                m.put("diaChi", cellStr(r.getCell(6)));
                m.put("xaphuongId", cellInt(r.getCell(7)));
                rows.add(m);
            }
        } catch (Exception e) {
            throw new AppSqlException("TMS_LOI_DOC_FILE: Lỗi đọc file Excel: " + e.getMessage());
        }
        return rows;
    }

    // ---------- Export Excel ----------
    public byte[] exportExcel(HocVienSearchDto dto) throws AppSqlException {
        dto.setPageNumber(1);
        dto.setPageSize(1000000);
        List<Map<String, Object>> items = doSearch(dto, new SqlParameter("p_total", Types.BIGINT));
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            Sheet sh = wb.createSheet("HocVien");
            String[] headers = {"Mã HV", "Họ tên", "Giới tính", "Ngày sinh", "Email", "SĐT", "Địa chỉ", "Xã/Phường"};
            Row h = sh.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                h.createCell(i).setCellValue(headers[i]);
            }
            int rowIdx = 1;
            for (Map<String, Object> it : items) {
                Row r = sh.createRow(rowIdx++);
                r.createCell(0).setCellValue(str(it.get("ma_hv")));
                r.createCell(1).setCellValue(str(it.get("ho_ten")));
                r.createCell(2).setCellValue(str(it.get("gioi_tinh")));
                r.createCell(3).setCellValue(str(it.get("ngay_sinh")));
                r.createCell(4).setCellValue(str(it.get("email")));
                r.createCell(5).setCellValue(str(it.get("sdt")));
                r.createCell(6).setCellValue(str(it.get("dia_chi")));
                r.createCell(7).setCellValue(str(it.get("xa_phuong_ten")));
            }
            wb.write(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new AppSqlException("TMS_LOI_XUAT_FILE: Lỗi xuất Excel: " + e.getMessage());
        }
    }

    // ---------- Avatar (MinIO) ----------
    public Map<String, Object> setAvatar(Integer id, byte[] bytes, String originalName) throws AppSqlException {
        String mime = new Tika().detect(bytes);
        if (mime == null || !mime.toLowerCase().startsWith("image/")) {
            throw new AppSqlException("TMS_ANH_SAI_DINH_DANG: File ảnh không hợp lệ. MIME=" + mime);
        }
        String ext = originalName != null && originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf('.')) : ".img";
        String objectName = "hoc-vien/" + id + "/avatar" + ext;
        String url;
        try {
            url = minioStorage.upload(objectName, bytes, mime);
        } catch (StorageException e) {
            throw new AppSqlException("TMS_LOI_LUU_ANH: " + e.getMessage());
        }
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        p.add(new SqlParameter("p_anh_url", url, Types.VARCHAR));
        return dbContext.executeSpToMap("sp_hocvien_set_avatar", p);
    }

    // ---------- Dropdown địa giới 3 cấp ----------
    public List<Map<String, Object>> tinh() throws AppSqlException {
        return dbContext.executeSpToListMap("sp_diachi_tinh", new ArrayList<>());
    }

    public List<Map<String, Object>> quanHuyen(Integer tinhId) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_tinh_id", tinhId, Types.INTEGER));
        return dbContext.executeSpToListMap("sp_diachi_quanhuyen", p);
    }

    public List<Map<String, Object>> xaPhuong(Integer huyenId) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_quanhuyen_id", huyenId, Types.INTEGER));
        return dbContext.executeSpToListMap("sp_diachi_xaphuong", p);
    }

    // ---------- Cell helpers ----------
    private String cellStr(Cell c) {
        if (c == null) {
            return null;
        }
        String s = FMT.formatCellValue(c);
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    private Integer cellInt(Cell c) {
        String s = cellStr(c);
        if (s == null) {
            return null;
        }
        try {
            return (int) Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String cellDate(Cell c) {
        if (c == null) {
            return null;
        }
        if (c.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(c)) {
            return c.getLocalDateTimeCellValue().toLocalDate().toString();
        }
        return cellStr(c);
    }

    private String str(Object o) {
        return o == null ? "" : o.toString();
    }
}
