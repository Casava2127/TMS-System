package vn.vnpt.message;

/**
 * Lớp cơ sở cho các Search DTO: hỗ trợ phân trang & sắp xếp.
 * Các *SearchDto kế thừa lớp này (theo A.3).
 */
public class PaginationInput {
    private Integer pageNumber = 1;
    private Integer pageSize = 20;
    private String sortBy;
    private String sortDir = "ASC";

    public Integer getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(Integer pageNumber) {
        this.pageNumber = pageNumber;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortDir() {
        return sortDir;
    }

    public void setSortDir(String sortDir) {
        this.sortDir = sortDir;
    }
}
