package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.ModelValidation;

import javax.validation.constraints.NotNull;

/**
 * Request cấp chứng chỉ (Đối tượng 10). File PDF (Base64) đính kèm ở tầng controller/multipart.
 */
public class CapChungChiDtoIn {

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer dangKyId;

    private String nguoiKy;

    public Integer getDangKyId() {
        return dangKyId;
    }

    public void setDangKyId(Integer dangKyId) {
        this.dangKyId = dangKyId;
    }

    public String getNguoiKy() {
        return nguoiKy;
    }

    public void setNguoiKy(String nguoiKy) {
        this.nguoiKy = nguoiKy;
    }
}
