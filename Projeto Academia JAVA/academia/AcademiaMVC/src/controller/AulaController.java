package controller;

import dao.AulaDAO;
import dao.InstrutorDAO;
import java.util.List;
import model.Aula;
import model.Instrutor;

public class AulaController {
    private final AulaDAO aulaDAO = new AulaDAO();
    private final InstrutorDAO instrutorDAO = new InstrutorDAO();

    public List<Aula> listarAulas() { return aulaDAO.listar(); }
    public List<Instrutor> listarInstrutores() { return instrutorDAO.listar(); }

    /** Retorna null se deu certo; senão, a mensagem de erro. */
    public String cadastrar(Aula aula) {
        if (Validador.vazio(aula.getNome())) {
            return "Informe o nome da aula.";
        }
        if (Validador.vazio(aula.getDiaSemana())) {
            return "Informe o dia da semana.";
        }
        if (Validador.vazio(aula.getHorario()) || !aula.getHorario().matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            return "Informe um horário válido (HH:mm).";
        }
        if (aula.getVagas() <= 0) {
            return "Informe uma quantidade de vagas válida.";
        }
        if (aula.getInstrutor() == null) {
            return "Cadastre ao menos um Instrutor antes de cadastrar uma aula.";
        }

        try {
            aulaDAO.salvar(aula);
        } catch (RuntimeException e) {
            return "Erro ao acessar o banco de dados: " + e.getMessage();
        }
        return null;
    }
}
