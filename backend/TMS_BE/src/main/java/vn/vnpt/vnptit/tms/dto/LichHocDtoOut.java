package vn.vnpt.vnptit.tms.dto;

/**
 * Response chi tiết lịch học (Đối tượng 5).
 */
public class LichHocDtoOut {

    private Integer id;
    private Integer lopHocId;
    private Integer thu;
    private Integer caHocId;
    private Integer phongId;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getLopHocId() {
        return lopHocId;
    }

    public void setLopHocId(Integer lopHocId) {
        this.lopHocId = lopHocId;
    }

    public Integer getThu() {
        return thu;
    }

    public void setThu(Integer thu) {
        this.thu = thu;
    }

    public Integer getCaHocId() {
        return caHocId;
    }

    public void setCaHocId(Integer caHocId) {
        this.caHocId = caHocId;
    }

    public Integer getPhongId() {
        return phongId;
    }

    public void setPhongId(Integer phongId) {
        this.phongId = phongId;
    }
}
