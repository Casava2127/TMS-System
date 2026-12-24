package vn.vnpt.vnptit.tms.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.message.ApiResult;
import vn.vnpt.vnptit.tms.dto.HocVienDtoIn;
import vn.vnpt.vnptit.tms.dto.HocVienSearchDto;
import vn.vnpt.vnptit.tms.service.HocVienService;

import javax.validation.Valid;
import java.nio.charset.StandardCharsets;

/**
 * Controller Học viên (Đối tượng 2) — search/phân trang, CRUD, import/export Excel,
 * upload ảnh (MinIO), dropdown địa giới 3 cấp.
 */
@RestController
@RequestMapping("/hoc-vien")
public class HocVienController {

    private final HocVienService service;

    public HocVienController(HocVienService service) {
        this.service = service;
    }

    @Operation(summary = "Tìm kiếm học viên (nhiều tiêu chí + phân trang)")
    @PostMapping("/search")
    public ResponseEntity<ApiResult> search(@RequestBody HocVienSearchDto dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.search(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Chi tiết học viên")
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

    @Operation(summary = "Tạo học viên")
    @PostMapping("/create")
    public ResponseEntity<ApiResult> create(@Valid @RequestBody HocVienDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.create(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Cập nhật học viên")
    @PostMapping("/update/{id}")
    public ResponseEntity<ApiResult> update(@PathVariable Integer id, @Valid @RequestBody HocVienDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.update(id, dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Xoá học viên")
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

    @Operation(summary = "Import học viên từ Excel (.xlsx) — POI đọc, Tika kiểm MIME")
    @PostMapping("/import")
    public ResponseEntity<ApiResult> importExcel(@RequestParam("file") MultipartFile file) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.importExcel(file.getBytes()));
        } catch (AppSqlException e) {
            rs.setException(e);
        } catch (Exception e) {
            rs.setException(new AppSqlException("TMS_LOI_UPLOAD: Lỗi đọc file tải lên: " + e.getMessage()));
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Export danh sách học viên ra Excel")
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportExcel(HocVienSearchDto dto) {
        try {
            byte[] data = service.exportExcel(dto);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "hoc-vien.xlsx");
            return new ResponseEntity<>(data, headers, org.springframework.http.HttpStatus.OK);
        } catch (AppSqlException e) {
            return ResponseEntity.badRequest()
                    .body(e.getMessageDetail() != null
                            ? e.getMessageDetail().getBytes(StandardCharsets.UTF_8)
                            : new byte[0]);
        }
    }

    @Operation(summary = "Upload ảnh đại diện học viên (MinIO, Tika kiểm MIME)")
    @PostMapping("/{id}/avatar")
    public ResponseEntity<ApiResult> avatar(@PathVariable Integer id, @RequestParam("file") MultipartFile file) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.setAvatar(id, file.getBytes(), file.getOriginalFilename()));
        } catch (AppSqlException e) {
            rs.setException(e);
        } catch (Exception e) {
            rs.setException(new AppSqlException("TMS_LOI_UPLOAD: Lỗi đọc ảnh tải lên: " + e.getMessage()));
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Danh mục Tỉnh/Thành")
    @GetMapping("/province")
    public ResponseEntity<ApiResult> province() {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.tinh());
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Danh mục Quận/Huyện theo Tỉnh")
    @PostMapping("/district/{tinhId}")
    public ResponseEntity<ApiResult> district(@PathVariable Integer tinhId) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.quanHuyen(tinhId));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Danh mục Xã/Phường theo Quận/Huyện")
    @PostMapping("/ward/{huyenId}")
    public ResponseEntity<ApiResult> ward(@PathVariable Integer huyenId) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.xaPhuong(huyenId));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }
}
