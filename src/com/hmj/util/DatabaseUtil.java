package com.hmj.util;

import com.hmj.domain.User;

import java.sql.*;
import java.util.ArrayList;

public class DatabaseUtil {
    // Navicat连接配置
    private static final String DB_URL = "jdbc:mysql://localhost:3306/fighting_game?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";
    private static Connection connection;

    static {
        initialize();
    }

    private static void initialize() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, USER, PASSWORD);
            createTables();
            System.out.println("Navicat MySQL数据库连接成功");
        } catch (Exception e) {
            System.out.println("MySQL数据库连接失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void createTables() {
        String createUserTable = "CREATE TABLE IF NOT EXISTS users (" +
                "id VARCHAR(20) PRIMARY KEY," +
                "username VARCHAR(50) UNIQUE NOT NULL," +
                "password VARCHAR(50) NOT NULL," +
                "phone VARCHAR(20) NOT NULL," +
                "status TINYINT DEFAULT 1," +
                "login_error_count INT DEFAULT 0" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createUserTable);
            System.out.println("用户表创建/检查成功");
        } catch (SQLException e) {
            System.out.println("创建表失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Connection getConnection() {
        if (connection == null) {
            System.out.println("数据库连接为空，请检查连接是否成功");
            return null;
        }
        return connection;
    }

    public static ArrayList<User> getAllUsers() {
        ArrayList<User> users = new ArrayList<>();
        if (connection == null) {
            System.out.println("数据库连接为空，无法查询用户");
            return users;
        }
        String sql = "SELECT * FROM users";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getString("id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setPhone(rs.getString("phone"));
                user.setStatus(rs.getInt("status") == 1);
                user.setLoginErrorCount(rs.getInt("login_error_count"));
                users.add(user);
            }
        } catch (SQLException e) {
            System.out.println("查询用户失败：" + e.getMessage());
            e.printStackTrace();
        }
        return users;
    }

    public static boolean addUser(User user) {
        if (connection == null) {
            System.out.println("数据库连接为空，无法添加用户");
            return false;
        }
        String sql = "INSERT INTO users (id, username, password, phone, status, login_error_count) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, user.getId());
            pstmt.setString(2, user.getUsername());
            pstmt.setString(3, user.getPassword());
            pstmt.setString(4, user.getPhone());
            pstmt.setInt(5, user.isStatus() ? 1 : 0);
            pstmt.setInt(6, user.getLoginErrorCount());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("添加用户失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateUser(User user) {
        if (connection == null) {
            System.out.println("数据库连接为空，无法更新用户");
            return false;
        }
        String sql = "UPDATE users SET password = ?, phone = ?, status = ?, login_error_count = ? WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, user.getPassword());
            pstmt.setString(2, user.getPhone());
            pstmt.setInt(3, user.isStatus() ? 1 : 0);
            pstmt.setInt(4, user.getLoginErrorCount());
            pstmt.setString(5, user.getUsername());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("更新用户失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static User findUserByUsername(String username) {
        if (connection == null) {
            System.out.println("数据库连接为空，无法查询用户");
            return null;
        }
        String sql = "SELECT * FROM users WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getString("id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setPhone(rs.getString("phone"));
                user.setStatus(rs.getInt("status") == 1);
                user.setLoginErrorCount(rs.getInt("login_error_count"));
                return user;
            }
        } catch (SQLException e) {
            System.out.println("查询用户失败：" + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.out.println("关闭数据库连接失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
}
