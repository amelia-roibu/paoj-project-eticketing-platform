package config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DatabaseConnection {
    private static Connection connection = null;

    private DatabaseConnection() {}

    public static Connection getConnection() {
        if (connection == null) {
            try {
                InputStream inputStream = DatabaseConnection.class.getClassLoader().getResourceAsStream("resources/db.properties");
                if (inputStream == null) {
                    throw new RuntimeException("Fisierul db.properties nu a fost gasit in resources!");
                }

                Properties properties = new Properties();
                properties.load(inputStream);

                String url = properties.getProperty("db.url");
                String user = properties.getProperty("db.user");
                String password = properties.getProperty("db.password");

                connection = DriverManager.getConnection(url, user, password);
                System.out.println("Conexiune la baza de date reusita!");

            } catch (Exception e) {
                System.out.println("Eroare la conectarea la baza de date!");
                e.printStackTrace();
            }
        }
        return connection;
    }
}