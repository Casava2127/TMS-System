package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.ModelValidation;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Request nhập điểm thi (Đối tượng 9). Điểm tổng kết & xếp loại do SP tính.
 */
public class DiemThiDtoIn {

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer dangKyId;

    @NotNull(message = ModelValidation.NOT_NULL)
    @DecimalMin(value = "0", message = ModelValidation.MIN)
    @DecimalMax(value = "10", message = ModelValidation.MAX)
    private BigDecimal diemGk;

    @NotNull(message = ModelValidation.NOT_NULL)
    @DecimalMin(value = "0", message = ModelValidation.MIN)
    @DecimalMax(value = "10", message = ModelValidation.MAX)
    private BigDecimal diemCk;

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
}
