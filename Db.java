package com.studentunion.data;
import java.io.*;
import java.sql.*;
import java.util.*;

public final class Db {
    private Db() {}
    public static Connection connect() throws SQLException {
        Properties p = new Properties();
        try (FileReader r = new FileReader("db.properties")) { p.load(r); }
        catch (IOException e) { /* fall back to the defaults below */ }
        return DriverManager.getConnection(p.getProperty("db.url", "jdbc:mysql://localhost:3306/wsu_voting"),
                p.getProperty("db.user", "root"), p.getProperty("db.password", ""));
    }
    private static PreparedStatement prepare(Connection c, String sql, Object... args) throws SQLException {
        PreparedStatement s = c.prepareStatement(sql);
        for (int i = 0; i < args.length; i++) s.setObject(i + 1, args[i]);
        return s;
    }
    public static List<String[]> query(String sql, Object... args) throws AppException {
        try (Connection c = connect(); PreparedStatement s = prepare(c, sql, args); ResultSet r = s.executeQuery()) {
            List<String[]> rows = new ArrayList<>();
            int n = r.getMetaData().getColumnCount();
            while (r.next()) {
                String[] row = new String[n];
                for (int i = 0; i < n; i++) row[i] = Objects.toString(r.getString(i + 1), "");
                rows.add(row);
            }
            return rows;
        } catch (SQLException e) { throw friendly(e); }
    }
    public static void update(String sql, Object... args) throws AppException {
        try (Connection c = connect(); PreparedStatement s = prepare(c, sql, args)) {
            if (s.executeUpdate() == 0) throw new AppException("No matching record found.");
        } catch (SQLException e) { throw friendly(e); }
    }
    /** Runs both inserts or neither. */
    public static void transaction(String sql1, Object[] a1, String sql2, Object[] a2) throws AppException {
        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try (PreparedStatement x = prepare(c, sql1, a1); PreparedStatement y = prepare(c, sql2, a2)) {
                x.executeUpdate(); y.executeUpdate(); c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) { throw friendly(e); }
    }
    private static AppException friendly(SQLException e) {
        String state = Objects.toString(e.getSQLState(), "");
        if (state.startsWith("23")) return new AppException("Not allowed: it is a duplicate, is used by another record, or refers to a missing ID.", e);
        if (state.startsWith("08")) return new AppException("Cannot reach the database. Check that MySQL is running.", e);
        return new AppException("Database error. Check db.properties and schema.sql.", e);
    }
}
