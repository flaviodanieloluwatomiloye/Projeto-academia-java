package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import model.Aula;
import model.Instrutor;

public class AulaDAO {

    public void salvar(Aula aula) {
        String sql = "INSERT INTO tbAula (nome, diaSemana, horario, vagas, idInstrutor) VALUES (?, ?, ?, ?, ?)";

        try (Connection conexao = new Conection().getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, aula.getNome());
            stmt.setString(2, aula.getDiaSemana());
            stmt.setString(3, aula.getHorario());
            stmt.setInt(4, aula.getVagas());
            if (aula.getInstrutor() != null) {
                stmt.setInt(5, aula.getInstrutor().getId());
            } else {
                stmt.setNull(5, Types.INTEGER);
            }
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Aula> listar() {
        List<Aula> aulas = new ArrayList<>();
        String sql = "SELECT * FROM tbAula ORDER BY FIELD(diaSemana, 'Segunda','Terça','Quarta','Quinta','Sexta','Sábado','Domingo'), horario";

        try (Connection conexao = new Conection().getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            InstrutorDAO instrutorDAO = new InstrutorDAO();
            while (rs.next()) {
                int idInstrutor = rs.getInt("idInstrutor");
                Instrutor instrutor = rs.wasNull() ? null : instrutorDAO.buscarPorId(idInstrutor);

                Aula aula = new Aula(
                        rs.getString("nome"),
                        rs.getString("diaSemana"),
                        rs.getString("horario"),
                        rs.getInt("vagas"),
                        instrutor);
                aula.setId(rs.getInt("idAula"));
                aulas.add(aula);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return aulas;
    }
}
