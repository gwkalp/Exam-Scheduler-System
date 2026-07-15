package com.mycompany.yazlab1.front;

import java.sql.*;

public class DbUtil {
    // Tek yerde bağlantı bilgileri
    public static final String URL  = "jdbc:postgresql://localhost:5432/postgres";
    public static final String USER = "postgres";
    public static final String PASS = "123";

    // users.department -> schema (whitelist) 
public static String schemaForDepartment(String dept) {
    if (dept == null) throw new IllegalArgumentException("Department null");

    String d = dept.trim().toLowerCase();

    // Türkçe karakterleri sadeleştir (opsiyonel ama faydalı)
    d = d.replace('ğ','g').replace('ü','u').replace('ş','s')
         .replace('ı','i').replace('ö','o').replace('ç','c');

    switch (d) {
        // Computer
        case "bilgisayar", "bilgisayar muhendisligi", "ceng",
             "computer", "computer engineering", "comp":
            return "computer";

        // Software
        case "yazilim", "yazilim muhendisligi", "se",
             "software", "software engineering", "soft":
            return "software";

        // Electrical
        case "elektrik", "elektrik muhendisligi", "ee",
             "electrical", "electrical engineering", "elec":
            return "electrical";

        // Electronics
        case "elektronik", "elektronik muhendisligi", "ece", "electronics engineering",
             "electronics", "electro":
            return "electronics";

        // Civil
        case "insaat", "insaat muhendisligi",
             "civil", "civil engineering":
            return "civil";

        default:
            throw new IllegalArgumentException("Unknown department: " + dept);
    }
}


    /** Şema ayarlı connection döndürür (SET search_path). */
    public static Connection openConnForUserDept(String department) throws SQLException {
        Connection c = DriverManager.getConnection(URL, USER, PASS);
        String schema = schemaForDepartment(department);
        try (Statement st = c.createStatement()) {
            st.execute("SET search_path TO " + schema + ", public");
        }
        return c;
    }

    /** (Opsiyonel) aktif search_path’i logla. */
    public static void logSearchPath(Connection c) {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SHOW search_path")) {
            if (rs.next()) System.out.println("search_path = " + rs.getString(1));
        } catch (SQLException ignore) {}
    }
}
