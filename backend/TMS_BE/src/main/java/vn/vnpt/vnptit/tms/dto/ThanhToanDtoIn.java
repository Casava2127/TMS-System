package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.ModelValidation;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * Request thanh toán học phí (Đối tượng 7).
 */
public class ThanhToanDtoIn {

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer hocPhiId;

    @NotNull(message = ModelValidation.NOT_NULL)
    @Positive(message = ModelValidation.POSITIVE)
    private BigDecimal soTien;

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer hinhThucTtId;

    public Integer getHocPhiId() {
        return hocPhiId;
    }

    public void setHocPhiId(Integer hocPhiId) {
        this.hocPhiId = hocPhiId;
    }

    public BigDecimal getSoTien() {
        return soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien;
    }

    public Integer getHinhThucTtId() {
        return hinhThucTtId;
    }

    public void setHinhThucTtId(Integer hinhThucTtId) {
        this.hinhThucTtId = hinhThucTtId;
    }
}
