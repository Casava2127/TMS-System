package vn.vnpt.vnptit.tms.dto;

import vn.vnpt.message.ModelValidation;

import javax.validation.constraints.NotNull;

/**
 * Request đổi trạng thái công tác Giáo viên (Đối tượng 3).
 */
public class GiaoVienDoiTrangThaiDtoIn {

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer id;

    @NotNull(message = ModelValidation.NOT_NULL)
    private Integer trangThai;

    private String lyDo;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(Integer trangThai) {
        this.trangThai = trangThai;
    }

    public String getLyDo() {
        return lyDo;
    }

    public void setLyDo(String lyDo) {
        this.lyDo = lyDo;
    }
}
