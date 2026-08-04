package vn.vnpt.vnptit.tms.dto;

/**
 * Response Quận/Huyện (dropdown cấp 2 cho Học viên).
 */
public class QuanHuyenDtoOut {

    private Integer id;
    private String ma;
    private String ten;
    private Integer tinhId;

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

    public Integer getTinhId() {
        return tinhId;
    }

    public void setTinhId(Integer tinhId) {
        this.tinhId = tinhId;
    }
}
