package vn.vnpt.vnptit.tms.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.message.ApiResult;
import vn.vnpt.vnptit.tms.dto.DangKyDtoIn;
import vn.vnpt.vnptit.tms.dto.DangKySearchDto;
import vn.vnpt.vnptit.tms.service.DangKyService;

import javax.validation.Valid;

/** Controller Đăng ký học (Đối tượng 6) — enroll (transaction), huỷ, tìm kiếm. */
@RestController
@RequestMapping("/dang-ky")
public class DangKyController {

    private final DangKyService service;

    public DangKyController(DangKyService service) {
        this.service = service;
    }

    @Operation(summary = "Đăng ký học (SP transaction: ghi đăng ký + sinh học phí + tăng sĩ số)")
    @PostMapping("/enroll")
    public ResponseEntity<ApiResult> enroll(@Valid @RequestBody DangKyDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.enroll(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Huỷ đăng ký")
    @PostMapping("/huy/{id}")
    public ResponseEntity<ApiResult> huy(@PathVariable Integer id) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.huy(id));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Tìm kiếm đăng ký (phân trang)")
    @PostMapping("/search")
    public ResponseEntity<ApiResult> search(@RequestBody DangKySearchDto dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.search(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }
}
