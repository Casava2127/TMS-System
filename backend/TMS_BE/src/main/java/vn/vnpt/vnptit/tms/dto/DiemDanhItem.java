package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.ModelValidation;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * Một dòng điểm danh (nested trong DiemDanhBatchDtoIn) — Đối tượng 8.
 * trangThai: CO_MAT | VANG | TRE.
 */
public class DiemDanhItem {

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer hocVienId;

    @NotEmpty(message = ModelValidation.NOT_EMPTY)
    private String trangThai;

    private String ghiChu;

    public Integer getHocVienId() {
        return hocVienId;
    }

    public void setHocVienId(Integer hocVienId) {
        this.hocVienId = hocVienId;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
