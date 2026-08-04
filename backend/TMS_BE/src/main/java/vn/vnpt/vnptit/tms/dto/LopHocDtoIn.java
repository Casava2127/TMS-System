package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.ModelValidation;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.List;

/**
 * Request tạo/cập nhật Lớp học kèm danh sách lịch học (Đối tượng 5).
 * lichHoc sẽ được đóng gói JSON và parse bằng JSON_TABLE trong SP.
 */
public class LopHocDtoIn {

    private String maLop;

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer khoaHocId;

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer giaoVienId;

    private Integer phongHocId;

    private String ngayKhaiGiang;

    @Positive(message = ModelValidation.POSITIVE)
    private Integer siSoMax;

    @Valid
    private List<LichHocDtoIn> lichHoc;

    public String getMaLop() {
        return maLop;
    }

    public void setMaLop(String maLop) {
        this.maLop = maLop;
    }

    public Integer getKhoaHocId() {
        return khoaHocId;
    }

    public void setKhoaHocId(Integer khoaHocId) {
        this.khoaHocId = khoaHocId;
    }

    public Integer getGiaoVienId() {
        return giaoVienId;
    }

    public void setGiaoVienId(Integer giaoVienId) {
        this.giaoVienId = giaoVienId;
    }

    public Integer getPhongHocId() {
        return phongHocId;
    }

    public void setPhongHocId(Integer phongHocId) {
        this.phongHocId = phongHocId;
    }

    public String getNgayKhaiGiang() {
        return ngayKhaiGiang;
    }

    public void setNgayKhaiGiang(String ngayKhaiGiang) {
        this.ngayKhaiGiang = ngayKhaiGiang;
    }

    public Integer getSiSoMax() {
        return siSoMax;
    }

    public void setSiSoMax(Integer siSoMax) {
        this.siSoMax = siSoMax;
    }

    public List<LichHocDtoIn> getLichHoc() {
        return lichHoc;
    }

    public void setLichHoc(List<LichHocDtoIn> lichHoc) {
        this.lichHoc = lichHoc;
    }
}
