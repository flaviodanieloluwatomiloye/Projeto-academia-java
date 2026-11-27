package controller;

import dao.AlunoDAO;
import dao.AulaDAO;
import dao.InstrutorDAO;
import java.util.List;
import model.Aula;
import model.Instrutor;

public class AulaController {
    private final AulaDAO aulaDAO = new AulaDAO();
    private final InstrutorDAO instrutorDAO = new InstrutorDAO();
    private final AlunoDAO alunoDAO = new AlunoDAO();

    public List<Aula> listarAulas() { return aulaDAO.listar(); }
    public List<Instrutor> listarInstrutores() { return instrutorDAO.listar(); }

    /** Sugestões de nomes de alunos enquanto o usuário digita. Em caso de erro no banco, não sugere nada. */
    public List<String> buscarNomesAlunos(String termo) {
        if (Validador.vazio(termo)) {
            return new java.util.ArrayList<>();
        }
        try {
            return alunoDAO.buscarNomes(termo.trim(), 8);
        } catch (RuntimeException e) {
            return new java.util.ArrayList<>();
        }
    }

    /** Retorna null se deu certo; senão, a mensagem de erro. */
    public String cadastrar(Aula aula) {
        if (Validador.vazio(aula.getNome())) {
            return "Informe o nome do aluno.";
        }
        if (aula.getData() == null) {
            return "Informe uma data válida (DD/MM/AAAA).";
        }
        if (Validador.vazio(aula.getHorario()) || !aula.getHorario().matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            return "Informe um horário válido (HH:mm).";
        }
        if (Validador.vazio(aula.getModalidade())) {
            return "Selecione a modalidade.";
        }
        if (aula.getInstrutor() == null) {
            return "Cadastre ao menos um Instrutor antes de cadastrar uma aula.";
        }

        try {
            if (!alunoDAO.existePorNome(aula.getNome().trim())) {
                return "Aluno não encontrado. Digite o nome de um aluno cadastrado e escolha-o na lista.";
            }
            aulaDAO.salvar(aula);
        } catch (RuntimeException e) {
            return "Erro ao acessar o banco de dados: " + e.getMessage();
        }
        return null;
    }
}