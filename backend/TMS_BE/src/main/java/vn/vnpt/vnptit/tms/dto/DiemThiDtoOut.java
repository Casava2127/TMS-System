package vn.vnpt.vnptit.tms.dto;

import java.math.BigDecimal;

/**
 * Response điểm thi/kết quả (Đối tượng 9).
 */
public class DiemThiDtoOut {

    private Integer id;
    private Integer dangKyId;
    private BigDecimal diemGk;
    private BigDecimal diemCk;
    private BigDecimal diemTk;
    private String xepLoai;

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

    public BigDecimal getDiemGk() {
        return diemGk;
    }

    public void setDiemGk(BigDecimal diemGk) {
        this.diemGk = diemGk;
    }

    public BigDecimal getDiemCk() {
        return diemCk;
    }

    public void setDiemCk(BigDecimal diemCk) {
        this.diemCk = diemCk;
    }

    public BigDecimal getDiemTk() {
        return diemTk;
    }

    public void setDiemTk(BigDecimal diemTk) {
        this.diemTk = diemTk;
    }

    public String getXepLoai() {
        return xepLoai;
    }

    public void setXepLoai(String xepLoai) {
        this.xepLoai = xepLoai;
    }
}
