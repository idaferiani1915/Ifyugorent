package Util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/IFYUGORENT";
    private static final String DB_USER = "root"; // ganti sesuai user MySQL
    private static final String DB_PASS = "";     // ganti sesuai password MySQL

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // pastikan driver ada
        } catch (ClassNotFoundException e) {
            System.err.println("Driver JDBC tidak ditemukan!");
            e.printStackTrace();
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }
}
