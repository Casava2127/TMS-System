package vn.vnpt.vnptit.tms.dto;

/**
 * Response một bản ghi điểm danh (Đối tượng 8).
 */
public class DiemDanhDtoOut {

    private Integer id;
    private Integer lopHocId;
    private Integer buoiSo;
    private Integer hocVienId;
    private String ngay;
    private String trangThai;
    private String ghiChu;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getLopHocId() {
        return lopHocId;
    }

    public void setLopHocId(Integer lopHocId) {
        this.lopHocId = lopHocId;
    }

    public Integer getBuoiSo() {
        return buoiSo;
    }

    public void setBuoiSo(Integer buoiSo) {
        this.buoiSo = buoiSo;
    }

    public Integer getHocVienId() {
        return hocVienId;
    }

    public void setHocVienId(Integer hocVienId) {
        this.hocVienId = hocVienId;
    }

    public String getNgay() {
        return ngay;
    }

    public void setNgay(String ngay) {
        this.ngay = ngay;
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
