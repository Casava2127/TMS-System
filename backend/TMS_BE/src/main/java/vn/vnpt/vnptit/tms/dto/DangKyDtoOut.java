package vn.vnpt.vnptit.tms.dto;

/**
 * Response đăng ký học (Đối tượng 6) — kèm id sinh ra từ OUT param của SP enroll.
 */
public class DangKyDtoOut {

    private Integer id;
    private Integer hocVienId;
    private Integer lopHocId;
    private String ngayDk;
    private Integer trangThai;
    private String nguoiTao;
    private Integer hocPhiId;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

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

    public String getNgayDk() {
        return ngayDk;
    }

    public void setNgayDk(String ngayDk) {
        this.ngayDk = ngayDk;
    }

    public Integer getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(Integer trangThai) {
        this.trangThai = trangThai;
    }

    public String getNguoiTao() {
        return nguoiTao;
    }

    public void setNguoiTao(String nguoiTao) {
        this.nguoiTao = nguoiTao;
    }

    public Integer getHocPhiId() {
        return hocPhiId;
    }

    public void setHocPhiId(Integer hocPhiId) {
        this.hocPhiId = hocPhiId;
    }
}
