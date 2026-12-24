package vn.vnpt.vnptit.tms.model;

import java.math.BigDecimal;

/**
 * Model Khóa học (Đối tượng 4) — POJO khớp cột bảng {@code khoa_hoc}.
 * Minh hoạ nhóm "map result set → Entity": DbContext.executeSpToEntities(..., KhoaHocModel.class)
 * (map theo tên cột snake_case ↔ field camelCase) và {@link KhoaHocMapper} (RowMapper tường minh).
 */
public class KhoaHocModel {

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
