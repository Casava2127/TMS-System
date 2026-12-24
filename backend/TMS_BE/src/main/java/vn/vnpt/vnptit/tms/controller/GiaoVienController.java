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
import vn.vnpt.vnptit.tms.dto.GiaoVienDoiTrangThaiDtoIn;
import vn.vnpt.vnptit.tms.dto.GiaoVienDtoIn;
import vn.vnpt.vnptit.tms.service.GiaoVienService;

import javax.validation.Valid;

/** Controller Giáo viên (Đối tượng 3) — CRUD + đổi trạng thái công tác. */
@RestController
@RequestMapping("/giao-vien")
public class GiaoVienController {

    private final GiaoVienService service;

    public GiaoVienController(GiaoVienService service) {
        this.service = service;
    }

    @Operation(summary = "Danh sách giáo viên (lọc tên/trạng thái)")
    @GetMapping
    public ResponseEntity<ApiResult> list(@RequestParam(required = false) String hoTen,
                                          @RequestParam(required = false) Integer trangThai) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.list(hoTen, trangThai));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Chi tiết giáo viên")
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

    @Operation(summary = "Tạo giáo viên")
    @PostMapping("/create")
    public ResponseEntity<ApiResult> create(@Valid @RequestBody GiaoVienDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.create(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Cập nhật giáo viên")
    @PostMapping("/update/{id}")
    public ResponseEntity<ApiResult> update(@PathVariable Integer id, @Valid @RequestBody GiaoVienDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.update(id, dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Đổi trạng thái công tác (SP chặn Nghỉ khi còn lớp)")
    @PostMapping("/doi-trang-thai")
    public ResponseEntity<ApiResult> doiTrangThai(@Valid @RequestBody GiaoVienDoiTrangThaiDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.doiTrangThai(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }
}
