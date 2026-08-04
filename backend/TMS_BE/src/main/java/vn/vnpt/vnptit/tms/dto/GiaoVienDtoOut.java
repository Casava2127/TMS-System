package vn.vnpt.vnptit.tms.dto;

/**
 * Response Giáo viên (Đối tượng 3).
 */
public class GiaoVienDtoOut {

    private Integer id;
    private String maGv;
    private String hoTen;
    private String chuyenMon;
    private Integer trinhDoId;
    private Integer soNamKn;
    private Integer trangThai;
    private String ngayVaoLam;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMaGv() {
        return maGv;
    }

    public void setMaGv(String maGv) {
        this.maGv = maGv;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getChuyenMon() {
        return chuyenMon;
    }

    public void setChuyenMon(String chuyenMon) {
        this.chuyenMon = chuyenMon;
    }

    public Integer getTrinhDoId() {
        return trinhDoId;
    }

    public void setTrinhDoId(Integer trinhDoId) {
        this.trinhDoId = trinhDoId;
    }

    public Integer getSoNamKn() {
        return soNamKn;
    }

    public void setSoNamKn(Integer soNamKn) {
        this.soNamKn = soNamKn;
    }

    public Integer getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(Integer trangThai) {
        this.trangThai = trangThai;
    }

    public String getNgayVaoLam() {
        return ngayVaoLam;
    }

    public void setNgayVaoLam(String ngayVaoLam) {
        this.ngayVaoLam = ngayVaoLam;
    }
}
