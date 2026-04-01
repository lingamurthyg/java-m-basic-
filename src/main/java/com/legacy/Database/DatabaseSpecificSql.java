// =============================================================================
// RULE ID   : cr-java-0074
// RULE NAME : Database-Specific SQL
// CATEGORY  : Database
// DESCRIPTION: Application contains SQL queries with vendor-specific syntax,
//              functions, or data types that are tied to particular database systems
//              (Oracle, SQL Server, MySQL). This prevents database portability and
//              migration to cloud-managed database services that may use different
//              database engines.
// =============================================================================
package com.legacy.Database;

import java.sql.*;

public class DatabaseSpecificSql {

    private Connection conn;

    public DatabaseSpecificSql(Connection conn) {
        this.conn = conn;
    }

    // VIOLATION cr-java-0074: Oracle ROWNUM pagination — not portable to PostgreSQL/MySQL
    public ResultSet getPagedOrders(int page, int pageSize) throws SQLException {
        String sql = "SELECT * FROM ( " +
                     "  SELECT a.*, ROWNUM rnum FROM ( " +    // VIOLATION cr-java-0074: ROWNUM is Oracle-only
                     "    SELECT * FROM ORDERS ORDER BY CREATED_DATE DESC " +
                     "  ) a WHERE ROWNUM <= ? " +
                     ") WHERE rnum > ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, page * pageSize);
        ps.setInt(2, (page - 1) * pageSize);
        return ps.executeQuery();
    }

    // VIOLATION cr-java-0074: Oracle CONNECT BY hierarchical query
    public ResultSet getOrganisationHierarchy(int rootId) throws SQLException {
        // VIOLATION cr-java-0074: CONNECT BY PRIOR is Oracle-specific hierarchical SQL
        String sql = "SELECT EMPLOYEE_ID, MANAGER_ID, NAME, LEVEL " +
                     "FROM EMPLOYEES " +
                     "START WITH EMPLOYEE_ID = ? " +
                     "CONNECT BY PRIOR EMPLOYEE_ID = MANAGER_ID";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, rootId);
        return ps.executeQuery();
    }

    // VIOLATION cr-java-0074: Oracle NVL function — use COALESCE for portability
    public ResultSet getOrdersWithDefaults() throws SQLException {
        // VIOLATION cr-java-0074: NVL is Oracle-specific; standard SQL uses COALESCE
        String sql = "SELECT ORDER_ID, NVL(DISCOUNT, 0), NVL2(COUPON_CODE, 'Y', 'N') " +
                     "FROM ORDERS";
        return conn.createStatement().executeQuery(sql);
    }

    // VIOLATION cr-java-0074: Oracle sequence for ID generation
    public int insertOrderWithSequence(String data) throws SQLException {
        // VIOLATION cr-java-0074: ORDERS_SEQ.NEXTVAL is Oracle-specific
        String sql = "INSERT INTO ORDERS (ORDER_ID, DATA) VALUES (ORDERS_SEQ.NEXTVAL, ?)";
        PreparedStatement ps = conn.prepareStatement(sql,
                new String[]{"ORDER_ID"});
        ps.setString(1, data);
        ps.executeUpdate();
        ResultSet keys = ps.getGeneratedKeys();
        return keys.next() ? keys.getInt(1) : -1;
    }

    // VIOLATION cr-java-0074: Oracle MERGE statement with proprietary hints
    public void upsertProduct(int productId, String data) throws SQLException {
        // VIOLATION cr-java-0074: MERGE with Oracle optimizer hint /*+ INDEX(t IDX_PROD) */
        String sql = "MERGE /*+ INDEX(t IDX_PRODUCT_ID) */ INTO PRODUCTS t " +
                     "USING DUAL ON (t.PRODUCT_ID = ?) " +
                     "WHEN MATCHED THEN UPDATE SET DATA = ? " +
                     "WHEN NOT MATCHED THEN INSERT (PRODUCT_ID, DATA) VALUES (?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, productId); ps.setString(2, data);
        ps.setInt(3, productId); ps.setString(4, data);
        ps.executeUpdate();
    }

    // VIOLATION cr-java-0074: Oracle TO_DATE function with format mask
    public ResultSet getOrdersForDate(String dateStr) throws SQLException {
        // VIOLATION cr-java-0074: TO_DATE with format is Oracle-specific
        String sql = "SELECT * FROM ORDERS WHERE TRUNC(CREATED_DATE) = TO_DATE(?, 'YYYY-MM-DD')";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, dateStr);
        return ps.executeQuery();
    }
}
