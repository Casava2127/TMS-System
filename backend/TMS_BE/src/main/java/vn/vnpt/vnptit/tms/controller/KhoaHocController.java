package vn.vnpt.vnptit.tms.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.message.ApiResult;
import vn.vnpt.vnptit.tms.dto.KhoaHocDtoIn;
import vn.vnpt.vnptit.tms.service.KhoaHocService;

import javax.validation.Valid;

/** Controller Khóa học (Đối tượng 4) — CRUD; list map sang KhoaHocModel; mô tả jsoup sanitize. */
@RestController
@RequestMapping("/khoa-hoc")
public class KhoaHocController {

    private final KhoaHocService service;

    public KhoaHocController(KhoaHocService service) {
        this.service = service;
    }

    @Operation(summary = "Danh sách khóa học (→ List<KhoaHocModel>)")
    @GetMapping
    public ResponseEntity<ApiResult> list(@RequestParam(required = false) String tenKh,
                                          @RequestParam(required = false) Integer trinhDoId,
                                          @RequestParam(required = false) Integer trangThai) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.list(tenKh, trinhDoId, trangThai));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Chi tiết khóa học (map qua KhoaHocMapper)")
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

    @Operation(summary = "Tạo khóa học (mô tả được jsoup sanitize)")
    @PostMapping("/create")
    public ResponseEntity<ApiResult> create(@Valid @RequestBody KhoaHocDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.create(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Cập nhật khóa học")
    @PostMapping("/update/{id}")
    public ResponseEntity<ApiResult> update(@PathVariable Integer id, @Valid @RequestBody KhoaHocDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.update(id, dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Xoá khóa học (SP chặn khi đã có lớp)")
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
