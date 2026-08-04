package vn.vnpt.vnptit.tms.dto;

/**
 * Response Danh mục dùng chung (Đối tượng 1).
 */
public class DanhMucDtoOut {

    private Integer id;
    private String loaiDm;
    private String ma;
    private String ten;
    private Integer thuTu;
    private Integer trangThai;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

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
