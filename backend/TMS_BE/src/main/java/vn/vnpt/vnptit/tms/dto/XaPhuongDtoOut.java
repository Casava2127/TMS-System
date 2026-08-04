package vn.vnpt.vnptit.tms.dto;

/**
 * Response Xã/Phường (dropdown cấp 3 cho Học viên).
 */
public class XaPhuongDtoOut {

    private Integer id;
    private String ma;
    private String ten;
    private Integer quanHuyenId;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public Integer getQuanHuyenId() {
        return quanHuyenId;
    }

    public void setQuanHuyenId(Integer quanHuyenId) {
        this.quanHuyenId = quanHuyenId;
    }
}
