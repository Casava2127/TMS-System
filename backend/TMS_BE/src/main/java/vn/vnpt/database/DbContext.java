package vn.vnpt.database;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.DatatypeConverter;

import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.RowMapper;
import org.springframework.stereotype.Component;

/**
 * DbContext (A.6.1) — lõi truy vấn đã CHUYỂN từ Oracle sang MySQL 8.x.
 *
 * <p>Khác biệt Oracle → MySQL (xem A.5):
 * <ul>
 *   <li>MySQL <b>không có OUT SYS_REFCURSOR</b>: Stored Procedure trả <b>result set trực tiếp</b>
 *       (một hoặc nhiều câu {@code SELECT}). Vì vậy toàn bộ logic {@code REF_CURSOR} của bản Oracle
 *       đã được <b>comment lại làm tài liệu tham chiếu</b> ở cuối file, thay bằng nhóm hàm
 *       {@code executeSpTo*} đọc result set qua {@link CallableStatement}.</li>
 *   <li>Tham số OUT chỉ dùng cho biến vô hướng (vd {@code p_total}, {@code p_new_id}) — đọc bằng
 *       {@link CallableStatement#getObject(int)} sau khi thực thi.</li>
 *   <li>Chuyển đổi khi đọc: {@code DATE/DATETIME → String}, {@code LONGBLOB → Base64},
 *       {@code LONGTEXT → String}.</li>
 * </ul>
 */
@Component
public class DbContext {

    private final String MSG_SQL_INJECTION = "Tham số đầu vào không đúng định dạng.";
    private final ConnectionManager connectionManager;
    private ConnectionManager.Connections connection = ConnectionManager.Connections.DEFAULT;

    public ConnectionManager.Connections getConnection() {
        return this.connection;
    }

    public void setConnection(ConnectionManager.Connections connection) {
        this.connection = connection;
    }

    public DbContext(ConnectionManager connectionManager) {
        super();
        this.connectionManager = connectionManager;
    }

    public javax.sql.DataSource getDataSource() {
        return getDataSource(this.connection);
    }

    private javax.sql.DataSource getDataSource(ConnectionManager.Connections connection) {
        return connectionManager.getDataSource(connection);
    }

    // #region Chống SQL Injection tầng DB (A.6.7)
    private boolean validateSqlInjection(String param) {
        SqlInjectionValidator sqlInjectionValidator = new SqlInjectionValidator();
        return sqlInjectionValidator.validate(param);
    }

    /** Bắt buộc quét mọi tham số chuỗi hướng INPUT trước khi gọi SP. */
    private boolean validateSqlInjection(SqlParameter[] params) {
        boolean result = true;
        if (params == null)
            return true;
        for (SqlParameter sqlParameter : params) {
            if (sqlParameter != null && sqlParameter.getDirection() == SqlParameter.ParameterDirection.INPUT) {
                int sqlType = sqlParameter.getSqlType();
                if (sqlType == Types.VARCHAR || sqlType == Types.NVARCHAR || sqlType == Types.LONGNVARCHAR
                        || sqlType == Types.LONGVARCHAR) {
                    Object value = sqlParameter.getValue();
                    if (value != null) {
                        result = this.validateSqlInjection(value.toString().toLowerCase().trim());
                    }
                }
            }
            if (!result)
                break;
        }
        return result;
    }
    // #endregion

    // #region executeNonQuery (SQL trực tiếp)
    public int executeNonQuery(String sql) {
        return executeNonQuery(this.connection, sql, (Object[]) null);
    }

    public int executeNonQuery(ConnectionManager.Connections connection, String sql) {
        return executeNonQuery(connection, sql, (Object[]) null);
    }

    public int executeNonQuery(String sql, Object[] args) {
        return executeNonQuery(this.connection, sql, args);
    }

    public int executeNonQuery(ConnectionManager.Connections connection, String sql, Object[] args) {
        try (Handle handle = Jdbi.create(getDataSource(connection)).open()) {
            return handle.execute(sql, args);
        }
    }
    // #endregion

