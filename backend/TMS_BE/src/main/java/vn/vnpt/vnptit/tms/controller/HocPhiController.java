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
import vn.vnpt.vnptit.tms.dto.DoanhThuSearchDto;
import vn.vnpt.vnptit.tms.dto.ThanhToanDtoIn;
import vn.vnpt.vnptit.tms.service.HocPhiService;

import javax.validation.Valid;

/** Controller Học phí (Đối tượng 7) — thanh toán, công nợ, báo cáo doanh thu (multi-datasource). */
@RestController
@RequestMapping("/hoc-phi")
public class HocPhiController {

    private final HocPhiService service;

    public HocPhiController(HocPhiService service) {
        this.service = service;
    }

    @Operation(summary = "Thanh toán học phí (SP cộng dồn, chặn thu vượt công nợ)")
    @PostMapping("/thanh-toan")
    public ResponseEntity<ApiResult> thanhToan(@Valid @RequestBody ThanhToanDtoIn dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.thanhToan(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Công nợ học phí của học viên")
    @GetMapping("/cong-no/{hocVienId}")
    public ResponseEntity<ApiResult> congNo(@PathVariable Integer hocVienId) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.congNo(hocVienId));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }

    @Operation(summary = "Báo cáo doanh thu theo tháng (SUM/GROUP BY, nguồn FINANCE)")
    @PostMapping("/doanh-thu")
    public ResponseEntity<ApiResult> doanhThu(@RequestBody DoanhThuSearchDto dto) {
        ApiResult rs = new ApiResult();
        try {
            rs.setData(service.doanhThu(dto));
        } catch (AppSqlException e) {
            rs.setException(e);
        }
        return rs.getResponseEntity();
    }
}
