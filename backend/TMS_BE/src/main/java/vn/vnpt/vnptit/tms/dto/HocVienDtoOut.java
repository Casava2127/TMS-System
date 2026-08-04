package vn.vnpt.vnptit.tms.dto;

/**
 * Response Học viên (Đối tượng 2).
 */
public class HocVienDtoOut {

    private Integer id;
    private String maHv;
    private String hoTen;
    private Integer gioiTinh;
    private String ngaySinh;
    private String email;
    private String sdt;
    private String diaChi;
    private Integer xaphuongId;
    private String anhUrl;
    private String ngayTao;
    private String nguoiTao;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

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

    public String getAnhUrl() {
        return anhUrl;
    }

    public void setAnhUrl(String anhUrl) {
        this.anhUrl = anhUrl;
    }

    public String getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(String ngayTao) {
        this.ngayTao = ngayTao;
    }

    public String getNguoiTao() {
        return nguoiTao;
    }

    public void setNguoiTao(String nguoiTao) {
        this.nguoiTao = nguoiTao;
    }
}