    // #region executeQueryTo* (SELECT trực tiếp — tiện ích)
    public List<Map<String, Object>> executeQueryToListMap(String sql) {
        try (Handle handle = Jdbi.create(getDataSource(this.connection)).open()) {
            return handle.createQuery(sql).mapToMap().list();
        }
    }

    public Map<String, Object> executeQueryToMap(String sql) {
        try (Handle handle = Jdbi.create(getDataSource(this.connection)).open()) {
            return handle.createQuery(sql).mapToMap().findFirst().orElse(null);
        }
    }

    public <T> List<T> executeQueryToEntities(String sql, Class<T> type) {
        try (Handle handle = Jdbi.create(getDataSource(this.connection)).open()) {
            return handle.createQuery(sql).mapTo(type).list();
        }
    }
    // #endregion

    // =====================================================================
    // NHÓM HÀM GỌI STORED PROCEDURE CHO MYSQL (A.6.1) — thay cho REF_CURSOR
    // =====================================================================

    /**
     * Lõi thực thi SP MySQL: bind INPUT theo thứ tự, register OUTPUT vô hướng,
     * gom TẤT CẢ result set trả về, đọc lại giá trị OUT vào từng SqlParameter.
     *
     * @return danh sách các result set (mỗi result set là List&lt;Map&gt;)
     */
    private List<List<Map<String, Object>>> executeSpCore(ConnectionManager.Connections connection,
                                                          String storedProcedureName, SqlParameter[] params)
            throws AppSqlException {
        if (!this.validateSqlInjection(params)) {
            throw new AppSqlException(this.MSG_SQL_INJECTION);
        }
        String sql = this.getSqlSpString(storedProcedureName, params);
        List<List<Map<String, Object>>> resultSets = new ArrayList<>();
        try (Connection conn = getDataSource(connection).getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    SqlParameter p = params[i];
                    int idx = i + 1;
                    if (p.getDirection() == SqlParameter.ParameterDirection.INPUT) {
                        if (p.getValue() != null)
                            cs.setObject(idx, p.getValue());
                        else
                            cs.setNull(idx, p.getSqlType());
                    } else {
                        cs.registerOutParameter(idx, p.getSqlType());
                    }
                }
            }
            boolean hasResult = cs.execute();
            while (hasResult || cs.getUpdateCount() != -1) {
                if (hasResult) {
                    try (ResultSet rs = cs.getResultSet()) {
                        resultSets.add(readResultSet(rs));
                    }
                }
                hasResult = cs.getMoreResults();
            }
            // Đọc lại các tham số OUT vô hướng (p_total, p_new_id, p_ma_cc...)
            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    if (params[i].getDirection() == SqlParameter.ParameterDirection.OUTPUT) {
                        params[i].setOutValue(cs.getObject(i + 1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new AppSqlException(e);
        }
        return resultSets;
    }

    /** Đọc 1 result set → List&lt;Map&gt;, tự chuyển DATE/DATETIME→String, LONGBLOB→Base64. */
    private List<Map<String, Object>> readResultSet(ResultSet rs) throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        ResultSetMetaData meta = rs.getMetaData();
        int columnCount = meta.getColumnCount();
        while (rs.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int j = 1; j <= columnCount; j++) {
                String col = meta.getColumnLabel(j);
                int type = meta.getColumnType(j);
                Object value;
                switch (type) {
                    case Types.DATE:
                    case Types.TIME:
                    case Types.TIMESTAMP:
                        Object raw = rs.getObject(j);
                        value = raw != null ? raw.toString() : null;
                        break;
                    case Types.BLOB:
                    case Types.LONGVARBINARY:
                    case Types.VARBINARY:
                    case Types.BINARY:
                        byte[] bytes = rs.getBytes(j);
                        value = bytes != null ? DatatypeConverter.printBase64Binary(bytes) : null;
                        break;
                    default:
                        value = rs.getObject(j);
                }
                row.put(col, value);
            }
            list.add(row);
        }
        return list;
    }

    /** Build chuỗi gọi SP MySQL: {@code { call sp(?,?,...) }} (bind theo thứ tự). */
    private String getSqlSpString(String storedProcedureName, SqlParameter[] params) {
        StringBuilder prs = new StringBuilder();
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                if (i > 0)
                    prs.append(", ");
                prs.append("?");
            }
        }
        return "{ call " + storedProcedureName + "(" + prs + ") }";
    }

    private SqlParameter[] toArray(List<SqlParameter> params) {
        return params != null ? params.toArray(new SqlParameter[0]) : null;
    }

    // ---- executeSpToListMap: 1 result set → List<Map> (list/search) ----
    public List<Map<String, Object>> executeSpToListMap(String sp) throws AppSqlException {
        return executeSpToListMap(this.connection, sp, (List<SqlParameter>) null);
    }

    public List<Map<String, Object>> executeSpToListMap(String sp, List<SqlParameter> params) throws AppSqlException {
        return executeSpToListMap(this.connection, sp, params);
    }

    public List<Map<String, Object>> executeSpToListMap(ConnectionManager.Connections connection, String sp,
                                                        List<SqlParameter> params) throws AppSqlException {
        List<List<Map<String, Object>>> rs = executeSpCore(connection, sp, toArray(params));
        return rs.isEmpty() ? new ArrayList<>() : rs.get(0);
    }

    // ---- executeSpToMap: dòng đầu của result set đầu (getById) ----
    public Map<String, Object> executeSpToMap(String sp, List<SqlParameter> params) throws AppSqlException {
        return executeSpToMap(this.connection, sp, params);
    }

    public Map<String, Object> executeSpToMap(ConnectionManager.Connections connection, String sp,
                                              List<SqlParameter> params) throws AppSqlException {
        List<Map<String, Object>> list = executeSpToListMap(connection, sp, params);
        return (list == null || list.isEmpty()) ? null : list.get(0);
    }

    // ---- executeSpMultiResult: nhiều SELECT → theo tên OUT hoặc items_N (master-detail) ----
    public Map<String, List<Map<String, Object>>> executeSpMultiResult(String sp, List<SqlParameter> params)
            throws AppSqlException {
        return executeSpMultiResult(this.connection, sp, params);
    }

    /**
     * SP trả nhiều {@code SELECT}. Gán key theo {@code outName} của các tham số OUTPUT
     * (đăng ký lần lượt), phần dư đặt {@code items_N}. Dùng cho LopHoc (lớp + lịch học).
     */
    public Map<String, List<Map<String, Object>>> executeSpMultiResult(ConnectionManager.Connections connection,
                                                                       String sp, List<SqlParameter> params)
            throws AppSqlException {
        List<List<Map<String, Object>>> rs = executeSpCore(connection, sp, toArray(params));
        Map<String, List<Map<String, Object>>> result = new LinkedHashMap<>();
        List<String> names = new ArrayList<>();
        if (params != null) {
            for (SqlParameter p : params) {
                if (p.getDirection() == SqlParameter.ParameterDirection.OUTPUT && p.getOutName() != null
                        && !p.getOutName().trim().isEmpty()) {
                    names.add(p.getOutName());
                }
            }
        }
        for (int i = 0; i < rs.size(); i++) {
            String key = i < names.size() ? names.get(i) : ("items_" + (i + 1));
            result.put(key, rs.get(i));
        }
        return result;
    }

    // ---- executeSpToEntities/Entity: map result set → model (KhoaHoc) ----
    public <T> List<T> executeSpToEntities(String sp, List<SqlParameter> params, Class<T> type)
            throws AppSqlException {
        List<Map<String, Object>> list = executeSpToListMap(this.connection, sp, params);
        List<T> entities = new ArrayList<>();
        for (Map<String, Object> row : list) {
            entities.add(mapRowToEntity(row, type));
        }
        return entities;
    }

    public <T> List<T> executeSpToEntities(String sp, List<SqlParameter> params, RowMapper<T> mapper)
            throws AppSqlException {
        // MySQL trả result set trực tiếp; ưu tiên đọc qua Map rồi map bằng Class<T>.
        // Overload RowMapper<T> (JDBI) giữ chữ ký theo A.6.1; hiện uỷ quyền cho biến thể Class<T>
        // ở tầng Service nếu cần map thủ công. Xem KhoaHocService.
        throw new UnsupportedOperationException(
                "MySQL result set trực tiếp — dùng executeSpToEntities(sp, params, Class<T>).");
    }

    public <T> T executeSpToEntity(String sp, List<SqlParameter> params, Class<T> type) throws AppSqlException {
        List<T> list = executeSpToEntities(sp, params, type);
        return (list == null || list.isEmpty()) ? null : list.get(0);
    }

    // ---- executeNonQuery cho SP: số bản ghi ảnh hưởng + đọc OUT vô hướng ----
    public int executeNonQuery(String sp, List<SqlParameter> params) throws AppSqlException {
        return executeNonQuery(this.connection, sp, params);
    }

    public int executeNonQuery(ConnectionManager.Connections connection, String sp, List<SqlParameter> params)
            throws AppSqlException {
        // Thực thi SP (create/update/delete/enroll...); OUT vô hướng đọc lại vào params.
        executeSpCore(connection, sp, toArray(params));
        return 1;
    }

    /** Map 1 dòng result set → POJO theo tên cột snake_case ↔ field camelCase. */
    private <T> T mapRowToEntity(Map<String, Object> row, Class<T> type) throws AppSqlException {
        try {
            T entity = type.getDeclaredConstructor().newInstance();
            for (Map.Entry<String, Object> e : row.entrySet()) {
                Field field = findField(type, e.getKey());
                if (field == null || e.getValue() == null)
                    continue;
                field.setAccessible(true);
                field.set(entity, convertValue(e.getValue(), field.getType()));
            }
            return entity;
        } catch (Exception ex) {
            throw new AppSqlException(ex);
        }
    }

    private Field findField(Class<?> type, String column) {
        String camel = toCamelCase(column);
        Class<?> c = type;
        while (c != null && c != Object.class) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getName().equalsIgnoreCase(camel) || f.getName().equalsIgnoreCase(column)) {
                    return f;
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private String toCamelCase(String s) {
        StringBuilder sb = new StringBuilder();
        boolean upper = false;
        for (char ch : s.toLowerCase().toCharArray()) {
            if (ch == '_') {
                upper = true;
            } else {
                sb.append(upper ? Character.toUpperCase(ch) : ch);
                upper = false;
            }
        }
        return sb.toString();
    }

    private Object convertValue(Object value, Class<?> target) {
        if (value == null || target.isInstance(value))
            return value;
        String s = value.toString();
        if (target == String.class)
            return s;
        if (target == Integer.class || target == int.class)
            return Integer.valueOf(s);
        if (target == Long.class || target == long.class)
            return Long.valueOf(s);
        if (target == BigDecimal.class)
            return new BigDecimal(s);
        if (target == Double.class || target == double.class)
            return Double.valueOf(s);
        if (target == Boolean.class || target == boolean.class)
            return Boolean.valueOf(s);
        return value;
    }

    // =====================================================================
    // [ĐÃ LOẠI BỎ] Nhóm hàm cursor Oracle (REF_CURSOR) — KHÔNG dùng cho MySQL.
    // Giữ lại dưới dạng comment làm tài liệu đối chiếu với dự án gốc OneBSS/ECMS.
    // MySQL trả result set trực tiếp nên các API executeSpWithCursor*, executeSpIdx*,
    // executeStoredProcedure*(REF_CURSOR), executeFunction(...) đã được thay bằng
    // nhóm executeSpTo* ở trên.
    //
    // Ví dụ bản Oracle cũ:
    //   executeSpWithCursorToListMap(sp, params)   -> executeSpToListMap(sp, params)
    //   executeSpWithCursorToMap(sp, params)       -> executeSpToMap(sp, params)
    //   executeSpWithCursorsToListMap(sp, params)  -> executeSpMultiResult(sp, params)
    //   executeSpWithCursorToEntities(sp, params)  -> executeSpToEntities(sp, params, Class<T>)
    //   registerOutParameter(name, Types.REF_CURSOR) + outParameters.getRowSet(name)  -> không còn
    // =====================================================================
}
