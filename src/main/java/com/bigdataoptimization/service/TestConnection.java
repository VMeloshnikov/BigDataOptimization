package com.bigdataoptimization.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TestConnection {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:postgresql://localhost:5432/bigdata_db";
        String user = "postgres";
        String password = "postgres";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("✅ Подключение успешно! БД: " + conn.getCatalog());
            ResultSet rs = conn.createStatement().executeQuery("SELECT version()");
            rs.next();
            System.out.println("📦 Версия PostgreSQL: " + rs.getString(1));
        } catch (SQLException e) {
            System.out.println("❌ Ошибка подключения: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
