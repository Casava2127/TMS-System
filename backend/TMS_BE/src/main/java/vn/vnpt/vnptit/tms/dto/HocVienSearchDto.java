package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.PaginationInput;

/**
 * Request tìm kiếm Học viên (Đối tượng 2) — kế thừa phân trang.
 */
public class HocVienSearchDto extends PaginationInput {

    private String hoTen;
    private String sdt;
    private Integer gioiTinh;
    private String ngaySinhMin;
    private String ngaySinhMax;
    private Integer tinhId;
    private Integer quanHuyenId;
    private Integer xaPhuongId;

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }

    public Integer getGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(Integer gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public String getNgaySinhMin() {
        return ngaySinhMin;
    }

    public void setNgaySinhMin(String ngaySinhMin) {
        this.ngaySinhMin = ngaySinhMin;
    }

    public String getNgaySinhMax() {
        return ngaySinhMax;
    }

    public void setNgaySinhMax(String ngaySinhMax) {
        this.ngaySinhMax = ngaySinhMax;
    }

    public Integer getTinhId() {
        return tinhId;
    }

    public void setTinhId(Integer tinhId) {
        this.tinhId = tinhId;
    }

    public Integer getQuanHuyenId() {
        return quanHuyenId;
    }

    public void setQuanHuyenId(Integer quanHuyenId) {
        this.quanHuyenId = quanHuyenId;
    }

    public Integer getXaPhuongId() {
        return xaPhuongId;
    }

    public void setXaPhuongId(Integer xaPhuongId) {
        this.xaPhuongId = xaPhuongId;
    }
}
