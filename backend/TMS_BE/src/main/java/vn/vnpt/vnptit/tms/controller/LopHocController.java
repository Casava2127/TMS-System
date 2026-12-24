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
import vn.vnpt.vnptit.tms.dto.LopHocDtoIn;
import vn.vnpt.vnptit.tms.dto.LopHocSearchDto;
import vn.vnpt.vnptit.tms.service.LopHocService;

import javax.validation.Valid;

/** Controller Lớp học (Đối tượng 5) — tìm kiếm, chi tiết master-detail, tạo/sửa kèm lịch học. */
@RestController
@RequestMapping("/lop-hoc")
public class LopHocController {

    private final LopHocService service;

    public LopHocController(LopHocService service) {
        this.service = service;
    }

    @Operation(summary = "Tìm kiếm lớp học (phân trang)")
    @PostMapping("/search")
    public ResponseEntity<ApiResult> search(@RequestBody LopHocSearchDto dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.search(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Chi tiết lớp + lịch học (SP trả nhiều result set)")
    @GetMapping("/{id}/detail")
    public ResponseEntity<ApiResult> detail(@PathVariable Integer id) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.getDetail(id));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Tạo lớp kèm lịch học (SP parse JSON_TABLE trong transaction)")
    @PostMapping("/create")
    public ResponseEntity<ApiResult> create(@Valid @RequestBody LopHocDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.create(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Cập nhật lớp + lịch học")
    @PostMapping("/update/{id}")
    public ResponseEntity<ApiResult> update(@PathVariable Integer id, @Valid @RequestBody LopHocDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.update(id, dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }
}
