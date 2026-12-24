package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.PaginationInput;

/**
 * Request tìm kiếm Đăng ký học (Đối tượng 6) — kế thừa phân trang.
 */
public class DangKySearchDto extends PaginationInput {

    private Integer hocVienId;
    private Integer lopHocId;
    private String trangThai;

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

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}
