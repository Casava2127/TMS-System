package vn.vnpt.vnptit.tms.service;

import org.springframework.stereotype.Service;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.database.ConnectionManager;
import vn.vnpt.database.DbContext;
import vn.vnpt.database.SqlParameter;
import vn.vnpt.vnptit.tms.dto.DoanhThuSearchDto;
import vn.vnpt.vnptit.tms.dto.ThanhToanDtoIn;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service Học phí / Thanh toán (Đối tượng 7) — thanh toán từng phần (cộng dồn, chặn thu vượt trong SP),
 * tra công nợ, báo cáo doanh thu (SUM/GROUP BY). Báo cáo minh hoạ đọc nguồn FINANCE (A.6.16).
 */
@Service
public class HocPhiService {

    private final DbContext dbContext;

    public HocPhiService(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    public Map<String, Object> thanhToan(ThanhToanDtoIn dto) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_hoc_phi_id", dto.getHocPhiId(), Types.INTEGER));
        p.add(new SqlParameter("p_so_tien", dto.getSoTien(), Types.DECIMAL));
        p.add(new SqlParameter("p_hinh_thuc_tt", dto.getHinhThucTtId(), Types.INTEGER));
        p.add(new SqlParameter("p_nguoi_thu", CurrentUser.name(), Types.VARCHAR));
        return dbContext.executeSpToMap("sp_hocphi_thanh_toan", p);
    }

    public List<Map<String, Object>> congNo(Integer hocVienId) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_hoc_vien_id", hocVienId, Types.INTEGER));
        return dbContext.executeSpToListMap("sp_hocphi_congno_hocvien", p);
    }

    /**
     * Báo cáo doanh thu theo tháng — chuyển DbContext sang nguồn FINANCE (A.6.16) rồi khôi phục DEFAULT.
     * (ConnectionManager hiện fallback về DEFAULT nên an toàn khi chưa cấu hình pool FINANCE riêng.)
     */
    public List<Map<String, Object>> doanhThu(DoanhThuSearchDto dto) throws AppSqlException {
        try {
            dbContext.setConnection(ConnectionManager.Connections.FINANCE);
            List<SqlParameter> p = new ArrayList<>();
            p.add(new SqlParameter("p_tu_ngay", dto.getTuNgay(), Types.VARCHAR));
            p.add(new SqlParameter("p_den_ngay", dto.getDenNgay(), Types.VARCHAR));
            p.add(new SqlParameter("p_khoa_hoc_id", dto.getKhoaHocId(), Types.INTEGER));
            return dbContext.executeSpToListMap("sp_doanhthu_thongke", p);
        } finally {
            dbContext.setConnection(ConnectionManager.Connections.DEFAULT);
        }
    }
}
