package vn.vnpt.database;

import java.io.Reader;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.DatatypeConverter;

import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.Call;
import org.springframework.stereotype.Component;

import vn.vnpt.common.NameValue;

/**
 * Lớp Database Context chịu trách nhiệm giao tiếp với Oracle thông qua JDBI.
 * <p>
 * 🔥 QUY TRÌNH FLOW (Luồng xử lý chung):
 * 1. Client (Service) gọi hàm Wrapper (public) với các tham số linh hoạt (Varargs).
 * 2. Hàm Wrapper chuyển đổi tham số thành mảng SqlParameter[] và gọi Hàm Lõi (Core Logic).
 * 3. Hàm lõi kiểm tra tính an toàn (chống SQL Injection) qua validateSqlInjection.
 * 4. Build chuỗi SQL gọi Stored Procedure/Function bằng getSqlSpString / getSqlFnString.
 * 5. Sử dụng JDBI Handle để tạo Call statement và Bind tham số IN / registerOutParameter.
 * 6. Thực thi Call.invoke. Nếu có REF_CURSOR, gọi hàm parseResultSet thủ công để chuyển sang List<Map>.
 * 7. Gán giá trị OUTPUT ngược trở lại đối tượng SqlParameter để người dùng lấy kết quả.
 */
@Component
public class DbContextNote {

    private final String MSG_SQL_INJECTION = "Tham số đầu vào không đúng định dạng.";
    private final String ITEM_PREFIX_VALUE = "items_";
    private final ConnectionManager connectionManager;
    private ConnectionManager.Connections connection = ConnectionManager.Connections.DEFAULT;


