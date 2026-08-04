package vn.vnpt.vnptit.tms.dto;

import java.math.BigDecimal;

/**
 * Response một dòng thống kê doanh thu (SUM/GROUP BY theo tháng) — Đối tượng 7.
 */
public class DoanhThuDtoOut {

    private String thang;
    private Integer khoaHocId;
    private String tenKh;
    private BigDecimal tongDoanhThu;

    public String getThang() {
        return thang;
    }

    public void setThang(String thang) {
        this.thang = thang;
    }

    public Integer getKhoaHocId() {
        return khoaHocId;
    }

    public void setKhoaHocId(Integer khoaHocId) {
        this.khoaHocId = khoaHocId;
    }

    public String getTenKh() {
        return tenKh;
    }

    public void setTenKh(String tenKh) {
        this.tenKh = tenKh;
    }

    public BigDecimal getTongDoanhThu() {
        return tongDoanhThu;
    }

    public void setTongDoanhThu(BigDecimal tongDoanhThu) {
        this.tongDoanhThu = tongDoanhThu;
    }
}
