package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/dbAcademia?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "root";
    private static final String SENHA = "1234";

    public Connection getConnection() {
        try {
            // Mensagem clara quando o .jar do conector MySQL não está no Build Path
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver do MySQL não encontrado. "
                    + "Adicione o mysql-connector-j (.jar) ao Build Path do projeto.", e);
        }

        try {
            return DriverManager.getConnection(URL, USUARIO, SENHA);
        } catch (SQLException e) {
            throw new RuntimeException("Não foi possível conectar ao banco dbAcademia: " + e.getMessage(), e);
        }
    }
}