    public DbContextNote(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public ConnectionManager.Connections getConnection() {
        return this.connection;
    }

    public void setConnection(ConnectionManager.Connections connection) {
        this.connection = connection;
    }

    public javax.sql.DataSource getDataSource() {
        return getDataSource(this.connection);
    }

    private javax.sql.DataSource getDataSource(ConnectionManager.Connections connection) {
        return connectionManager.getDataSource(connection);
    }

    // =========================================================================
    // #region 1. BẢO VỆ CHỐNG SQL INJECTION
    // =========================================================================

    private boolean validateSqlInjection(String param) {
        SqlInjectionValidator sqlInjectionValidator = new SqlInjectionValidator();
        return sqlInjectionValidator.validate(param);
    }

    private boolean validateSqlInjection(SqlParameter[] params) {
        boolean result = true;
        for (SqlParameter sqlParameter : params) {
            if (sqlParameter != null) {
                if (sqlParameter.getDirection() == SqlParameter.ParameterDirection.INPUT) {
                    int sqlType = sqlParameter.getSqlType();
                    if (sqlType == Types.VARCHAR || sqlType == Types.NVARCHAR || sqlType == Types.LONGNVARCHAR) {
                        Object value = sqlParameter.getValue();
                        if (value != null) {
                            result = this.validateSqlInjection(value.toString().toLowerCase().trim());
                        }
                    }
                }
                if (!result) break;
            }
        }
        return result;
    }

    // =========================================================================
    // #region 2. THỰC THI CÂU LỆNH SQL (INSERT, UPDATE, DELETE) - NonQuery
    // =========================================================================

    // [GỘP HÀM]: Các hàm overload cũ nhận List, ArrayList, Object[] đã được gộp về 1 hàm lõi nhận Object[].
    public int executeNonQuery(String sql, Object... args) {
        return executeNonQuery(this.connection, sql, args);
    }

    // Hàm lõi
    public int executeNonQuery(ConnectionManager.Connections connection, String sql, Object[] args) {
        try (Handle handle = Jdbi.create(getDataSource(connection)).open()) {
            return handle.execute(sql, args);
        }
    }

    // =========================================================================
    // #region 3. THỰC THI CÂU LỆNH SQL (SELECT) - Query
    // =========================================================================

    public List<Map<String, Object>> executeQueryToListMap(String sql) {
        return executeQueryToListMap(this.connection, sql);
    }

    public List<Map<String, Object>> executeQueryToListMap(ConnectionManager.Connections connection, String sql) {
        try (Handle handle = Jdbi.create(getDataSource(connection)).open()) {
            return handle.createQuery(sql).mapToMap().list();
        }
    }

    public Map<String, Object> executeQueryToMap(String sql) {
        return executeQueryToMap(this.connection, sql);
    }

    public Map<String, Object> executeQueryToMap(ConnectionManager.Connections connection, String sql) {
        try (Handle handle = Jdbi.create(getDataSource(connection)).open()) {
            return handle.createQuery(sql).mapToMap().first();
        }
    }

    public <T> List<T> executeQueryToEntities(String sql, Class<T> type) {
        return executeQueryToEntities(this.connection, sql, type);
    }

    public <T> List<T> executeQueryToEntities(ConnectionManager.Connections connection, String sql, Class<T> type) {
        try (Handle handle = Jdbi.create(getDataSource(connection)).open()) {
            return handle.createQuery(sql).mapTo(type).list();
        }
    }

    public <T> List<T> executeQueryToEntities(String sql, RowMapper<T> mapper) {
        return executeQueryToEntities(this.connection, sql, mapper);
    }

    public <T> List<T> executeQueryToEntities(ConnectionManager.Connections connection, String sql, RowMapper<T> mapper) {
        try (Handle handle = Jdbi.create(getDataSource(connection)).open()) {
            return handle.createQuery(sql).map(mapper).list();
        }
    }

    public <T> T executeQueryToEntity(String sql, Class<T> type) {
        return executeQueryToEntity(this.connection, sql, type);
    }

    public <T> T executeQueryToEntity(ConnectionManager.Connections connection, String sql, Class<T> type) {
        try (Handle handle = Jdbi.create(getDataSource(connection)).open()) {
            return handle.createQuery(sql).mapTo(type).first();
        }
    }

    // =========================================================================
    // #region 4. THỰC THI STORED PROCEDURE (THEO TÊN - Named)
    // =========================================================================

    // [GỘP HÀM]: Gộp tất cả các overload của executeStoredProcedure thành 1 Wrapper duy nhất.
    public void executeStoredProcedure(String storedProcedureName, SqlParameter... params) throws AppSqlException {
        this.executeStoredProcedure(this.connection, storedProcedureName, params);
    }

    /**
     * Hàm Lõi (Core Logic): Thực thi Stored Procedure theo TÊN tham số.
     * Chi tiết Flow đã mô tả ở đầu Class.
     */
    public void executeStoredProcedure(ConnectionManager.Connections connection, String storedProcedureName, SqlParameter[] params) throws AppSqlException {
        if (this.validateSqlInjection(params)) {
            String sql = this.getSqlSpString(storedProcedureName, params, false);
            try (Handle handle = Jdbi.create(getDataSource(connection)).open()) {
                Call call = handle.createCall(sql);
                if (params != null && params.length > 0) {
                    for (SqlParameter sqlParameter : params) {
                        if (sqlParameter.getDirection() == SqlParameter.ParameterDirection.INPUT)
                            if (sqlParameter.getValue() != null)
                                call.bind(sqlParameter.getName(), sqlParameter.getValue());
                            else
                                call.bindNull(sqlParameter.getName(), sqlParameter.getSqlType());
                        else
                            call.registerOutParameter(sqlParameter.getName(), sqlParameter.getSqlType());
                    }
                }
                try {
                    call.invoke(outParameters -> {
                        if (params != null) {
                            for (int i = 0; i < params.length; i++) {
                                if (params[i].getDirection() == SqlParameter.ParameterDirection.OUTPUT) {
                                    if (params[i].getSqlType() == java.sql.Types.REF_CURSOR) {
                                        if (params[i].getOutItemType() != null) {
                                            params[i].setOutValue(outParameters.getRowSet(params[i].getName()).mapTo(params[i].getOutItemType()).list());
                                        } else if (params[i].getMapper() != null) {
                                            params[i].setOutValue(outParameters.getRowSet(params[i].getName()).map(params[i].getMapper()).list());
                                        } else {
                                            ResultSet resultSet = (ResultSet) outParameters.getObject(params[i].getName());
                                            try {
                                                params[i].setOutValue(parseResultSet(resultSet));
                                            } catch (Exception e) {
                                                throw new RuntimeException(e);
                                            }
                                        }
                                    } else {
                                        params[i].setOutValue(outParameters.getObject(params[i].getName()));
                                    }
                                }
                            }
                        }
                    });
                } catch (Exception e) {
                    throw new AppSqlException(e);
                }
            }
        } else {
            throw new AppSqlException(this.MSG_SQL_INJECTION);
        }
    }

    // =========================================================================
    // #region 5. THỰC THI STORED PROCEDURE (THEO VỊ TRÍ - Idx)
    // =========================================================================

    // [GỘP HÀM]: Gộp tất cả các overload của executeStoredProcedureIdx thành 1 Wrapper.
    public void executeStoredProcedureIdx(String storedProcedureName, SqlParameter... params) throws AppSqlException {
        this.executeStoredProcedureIdx(this.connection, storedProcedureName, params);
    }

    /**
     * Hàm Lõi: Thực thi Stored Procedure theo VỊ TRÍ (Index) tham số.
     * Luồng xử lý tương tự theo tên, nhưng dùng bind(i, value).
     */
    public void executeStoredProcedureIdx(ConnectionManager.Connections connection, String storedProcedureName, SqlParameter[] params) throws AppSqlException {
        if (this.validateSqlInjection(params)) {
            String sql = this.getSqlSpString(storedProcedureName, params, true);
            try (Handle handle = Jdbi.create(getDataSource(connection)).open()) {
                Call call = handle.createCall(sql);
                if (params != null && params.length > 0) {
                    for (int i = 0; i < params.length; i++) {
                        if (params[i].getDirection() == SqlParameter.ParameterDirection.INPUT)
                            if (params[i].getValue() != null)
                                call.bind(i, params[i].getValue());
                            else
                                call.bindNull(i, params[i].getSqlType());
                        else
                            call.registerOutParameter(i, params[i].getSqlType());
                    }
                }
                try {
                    call.invoke(outParameters -> {
                        if (params != null) {
                            for (int i = 0; i < params.length; i++) {
                                if (params[i].getDirection() == SqlParameter.ParameterDirection.OUTPUT) {
                                    if (params[i].getSqlType() == java.sql.Types.REF_CURSOR) {
                                        if (params[i].getMapper() != null) {
                                            params[i].setOutValue(outParameters.getRowSet(i).map(params[i].getMapper()).list());
                                        } else {
                                            ResultSet resultSet = (ResultSet) outParameters.getObject(i);
                                            try {
                                                params[i].setOutValue(parseResultSet(resultSet));
                                            } catch (Exception e) {
                                                throw new RuntimeException(e);
                                            }
                                        }
                                    } else {
                                        params[i].setOutValue(outParameters.getObject(i));
                                    }
                                }
                            }
                        }
                    });
                } catch (Exception e) {
                    throw new AppSqlException(e);
                }
            }
        } else {
            throw new AppSqlException(this.MSG_SQL_INJECTION);
        }
    }

    // =========================================================================
    // #region 6. HÀM PARSE RESULT SET (Tách riêng để chống lặp code DRY)
    // =========================================================================

    /**
     * [CẢI TIẾN QUAN TRỌNG]: Tách riêng đoạn parse ResultSet.
     * Giúp code không bị lặp lại 3 lần như file gốc. Xử lý tự động chuyển DATE, CLOB, BLOB.
     */
    private ArrayList<Map<String, Object>> parseResultSet(ResultSet resultSet) throws Exception {
        ArrayList<Map<String, Object>> arrayList = new ArrayList<>();
        if (resultSet != null) {
            ResultSetMetaData resultSetMetaData = resultSet.getMetaData();
            final int columnCount = resultSetMetaData.getColumnCount();
            while (resultSet.next()) {
                LinkedHashMap<String, Object> map = new LinkedHashMap<>();
                for (int j = 0; j < columnCount; j++) {
                    String colName = resultSetMetaData.getColumnName(j + 1);
                    String colType = resultSetMetaData.getColumnTypeName(j + 1);

                    if ("DATE".equals(colType)) {
                        map.put(colName, resultSet.getObject(j + 1) != null ? resultSet.getObject(j + 1).toString() : null);
                    } else if ("CLOB".equals(colType)) {
                        Clob clob = resultSet.getClob(j + 1);
                        if (clob != null) {
                            Reader reader = clob.getCharacterStream();
                            StringBuffer buffer = new StringBuffer();
                            int ch;
                            while ((ch = reader.read()) != -1) {
                                buffer.append((char) ch);
                            }
                            map.put(colName, buffer.toString());
                        } else {
                            map.put(colName, null);
                        }
                    } else if ("BLOB".equals(colType)) {
                        Blob blob = resultSet.getBlob(j + 1);
                        if (blob != null) {
                            byte[] imageData = blob.getBytes(1, (int) blob.length());
                            map.put(colName, DatatypeConverter.printBase64Binary(imageData));
                        } else {
                            map.put(colName, null);
                        }
                    } else {
                        map.put(colName, resultSet.getObject(j + 1));
                    }
                }
                arrayList.add(map);
            }
        }
        return arrayList;
    }

    // =========================================================================
    // #region 7. THỰC THI FUNCTION (HÀM ORACLE)
    // =========================================================================

    // [GỘP HÀM]: Gộp các overload executeFunction thành 1 Wrapper.
    public Object executeFunction(String functionName, int sqlTypeReturn, SqlParameter... params) throws AppSqlException {
        return this.executeFunction(this.connection, functionName, sqlTypeReturn, params);
    }

    /**
     * Hàm Lõi: Thực thi Function Oracle. Tạo chuỗi `{ :result = call TEN_FN(:p1, :p2) }`.
     */
    public Object executeFunction(ConnectionManager.Connections connection, String functionName, int sqlTypeReturn, SqlParameter[] params) throws AppSqlException {
        if (this.validateSqlInjection(params)) {
            ArrayList<Object> result = new ArrayList<>();
            NameValue resultName = new NameValue("result", "result");
            String sql = this.getSqlFnString(functionName, params, false, resultName);
            try (Handle handle = Jdbi.create(getDataSource(connection)).open()) {
                Call call = handle.createCall(sql);
                if (params != null && params.length > 0) {
                    for (SqlParameter sqlParameter : params) {
                        if (sqlParameter.getDirection() == SqlParameter.ParameterDirection.INPUT)
                            if (sqlParameter.getValue() != null)
                                call.bind(sqlParameter.getName(), sqlParameter.getValue());
                            else
                                call.bindNull(sqlParameter.getName(), sqlParameter.getSqlType());
                        else
                            call.registerOutParameter(sqlParameter.getName(), sqlParameter.getSqlType());
                    }
                }
                call.registerOutParameter(resultName.getValue().toString(), sqlTypeReturn);
                try {
                    call.invoke(outParameters -> {
                        if (params != null) {
                            for (int i = 0; i < params.length; i++) {
                                if (params[i].getDirection() == SqlParameter.ParameterDirection.OUTPUT) {
                                    if (params[i].getSqlType() == java.sql.Types.REF_CURSOR) {
                                        if (params[i].getMapper() != null) {
                                            params[i].setOutValue(outParameters.getRowSet(params[i].getName()).map(params[i].getMapper()).list());
                                        } else {
                                            ResultSet resultSet = (ResultSet) outParameters.getObject(params[i].getName());
                                            try {
                                                params[i].setOutValue(parseResultSet(resultSet));
                                            } catch (Exception e) {
                                                throw new RuntimeException(e);
                                            }
                                        }
                                    } else {
                                        params[i].setOutValue(outParameters.getObject(params[i].getName()));
                                    }
                                }
                            }
                        }
                        // Lấy giá trị return của Function
                        result.add(outParameters.getObject(resultName.getValue().toString()));
                    });
                } catch (Exception e) {
                    throw new AppSqlException(e);
                }
            }
            return result.size() == 1 ? result.get(0) : null;
        } else {
            throw new AppSqlException(this.MSG_SQL_INJECTION);
        }
    }

    // =========================================================================
    // #region 8. CÁC HÀM TIỆN ÍCH STORED PROCEDURE TRẢ VỀ CURSOR (THEO TÊN & VỊ TRÍ)
    // =========================================================================

    // [GỘP HÀM]: Gộp chuỗi hàm executeSpWithCursorToListMap và executeSpIdxWithCursorToListMap
    public ArrayList<Map<String, Object>> executeSpWithCursorToListMap(ConnectionManager.Connections connection, String storedProcedureName, SqlParameter... params) throws AppSqlException {
        Map<String, ArrayList<Map<String, Object>>> cursors = executeSpWithCursorsToListMap(this.connection, storedProcedureName, params);
        for (String key : cursors.keySet()) {
            return cursors.get(key);
        }
        return null;
    }

    public ArrayList<Map<String, Object>> executeSpIdxWithCursorToListMap(String storedProcedureName, SqlParameter... params) throws AppSqlException {
        Map<String, ArrayList<Map<String, Object>>> cursors = executeSpIdxWithCursorsToListMap(this.connection, storedProcedureName, params);
        for (String key : cursors.keySet()) {
            return cursors.get(key);
        }
        return null;
    }

    // [GỘP HÀM]: Lấy dòng đầu tiên của Cursor
    public Map<String, Object> executeSpWithCursorToMap(String storedProcedureName, SqlParameter... params) throws AppSqlException {
        ArrayList<Map<String, Object>> cursor = executeSpWithCursorToListMap(this.connection, storedProcedureName, params);
        return (cursor != null && !cursor.isEmpty()) ? cursor.get(0) : null;
    }

    // [GỘP HÀM]: Các hàm xử lý trả về Entities (JDBI Mapper)
    public ArrayList<?> executeSpWithCursorToEntities(String storedProcedureName, SqlParameter... params) throws AppSqlException {
        Map<String, ArrayList<?>> cursors = executeSpWithCursorsToEntities(this.connection, storedProcedureName, params);
        for (String key : cursors.keySet()) {
            return cursors.get(key);
        }
        return null;
    }


    public ArrayList<?> executeSpIdxWithCursorToEntities(String storedProcedureName, SqlParameter... params) throws AppSqlException {
        Map<String, ArrayList<?>> cursors = executeSpIdxWithCursorsToEntities(this.connection, storedProcedureName, params);
        for (String key : cursors.keySet()) {
            return cursors.get(key);
        }
        return null;
    }
    // =========================================================================
    // #region BỔ SUNG LOGIC CHO 2 HÀM PRIVATE ENTITIES (DAO/MAPPER)
    // =========================================================================

    /**
     * Hàm lõi: Thực thi Stored Procedure (theo tên) và lấy về danh sách các Entity.
     * Hoạt động tương tự `executeSpWithCursorsToListMap` nhưng không parse ResultSet thủ công.
     * Thay vào đó, nó dựa hoàn toàn vào `RowMapper<T>` hoặc `outItemType` đã được
     * cài đặt trong đối tượng `SqlParameter` (từ tầng Service gọi xuống) để JDBI tự map.
     */
    @SuppressWarnings("unchecked")
    private Map<String, ArrayList<?>> executeSpWithCursorsToEntities(ConnectionManager.Connections connection, String storedProcedureName, SqlParameter[] params) throws AppSqlException {
        Map<String, ArrayList<?>> result = new HashMap<>();

        // Thực thi Stored Procedure theo tên
        this.executeStoredProcedure(connection, storedProcedureName, params);

        if (params != null) {
            int count = 1;
            for (int i = 0; i < params.length; i++) {
                if (params[i].getDirection() == SqlParameter.ParameterDirection.OUTPUT) {
                    String outName = params[i].getOutName();
                    if (outName == null || outName.trim().isEmpty()) {
                        outName = ITEM_PREFIX_VALUE + count;
                    }
                    // Lấy danh sách đối tượng Entity đã được JDBI map từ RowMapper
                    result.put(outName, (ArrayList<?>) params[i].getOutValue());
                    count++;
                }
            }
        }
        return result;
    }

    /**
     * Hàm lõi: Thực thi Stored Procedure (theo vị trí/Index) và lấy về danh sách các Entity.
     * Cơ chế map Entity tương tự hàm theo tên bên trên.
     */
    @SuppressWarnings("unchecked")
    private Map<String, ArrayList<?>> executeSpIdxWithCursorsToEntities(ConnectionManager.Connections connection, String storedProcedureName, SqlParameter[] params) throws AppSqlException {
        Map<String, ArrayList<?>> result = new HashMap<>();

        // Thực thi Stored Procedure theo vị trí (Idx)
        this.executeStoredProcedureIdx(connection, storedProcedureName, params);

        if (params != null) {
            int count = 1;
            for (int i = 0; i < params.length; i++) {
                if (params[i].getDirection() == SqlParameter.ParameterDirection.OUTPUT) {
                    String outName = params[i].getOutName();
                    if (outName == null || outName.trim().isEmpty()) {
                        outName = ITEM_PREFIX_VALUE + count;
                    }
                    // Lấy danh sách đối tượng Entity đã được JDBI map từ RowMapper
                    result.put(outName, (ArrayList<?>) params[i].getOutValue());
                    count++;
                }
            }
        }
        return result;
    }


    // =========================================================================
    // #region 9. CÁC HÀM LÕI XỬ LÝ MULTIPLE CURSORS (Giữ nguyên logic gốc, dùng Varargs)
    // =========================================================================

    public Map<String, ArrayList<Map<String, Object>>> executeSpWithCursorsToListMap(String storedProcedureName, SqlParameter... params) throws AppSqlException {
        return executeSpWithCursorsToListMap(this.connection, storedProcedureName, params);
    }

    public Map<String, ArrayList<Map<String, Object>>> executeSpIdxWithCursorsToListMap(String storedProcedureName, SqlParameter... params) throws AppSqlException {
        return executeSpIdxWithCursorsToListMap(this.connection, storedProcedureName, params);
    }

    @SuppressWarnings("unchecked")
    public Map<String, ArrayList<Map<String, Object>>> executeSpWithCursorsToListMap(ConnectionManager.Connections connection, String storedProcedureName, SqlParameter[] params) throws AppSqlException {
        Map<String, ArrayList<Map<String, Object>>> result = new HashMap<>();
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                if (params[i].getDirection() == SqlParameter.ParameterDirection.OUTPUT) params[i].setMapper(null);
            }
        }
        this.executeStoredProcedure(connection, storedProcedureName, params);
        if (params != null) {
            int count = 1;
            for (int i = 0; i < params.length; i++) {
                if (params[i].getDirection() == SqlParameter.ParameterDirection.OUTPUT) {
                    String outName = params[i].getOutName();
                    if (outName == null || outName.trim().isEmpty()) outName = ITEM_PREFIX_VALUE + count;
                    if (params[i].getSqlType() == java.sql.Types.REF_CURSOR) {
                        result.put(outName, (ArrayList<Map<String, Object>>) params[i].getOutValue());
                    } else {
                        ArrayList<Map<String, Object>> arrayList = new ArrayList<>();
                        Map<String, Object> item = new HashMap<>();
                        item.put("item", params[i].getOutValue());
                        arrayList.add(item);
                        result.put(outName, arrayList);
                    }
                    count++;
                }
            }
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    public Map<String, ArrayList<Map<String, Object>>> executeSpIdxWithCursorsToListMap(ConnectionManager.Connections connection, String storedProcedureName, SqlParameter[] params) throws AppSqlException {
        Map<String, ArrayList<Map<String, Object>>> result = new HashMap<>();
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                if (params[i].getDirection() == SqlParameter.ParameterDirection.OUTPUT) params[i].setMapper(null);
            }
        }
        this.executeStoredProcedureIdx(connection, storedProcedureName, params);
        if (params != null) {
            int count = 1;
            for (int i = 0; i < params.length; i++) {
                if (params[i].getDirection() == SqlParameter.ParameterDirection.OUTPUT) {
                    String outName = params[i].getOutName();
                    if (outName == null || outName.trim().isEmpty()) outName = ITEM_PREFIX_VALUE + count;
                    result.put(outName, (ArrayList<Map<String, Object>>) params[i].getOutValue());
                    count++;
                }
            }
        }
        return result;
    }

    // =========================================================================
    // #region 10. HỖ TRỢ TẠO CHUỖI SQL (SQL BUILDER)
    // =========================================================================

    private String getSqlSpString(String storedProcedureName, SqlParameter[] params, boolean useIndex) {
        return "{ " + getSpFnSqlString(storedProcedureName, params, useIndex) + " }";
    }

    private String getSpFnSqlString(String spFnName, SqlParameter[] params, boolean useIndex) {
        StringBuilder prs = new StringBuilder();
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                if (i > 0) prs.append(", ");
                prs.append(useIndex ? "?" : ":" + params[i].getName());
            }
        }
        return "call " + spFnName + "(" + prs + ")";
    }

    private String getSqlFnString(String functionName, SqlParameter[] params, boolean useIndex, NameValue outName) {
        for (SqlParameter sqlParameter : params) {
            if (sqlParameter.getDirection() == SqlParameter.ParameterDirection.OUTPUT)
                outName.setValue(outName.getValue() + "_" + sqlParameter.getName());
        }
        return "{ :" + outName.getValue() + " = " + getSpFnSqlString(functionName, params, useIndex) + " }";
    }
}