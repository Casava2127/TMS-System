package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.ModelValidation;

import javax.validation.constraints.NotNull;

/**
 * Request đăng ký học (Đối tượng 6). nguoi_tao lấy từ AppRequestContext, không nhận từ client.
 */
public class DangKyDtoIn {

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer hocVienId;

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer lopHocId;

    public Integer getHocVienId() {
        return hocVienId;
    }

    public void setHocVienId(Integer hocVienId) {
        this.hocVienId = hocVienId;
    }

    public Integer getLopHocId() {
        return lopHocId;
    }

    public void setLopHocId(Integer lopHocId) {
        this.lopHocId = lopHocId;
    }
}
