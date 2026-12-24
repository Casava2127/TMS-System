package vn.vnpt.vnptit.tms.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.message.ApiResult;
import vn.vnpt.vnptit.tms.dto.DiemThiDtoIn;
import vn.vnpt.vnptit.tms.service.DiemThiService;

import javax.validation.Valid;

/** Controller Điểm thi (Đối tượng 9) — nhập điểm (SP tính tổng kết + xếp loại), bảng điểm lớp. */
@RestController
@RequestMapping("/diem-thi")
public class DiemThiController {

    private final DiemThiService service;

    public DiemThiController(DiemThiService service) {
        this.service = service;
    }

    @Operation(summary = "Nhập điểm (SP tính điểm tổng kết & xếp loại bằng CASE)")
    @PostMapping("/nhap")
    public ResponseEntity<ApiResult> nhap(@Valid @RequestBody DiemThiDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.nhap(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Bảng điểm theo lớp")
    @GetMapping("/lop/{lopId}")
    public ResponseEntity<ApiResult> bangDiemLop(@PathVariable Integer lopId) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.bangDiemLop(lopId));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }
}
