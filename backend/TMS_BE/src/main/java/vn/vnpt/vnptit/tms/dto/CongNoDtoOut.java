package vn.vnpt.vnptit.tms.dto;

import java.math.BigDecimal;

/**
 * Response tổng hợp công nợ học phí của một học viên (Đối tượng 7).
 */
public class CongNoDtoOut {

    private Integer hocVienId;
    private BigDecimal tongPhaiThu;
    private BigDecimal tongDaThu;
    private BigDecimal conLai;

    public Integer getHocVienId() {
        return hocVienId;
    }

    public void setHocVienId(Integer hocVienId) {
        this.hocVienId = hocVienId;
    }

    public BigDecimal getTongPhaiThu() {
        return tongPhaiThu;
    }

    public void setTongPhaiThu(BigDecimal tongPhaiThu) {
        this.tongPhaiThu = tongPhaiThu;
    }

    public BigDecimal getTongDaThu() {
        return tongDaThu;
    }

    public void setTongDaThu(BigDecimal tongDaThu) {
        this.tongDaThu = tongDaThu;
    }

    public BigDecimal getConLai() {
        return conLai;
    }

    public void setConLai(BigDecimal conLai) {
        this.conLai = conLai;
    }
}
