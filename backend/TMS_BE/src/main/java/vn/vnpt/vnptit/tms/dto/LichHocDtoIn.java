package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.ModelValidation;

import javax.validation.constraints.NotNull;

/**
 * Chi tiết lịch học (nested trong LopHocDtoIn) — Đối tượng 5.
 */
public class LichHocDtoIn {

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer thu;

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer caHocId;

    private Integer phongId;

    public Integer getThu() {
        return thu;
    }

    public void setThu(Integer thu) {
        this.thu = thu;
    }

    public Integer getCaHocId() {
        return caHocId;
    }

    public void setCaHocId(Integer caHocId) {
        this.caHocId = caHocId;
    }

    public Integer getPhongId() {
        return phongId;
    }

    public void setPhongId(Integer phongId) {
        this.phongId = phongId;
    }
}
