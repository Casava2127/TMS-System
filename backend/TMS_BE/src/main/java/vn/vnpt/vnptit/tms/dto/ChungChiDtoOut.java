package vn.vnpt.vnptit.tms.dto;

/**
 * Response chứng chỉ (Đối tượng 10). Không trả file_pdf trong danh sách; tải riêng qua endpoint download.
 */
public class ChungChiDtoOut {

    private Integer id;
    private String maCc;
    private Integer dangKyId;
    private String ngayCap;
    private String xepLoai;
    private String nguoiKy;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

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

    public String getNgayCap() {
        return ngayCap;
    }

    public void setNgayCap(String ngayCap) {
        this.ngayCap = ngayCap;
    }

    public String getXepLoai() {
        return xepLoai;
    }

    public void setXepLoai(String xepLoai) {
        this.xepLoai = xepLoai;
    }

    public String getNguoiKy() {
        return nguoiKy;
    }

    public void setNguoiKy(String nguoiKy) {
        this.nguoiKy = nguoiKy;
    }
}
