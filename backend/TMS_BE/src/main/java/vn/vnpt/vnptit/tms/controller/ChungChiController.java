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
import vn.vnpt.vnptit.tms.dto.CapChungChiDtoIn;
import vn.vnpt.vnptit.tms.dto.ChungChiSearchDto;
import vn.vnpt.vnptit.tms.service.ChungChiService;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Controller Chứng chỉ (Đối tượng 10) — kiểm tra điều kiện, cấp (lưu PDF), tải file, tìm kiếm. */
@RestController
@RequestMapping("/chung-chi")
public class ChungChiController {

    private final ChungChiService service;

    public ChungChiController(ChungChiService service) {
        this.service = service;
    }

    @Operation(summary = "Kiểm tra điều kiện cấp chứng chỉ (điểm + chuyên cần)")
    @PostMapping("/kiem-tra/{dangKyId}")
    public ResponseEntity<ApiResult> kiemTra(@PathVariable Integer dangKyId) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.kiemTra(dangKyId));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Cấp chứng chỉ (kèm file PDF tuỳ chọn → LONGBLOB)")
    @PostMapping("/cap")
    public ResponseEntity<ApiResult> cap(@RequestParam Integer dangKyId,
                                         @RequestParam(required = false) String nguoiKy,
                                         @RequestParam(required = false) MultipartFile file) {
        ApiResult rs = new ApiResult();
        try {
            CapChungChiDtoIn dto = new CapChungChiDtoIn();
            dto.setDangKyId(dangKyId);
            dto.setNguoiKy(nguoiKy);
            String base64 = null;
            if (file != null && !file.isEmpty()) {
                base64 = Base64.getEncoder().encodeToString(file.getBytes());
            }
            rs.setData(service.cap(dto, base64));
        } catch (AppSqlException e) {
            rs.setException(e);
        } catch (Exception e) {
            rs.setException(new AppSqlException("TMS_LOI_UPLOAD: Lỗi đọc file tải lên: " + e.getMessage()));
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Tải file PDF chứng chỉ")
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Integer id) {
        try {
            byte[] data = service.download(id);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "chung-chi-" + id + ".pdf");
            return new ResponseEntity<>(data, headers, org.springframework.http.HttpStatus.OK);
        } catch (AppSqlException e) {
            return ResponseEntity.badRequest()
                    .body(e.getMessageDetail() != null
                            ? e.getMessageDetail().getBytes(StandardCharsets.UTF_8)
                            : new byte[0]);
        }
    }

    @Operation(summary = "Tìm kiếm chứng chỉ (phân trang)")
    @PostMapping("/search")
    public ResponseEntity<ApiResult> search(@RequestBody ChungChiSearchDto dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.search(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }
}
