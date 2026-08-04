package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.PaginationInput;

/**
 * Request tìm kiếm Lớp học (Đối tượng 5).
 */
public class LopHocSearchDto extends PaginationInput {

    private String maLop;
    private Integer khoaHocId;
    private Integer giaoVienId;
    private Integer trangThai;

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

    public Integer getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(Integer trangThai) {
        this.trangThai = trangThai;
    }
}
