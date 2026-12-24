package vn.vnpt.vnptit.tms.model;

import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.StatementContext;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

/**
 * RowMapper tường minh cho Khóa học (Đối tượng 4).
 * <p>Hỗ trợ 2 đường map result set → {@link KhoaHocModel}:
 * <ul>
 *   <li>{@link #map(ResultSet, StatementContext)} — chuẩn JDBI {@link RowMapper}.</li>
 *   <li>{@link #fromMap(Map)} — map từ {@code Map<String,Object>} do DbContext đọc sẵn (MySQL
 *       trả result set trực tiếp), dùng ở tầng Service khi cần map thủ công.</li>
 * </ul>
 */
public class KhoaHocMapper implements RowMapper<KhoaHocModel> {

    @Override
    public KhoaHocModel map(ResultSet rs, StatementContext ctx) throws SQLException {
        KhoaHocModel m = new KhoaHocModel();
        m.setId(rs.getInt("id"));
        m.setMaKh(rs.getString("ma_kh"));
        m.setTenKh(rs.getString("ten_kh"));
        m.setTrinhDoId((Integer) rs.getObject("trinh_do_id"));
        m.setSoBuoi((Integer) rs.getObject("so_buoi"));
        m.setHocPhi(rs.getBigDecimal("hoc_phi"));
        m.setMoTa(rs.getString("mo_ta"));
        m.setTrangThai((Integer) rs.getObject("trang_thai"));
        return m;
    }

    /** Map 1 dòng {@code Map<String,Object>} (DbContext đã đọc) → KhoaHocModel. */
    public static KhoaHocModel fromMap(Map<String, Object> row) {
        if (row == null) {
            return null;
        }
        KhoaHocModel m = new KhoaHocModel();
        m.setId(toInt(row.get("id")));
        m.setMaKh(toStr(row.get("ma_kh")));
        m.setTenKh(toStr(row.get("ten_kh")));
        m.setTrinhDoId(toInt(row.get("trinh_do_id")));
        m.setSoBuoi(toInt(row.get("so_buoi")));
        m.setHocPhi(toDecimal(row.get("hoc_phi")));
        m.setMoTa(toStr(row.get("mo_ta")));
        m.setTrangThai(toInt(row.get("trang_thai")));
        return m;
    }

    private static String toStr(Object v) {
        return v == null ? null : v.toString();
    }

    private static Integer toInt(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        return Integer.valueOf(v.toString());
    }

    private static BigDecimal toDecimal(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof BigDecimal) {
            return (BigDecimal) v;
        }
        return new BigDecimal(v.toString());
    }
}
