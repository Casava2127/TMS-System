package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.ModelValidation;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Request điểm danh hàng loạt cả lớp trong 1 buổi (Đối tượng 8).
 * danhSach được đóng gói JSON → upsert bằng JSON_TABLE + ON DUPLICATE KEY UPDATE trong SP.
 */
public class DiemDanhBatchDtoIn {

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer lopHocId;

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer buoiSo;

    @NotEmpty(message = ModelValidation.NOT_EMPTY)
    private String ngay;

    @NotEmpty(message = ModelValidation.NOT_EMPTY)
    @Valid
    private List<DiemDanhItem> danhSach;

    public Integer getLopHocId() {
        return lopHocId;
    }

    public void setLopHocId(Integer lopHocId) {
        this.lopHocId = lopHocId;
    }

    public Integer getBuoiSo() {
        return buoiSo;
    }

    public void setBuoiSo(Integer buoiSo) {
        this.buoiSo = buoiSo;
    }

    public String getNgay() {
        return ngay;
    }

    public void setNgay(String ngay) {
        this.ngay = ngay;
    }

    public List<DiemDanhItem> getDanhSach() {
        return danhSach;
    }

    public void setDanhSach(List<DiemDanhItem> danhSach) {
        this.danhSach = danhSach;
    }
}
