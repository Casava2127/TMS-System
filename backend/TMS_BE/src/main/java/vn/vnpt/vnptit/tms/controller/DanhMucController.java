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

    @Operation(summary = "Lấy danh mục theo loại (dropdown dùng chung)")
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

    @Operation(summary = "Lấy chi tiết danh mục theo id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResult> get(@PathVariable Integer id) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.get(id));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Tạo danh mục (SP SIGNAL chống trùng mã)")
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

    @Operation(summary = "Cập nhật danh mục")
    @PostMapping("/update/{id}")
    public ResponseEntity<ApiResult> update(@PathVariable Integer id, @Valid @RequestBody DanhMucDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.update(id, dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Xoá danh mục (SP chặn xoá khi đang được tham chiếu)")
    @PostMapping("/delete/{id}")
    public ResponseEntity<ApiResult> delete(@PathVariable Integer id) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.delete(id));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }
}
