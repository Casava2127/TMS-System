package vn.vnpt.message;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Chuẩn hoá kết quả phân trang trả về cho FE:
 * {@code { items, totalElement, pageNumber, pageSize }}.
 */
public class PageResult {

    private PageResult() {
    }

    public static Map<String, Object> of(List<?> items, Object total, Integer pageNumber, Integer pageSize) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("items", items);
        m.put("totalElement", total == null ? 0 : total);
        m.put("pageNumber", pageNumber == null ? 1 : pageNumber);
        m.put("pageSize", pageSize == null ? 20 : pageSize);
        return m;
    }
}
