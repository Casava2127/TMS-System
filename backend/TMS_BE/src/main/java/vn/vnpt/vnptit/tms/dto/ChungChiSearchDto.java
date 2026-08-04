package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.PaginationInput;

/**
 * Request tìm kiếm chứng chỉ (Đối tượng 10).
 */
public class ChungChiSearchDto extends PaginationInput {

    private String maCc;
    private Integer dangKyId;
    private String xepLoai;

    public String getMaCc() {
        return maCc;
    }

    public void setMaCc(String maCc) {
        this.maCc = maCc;
    }

    public Integer getDangKyId() {
        return dangKyId;
    }

    public void setDangKyId(Integer dangKyId) {
        this.dangKyId = dangKyId;
    }

    public String getXepLoai() {
        return xepLoai;
    }

    public void setXepLoai(String xepLoai) {
        this.xepLoai = xepLoai;
    }
}
