package vn.vnpt.vnptit.tms.dto;

/**
 * Response Tỉnh/Thành phố (dropdown cấp 1 cho Học viên).
 */
public class TinhDtoOut {

    private Integer id;
    private String ma;
    private String ten;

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
}
