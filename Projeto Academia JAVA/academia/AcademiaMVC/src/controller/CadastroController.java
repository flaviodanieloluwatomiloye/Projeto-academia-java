package controller;

import dao.AlunoDAO;
import java.util.List;
import model.AlunoCadastrado;

public class CadastroController {
    private final AlunoDAO alunoDAO = new AlunoDAO();

    public List<AlunoCadastrado> listarAlunos() { return alunoDAO.listar(); }
}
