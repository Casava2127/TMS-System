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
import vn.vnpt.vnptit.tms.dto.DanhMucDtoIn;
import vn.vnpt.vnptit.tms.service.DanhMucService;

import javax.validation.Valid;

/**
 * Controller Danh mục (Đối tượng 1) — khuôn mẫu chuẩn:
 * try/catch AppSqlException → ApiResult → getResponseEntity().
 * Dùng để VERIFY luồng Controller → Service → DbContext → MySQL → ApiResult.
 */
@RestController
@RequestMapping("/danh-muc")
public class DanhMucController {

    private final DanhMucService service;

    public DanhMucController(DanhMucService service) {
        this.service = service;
    }

    @Operation(summary = "Lấy danh mục theo loại (test luồng hạ tầng)")
    @GetMapping("/loai/{loaiDm}")
    public ResponseEntity<ApiResult> listByLoai(@PathVariable String loaiDm) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.listByLoai(loaiDm));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Tạo danh mục (test SP SIGNAL chống trùng)")
    @PostMapping("/create")
    public ResponseEntity<ApiResult> create(@Valid @RequestBody DanhMucDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.create(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }
}
