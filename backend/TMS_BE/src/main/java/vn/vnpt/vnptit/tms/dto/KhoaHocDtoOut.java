package vn.vnpt.vnptit.tms.dto;

import java.math.BigDecimal;

/**
 * Response Khóa học (Đối tượng 4).
 * Lưu ý: đối tượng này minh hoạ map result set → Entity qua KhoaHocModel/KhoaHocMapper (package model).
 */
public class KhoaHocDtoOut {

    private Integer id;
    private String maKh;
    private String tenKh;
    private Integer trinhDoId;
    private Integer soBuoi;
    private BigDecimal hocPhi;
    private String moTa;
    private Integer trangThai;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMaKh() {
        return maKh;
    }

    public void setMaKh(String maKh) {
        this.maKh = maKh;
    }

    public String getTenKh() {
        return tenKh;
    }

    public void setTenKh(String tenKh) {
        this.tenKh = tenKh;
    }

    public Integer getTrinhDoId() {
        return trinhDoId;
    }

    public void setTrinhDoId(Integer trinhDoId) {
        this.trinhDoId = trinhDoId;
    }

    public Integer getSoBuoi() {
        return soBuoi;
    }

    public void setSoBuoi(Integer soBuoi) {
        this.soBuoi = soBuoi;
    }

    public BigDecimal getHocPhi() {
        return hocPhi;
    }

    public void setHocPhi(BigDecimal hocPhi) {
        this.hocPhi = hocPhi;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public Integer getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(Integer trangThai) {
        this.trangThai = trangThai;
    }
}
