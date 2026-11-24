package br.com.tmanagertech.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {
    private static final String URL = variavel("TMANAGER_DB_URL",
            "jdbc:mysql://localhost:3306/tmanager_tech?useSSL=false&serverTimezone=America/Sao_Paulo");
    private static final String USER = variavel("TMANAGER_DB_USER", "root");
    private static final String PASSWORD = variavel("TMANAGER_DB_PASSWORD", "");

    private ConnectionFactory() { }

    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String variavel(String nome, String padrao) {
        String valor = System.getenv(nome);
        return valor == null || valor.isBlank() ? padrao : valor;
    }
}

