package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.ModelValidation;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PositiveOrZero;

/**
 * Request tạo/cập nhật Giáo viên (Đối tượng 3).
 */
public class GiaoVienDtoIn {

    private String maGv;

    @NotEmpty(message = ModelValidation.NOT_EMPTY)
    private String hoTen;

    private String chuyenMon;

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer trinhDoId;

    @PositiveOrZero(message = ModelValidation.POSITIVE_OR_ZERO)
    private Integer soNamKn;

    private String ngayVaoLam;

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

    public String getNgayVaoLam() {
        return ngayVaoLam;
    }

    public void setNgayVaoLam(String ngayVaoLam) {
        this.ngayVaoLam = ngayVaoLam;
    }
}
