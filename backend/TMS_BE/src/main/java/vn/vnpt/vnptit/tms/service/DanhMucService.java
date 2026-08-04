package vn.vnpt.vnptit.tms.service;

import org.springframework.stereotype.Service;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.database.DbContext;
import vn.vnpt.database.SqlParameter;
import vn.vnpt.vnptit.tms.dto.DanhMucDtoIn;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service Danh mục (Đối tượng 1) — tầng Java "mỏng": chỉ build tham số và gọi SP.
 * Toàn bộ nghiệp vụ nằm trong Stored Procedure MySQL.
 */
@Service
public class DanhMucService {

    private final DbContext dbContext;

    public DanhMucService(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    /** GET danh mục theo loại → gọi sp_danhmuc_list_by_loai (1 result set). */
    public List<Map<String, Object>> listByLoai(String loaiDm) throws AppSqlException {
        List<SqlParameter> params = new ArrayList<>();
        params.add(new SqlParameter("p_loai_dm", loaiDm, Types.VARCHAR));
        return dbContext.executeSpToListMap("sp_danhmuc_list_by_loai", params);
    }

    /** POST tạo danh mục → gọi sp_danhmuc_create (INPUT), SP tự SIGNAL nếu trùng mã. */
    public Map<String, Object> create(DanhMucDtoIn dto) throws AppSqlException {
        List<SqlParameter> params = new ArrayList<>();
        params.add(new SqlParameter("p_loai_dm", dto.getLoaiDm(), Types.VARCHAR));
        params.add(new SqlParameter("p_ma", dto.getMa(), Types.VARCHAR));
        params.add(new SqlParameter("p_ten", dto.getTen(), Types.VARCHAR));
        params.add(new SqlParameter("p_thu_tu", dto.getThuTu(), Types.INTEGER));
        // sp_danhmuc_create trả về SELECT LAST_INSERT_ID() AS new_id (1 dòng)
        return dbContext.executeSpToMap("sp_danhmuc_create", params);
    }
}
