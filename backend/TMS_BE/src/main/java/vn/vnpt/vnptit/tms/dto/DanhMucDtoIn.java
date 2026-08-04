package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.ModelValidation;

import javax.validation.constraints.NotEmpty;

/**
 * Request tạo/cập nhật Danh mục dùng chung (Đối tượng 1).
 */
public class DanhMucDtoIn {

    @NotEmpty(message = ModelValidation.NOT_EMPTY)
    private String loaiDm;

    @NotEmpty(message = ModelValidation.NOT_EMPTY)
    private String ma;

    @NotEmpty(message = ModelValidation.NOT_EMPTY)
    private String ten;

    private Integer thuTu;

    private Integer trangThai;

    public String getLoaiDm() {
        return loaiDm;
    }

    public void setLoaiDm(String loaiDm) {
        this.loaiDm = loaiDm;
    }

    public String getMa() {
        return ma;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public Integer getThuTu() {
        return thuTu;
    }

    public void setThuTu(Integer thuTu) {
        this.thuTu = thuTu;
    }

    public Integer getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(Integer trangThai) {
        this.trangThai = trangThai;
    }
}
