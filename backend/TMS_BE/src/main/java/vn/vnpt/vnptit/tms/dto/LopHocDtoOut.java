package vn.vnpt.vnptit.tms.dto;

/**
 * Response thông tin Lớp học (Đối tượng 5).
 */
public class LopHocDtoOut {

    private Integer id;
    private String maLop;
    private Integer khoaHocId;
    private Integer giaoVienId;
    private Integer phongHocId;
    private String ngayKhaiGiang;
    private Integer siSoMax;
    private Integer siSo;
    private Integer trangThai;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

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

    public Integer getSiSo() {
        return siSo;
    }

    public void setSiSo(Integer siSo) {
        this.siSo = siSo;
    }

    public Integer getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(Integer trangThai) {
        this.trangThai = trangThai;
    }
}
