package vn.vnpt.vnptit.tms.dto;

import java.util.List;

/**
 * Response master-detail của Lớp học (Đối tượng 5):
 * gộp thông tin lớp + danh sách lịch học từ SP trả nhiều result set.
 */
public class LopHocDetailDtoOut {

    private LopHocDtoOut lop;
    private List<LichHocDtoOut> lichHoc;

    public LopHocDtoOut getLop() {
        return lop;
    }

    public void setLop(LopHocDtoOut lop) {
        this.lop = lop;
    }

    public List<LichHocDtoOut> getLichHoc() {
        return lichHoc;
    }

    public void setLichHoc(List<LichHocDtoOut> lichHoc) {
        this.lichHoc = lichHoc;
    }
}
