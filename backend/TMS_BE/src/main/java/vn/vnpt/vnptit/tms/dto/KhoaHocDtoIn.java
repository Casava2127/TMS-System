package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.ModelValidation;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

/**
 * Request tạo/cập nhật Khóa học (Đối tượng 4).
 * moTa là text tự do — sẽ được jsoup sanitize ở tầng SP/service trước khi lưu.
 */
public class KhoaHocDtoIn {

    @NotEmpty(message = ModelValidation.NOT_EMPTY)
    private String tenKh;

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer trinhDoId;

    @Positive(message = ModelValidation.POSITIVE)
    private Integer soBuoi;

    @PositiveOrZero(message = ModelValidation.POSITIVE_OR_ZERO)
    private BigDecimal hocPhi;

    private String moTa;

    public String getTenKh() {
        return tenKh;
    }

    public void setTenKh(String tenKh) {
        this.tenKh = tenKh;
    }

    public Integer getTrinhDoId() {
        return trinhDoId;
    }

    public void setTrinhDoId(Integer trinhDoId) {
        this.trinhDoId = trinhDoId;
    }

    public Integer getSoBuoi() {
        return soBuoi;
    }

    public void setSoBuoi(Integer soBuoi) {
        this.soBuoi = soBuoi;
    }

    public BigDecimal getHocPhi() {
        return hocPhi;
    }

    public void setHocPhi(BigDecimal hocPhi) {
        this.hocPhi = hocPhi;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }
}
