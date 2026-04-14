package placementpack;

import java.sql.*;

public class DBConnection {
    // <<-- EDIT these for your environment
    private static final String URL = "jdbc:oracle:thin:@localhost:1521:XE"; // or "localhost:1521:xe"
    private static final String USER = "placement";
    private static final String PASSWORD = "placement123";
    // ---------------------------------------

    static {
        try {
            // ensure ojdbc11.jar on classpath
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("Oracle JDBC Driver not found. Add ojdbc jar to classpath.");
            e.printStackTrace();
        }
    }

    /**
     * Returns a connection with autoCommit=false (we commit manually).
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        conn.setAutoCommit(false);
        return conn;
    }
    public static void testConnection() {
        try (Connection c = getConnection()) {
            System.out.println("DB connection OK: " + c.getMetaData().getURL());
            c.close();
        } catch (SQLException e) {
            System.err.println("DB connection FAILED:");
            e.printStackTrace();
        }
    }
}
