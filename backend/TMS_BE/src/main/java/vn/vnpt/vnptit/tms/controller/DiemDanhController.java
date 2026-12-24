package vn.vnpt.vnptit.tms.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.message.ApiResult;
import vn.vnpt.vnptit.tms.dto.DiemDanhBatchDtoIn;
import vn.vnpt.vnptit.tms.service.DiemDanhService;

import javax.validation.Valid;

/** Controller Điểm danh (Đối tượng 8) — ghi batch cả lớp (upsert), xem theo buổi, thống kê chuyên cần. */
@RestController
@RequestMapping("/diem-danh")
public class DiemDanhController {

    private final DiemDanhService service;

    public DiemDanhController(DiemDanhService service) {
        this.service = service;
    }

    @Operation(summary = "Điểm danh hàng loạt 1 buổi (JSON_TABLE + ON DUPLICATE KEY)")
    @PostMapping("/batch")
    public ResponseEntity<ApiResult> batch(@Valid @RequestBody DiemDanhBatchDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.batch(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Danh sách điểm danh theo buổi")
    @PostMapping("/buoi")
    public ResponseEntity<ApiResult> theoBuoi(@RequestParam Integer lopHocId, @RequestParam Integer buoiSo) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.theoBuoi(lopHocId, buoiSo));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Thống kê chuyên cần của học viên trong lớp")
    @GetMapping("/thong-ke")
    public ResponseEntity<ApiResult> thongKe(@RequestParam Integer hocVienId, @RequestParam Integer lopId) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.thongKe(hocVienId, lopId));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }
}
