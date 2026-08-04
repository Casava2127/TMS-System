package vn.vnpt.vnptit.tms.dto;

/**
 * Request báo cáo doanh thu theo khoảng ngày (Đối tượng 7).
 * tuNgay/denNgay dạng yyyy-MM-dd — sẽ validate bằng @StringDate khi validator sẵn sàng.
 */
public class DoanhThuSearchDto {

    private String tuNgay;
    private String denNgay;
    private Integer khoaHocId;

    public String getTuNgay() {
        return tuNgay;
    }

    public void setTuNgay(String tuNgay) {
        this.tuNgay = tuNgay;
    }

    public String getDenNgay() {
        return denNgay;
    }

    public void setDenNgay(String denNgay) {
        this.denNgay = denNgay;
    }

    public Integer getKhoaHocId() {
        return khoaHocId;
    }

    public void setKhoaHocId(Integer khoaHocId) {
        this.khoaHocId = khoaHocId;
    }
}
