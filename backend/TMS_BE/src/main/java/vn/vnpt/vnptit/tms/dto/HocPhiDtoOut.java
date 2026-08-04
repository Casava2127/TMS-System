package vn.vnpt.vnptit.tms.dto;

import java.math.BigDecimal;

/**
 * Response công nợ học phí của một đăng ký (Đối tượng 7).
 */
public class HocPhiDtoOut {

    private Integer id;
    private Integer dangKyId;
    private BigDecimal soTienPhaiThu;
    private BigDecimal soTienDaThu;
    private Integer trangThai;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getDangKyId() {
        return dangKyId;
    }

    public void setDangKyId(Integer dangKyId) {
        this.dangKyId = dangKyId;
    }

    public BigDecimal getSoTienPhaiThu() {
        return soTienPhaiThu;
    }

    public void setSoTienPhaiThu(BigDecimal soTienPhaiThu) {
        this.soTienPhaiThu = soTienPhaiThu;
    }

    public BigDecimal getSoTienDaThu() {
        return soTienDaThu;
    }

    public void setSoTienDaThu(BigDecimal soTienDaThu) {
        this.soTienDaThu = soTienDaThu;
    }

    public Integer getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(Integer trangThai) {
        this.trangThai = trangThai;
    }
}
