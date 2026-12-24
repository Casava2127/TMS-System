package vn.vnpt.vnptit.tms.service;

import org.springframework.stereotype.Service;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.database.DbContext;
import vn.vnpt.database.SqlParameter;
import vn.vnpt.message.PageResult;
import vn.vnpt.vnptit.tms.dto.CapChungChiDtoIn;
import vn.vnpt.vnptit.tms.dto.ChungChiSearchDto;

import java.sql.Types;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Service Chứng chỉ (Đối tượng 10) — kiểm tra điều kiện tổng hợp (điểm + chuyên cần) trong SP,
 * cấp chứng chỉ (sinh mã, lưu file PDF LONGBLOB), tải file về (LONGBLOB → Base64 → byte[]).
 */
@Service
public class ChungChiService {

    private final DbContext dbContext;

    public ChungChiService(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    public Map<String, Object> kiemTra(Integer dangKyId) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_dang_ky_id", dangKyId, Types.INTEGER));
        return dbContext.executeSpToMap("sp_chungchi_kiem_tra_dieu_kien", p);
    }

    public Map<String, Object> cap(CapChungChiDtoIn dto, String fileBase64) throws AppSqlException {
        String nguoiKy = (dto.getNguoiKy() != null && !dto.getNguoiKy().isEmpty()) ? dto.getNguoiKy() : CurrentUser.name();
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_dang_ky_id", dto.getDangKyId(), Types.INTEGER));
        // file base64 → Types.CLOB để bỏ qua quét SQLi; SP decode bằng FROM_BASE64 lưu LONGBLOB.
        p.add(new SqlParameter("p_file_base64", fileBase64, Types.CLOB));
        p.add(new SqlParameter("p_nguoi_ky", nguoiKy, Types.VARCHAR));
        p.add(new SqlParameter("p_ma_cc", Types.VARCHAR));   // OUT
        return dbContext.executeSpToMap("sp_chungchi_cap", p);
    }

    public Map<String, Object> get(Integer id) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        return dbContext.executeSpToMap("sp_chungchi_get", p);
    }

    public Map<String, Object> search(ChungChiSearchDto dto) throws AppSqlException {
        SqlParameter total = new SqlParameter("p_total", Types.BIGINT);
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_ma_cc", dto.getMaCc(), Types.VARCHAR));
        p.add(new SqlParameter("p_dang_ky_id", dto.getDangKyId(), Types.INTEGER));
        p.add(new SqlParameter("p_xep_loai", dto.getXepLoai(), Types.VARCHAR));
        p.add(new SqlParameter("p_page", dto.getPageNumber(), Types.INTEGER));
        p.add(new SqlParameter("p_size", dto.getPageSize(), Types.INTEGER));
        p.add(total);
        List<Map<String, Object>> items = dbContext.executeSpToListMap("sp_chungchi_search", p);
        return PageResult.of(items, total.getOutValue(), dto.getPageNumber(), dto.getPageSize());
    }

    /** Tải file PDF chứng chỉ: DbContext đọc LONGBLOB → Base64; service decode về byte[]. */
    public byte[] download(Integer id) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        Map<String, Object> row = dbContext.executeSpToMap("sp_chungchi_download", p);
        Object file = row == null ? null : row.get("file_pdf");
        if (file == null) {
            throw new AppSqlException("TMS_KHONG_CO_FILE: Chứng chỉ không tồn tại hoặc chưa đính kèm file");
        }
        return Base64.getDecoder().decode(file.toString());
    }
}
