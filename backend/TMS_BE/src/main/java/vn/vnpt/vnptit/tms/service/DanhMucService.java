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

    /** GET danh mục theo id → gọi sp_danhmuc_get (dòng đầu). */
    public Map<String, Object> get(Integer id) throws AppSqlException {
        List<SqlParameter> params = new ArrayList<>();
        params.add(new SqlParameter("p_id", id, Types.INTEGER));
        return dbContext.executeSpToMap("sp_danhmuc_get", params);
    }

    /** POST tạo danh mục → gọi sp_danhmuc_create (INPUT), SP tự SIGNAL nếu trùng mã. */
    public Map<String, Object> create(DanhMucDtoIn dto) throws AppSqlException {
        List<SqlParameter> params = new ArrayList<>();
        params.add(new SqlParameter("p_loai_dm", dto.getLoaiDm(), Types.VARCHAR));
        params.add(new SqlParameter("p_ma", dto.getMa(), Types.VARCHAR));
        params.add(new SqlParameter("p_ten", dto.getTen(), Types.NVARCHAR));
        params.add(new SqlParameter("p_thu_tu", dto.getThuTu(), Types.INTEGER));
        // sp_danhmuc_create trả về SELECT LAST_INSERT_ID() AS new_id (1 dòng)
        return dbContext.executeSpToMap("sp_danhmuc_create", params);
    }

    /** POST cập nhật danh mục → gọi sp_danhmuc_update, SP SIGNAL nếu trùng/không tồn tại. */
    public Map<String, Object> update(Integer id, DanhMucDtoIn dto) throws AppSqlException {
        List<SqlParameter> params = new ArrayList<>();
        params.add(new SqlParameter("p_id", id, Types.INTEGER));
        params.add(new SqlParameter("p_loai_dm", dto.getLoaiDm(), Types.VARCHAR));
        params.add(new SqlParameter("p_ma", dto.getMa(), Types.VARCHAR));
        params.add(new SqlParameter("p_ten", dto.getTen(), Types.NVARCHAR));
        params.add(new SqlParameter("p_thu_tu", dto.getThuTu(), Types.INTEGER));
        params.add(new SqlParameter("p_trang_thai", dto.getTrangThai(), Types.INTEGER));
        return dbContext.executeSpToMap("sp_danhmuc_update", params);
    }

    /** POST xoá danh mục → gọi sp_danhmuc_delete, SP chặn xoá khi đang được tham chiếu. */
    public Map<String, Object> delete(Integer id) throws AppSqlException {
        List<SqlParameter> params = new ArrayList<>();
        params.add(new SqlParameter("p_id", id, Types.INTEGER));
        return dbContext.executeSpToMap("sp_danhmuc_delete", params);
    }
}
