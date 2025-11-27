package org.factory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    public static Connection getConnection() throws SQLException {
        // Lê configurações do banco a partir de variáveis de ambiente
        // Exige que as variáveis de ambiente estejam definidas. Não deixar defaults com credenciais reais.
        String url = System.getenv("DB_URL");
        String usuario = System.getenv("DB_USER");
        String senha = System.getenv("DB_PASS");

        if (url == null || usuario == null || senha == null) {
            throw new SQLException(
                "Configuração do banco ausente. Defina as variáveis de ambiente DB_URL, DB_USER e DB_PASS antes de executar a aplicação."
            );
        }

        // Garante que o driver JDBC do Oracle seja carregado
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver JDBC do Oracle não encontrado!", e);
        }

        try {
            return DriverManager.getConnection(url, usuario, senha);
        } catch (SQLException e) {
            throw new SQLException("Falha ao conectar ao banco de dados. Verifique as variáveis de ambiente DB_URL/DB_USER/DB_PASS.", e);
        }
    }
}