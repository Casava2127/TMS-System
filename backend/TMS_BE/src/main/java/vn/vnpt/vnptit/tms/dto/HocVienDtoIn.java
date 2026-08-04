package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.ModelValidation;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * Request tạo/cập nhật Học viên (Đối tượng 2).
 * ngaySinh dạng chuỗi yyyy-MM-dd (sẽ validate bằng @StringDate khi validator sẵn sàng).
 */
public class HocVienDtoIn {

    private String maHv;

    @NotEmpty(message = ModelValidation.NOT_EMPTY)
    private String hoTen;

    private Integer gioiTinh;

    @NotEmpty(message = ModelValidation.NOT_EMPTY)
    private String ngaySinh;

    @Email(message = ModelValidation.INVALID)
    private String email;

    @Pattern(regexp = "\\d{10}", message = ModelValidation.INVALID)
    private String sdt;

    private String diaChi;

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer xaphuongId;

    public String getMaHv() {
        return maHv;
    }

    public void setMaHv(String maHv) {
        this.maHv = maHv;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public Integer getGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(Integer gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public String getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(String ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public Integer getXaphuongId() {
        return xaphuongId;
    }

    public void setXaphuongId(Integer xaphuongId) {
        this.xaphuongId = xaphuongId;
    }
}
