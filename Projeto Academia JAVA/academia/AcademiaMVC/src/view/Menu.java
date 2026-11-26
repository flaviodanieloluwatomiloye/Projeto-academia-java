package view;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.SwingConstants;

public class Menu extends JFrame {

    public Menu() {
        setSize(800, 600);
        setTitle("Menu - Academia");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);

        add(new JLabel("Bem-vindo à Academia", SwingConstants.CENTER));

        JMenuBar bar = new JMenuBar();
        bar.add(menu("Alunos",
                item("Alunos Cadastrados", () -> new AlunosMatriculados()),
                item("Cadastrar Aluno", () -> new CadastrarAluno())));
        bar.add(menu("Professores",
                item("Professores Cadastrados", () -> new InstrutoresCadastrados()),
                item("Cadastrar Professor", () -> new CadastrarInstrutor())));
        bar.add(menu("Planos",
                item("Planos Cadastrados", () -> new PlanosCadastrados()),
                item("Cadastrar Plano", () -> new CadastrarPlano())));
        bar.add(menu("Aulas",
                item("Aulas Cadastradas", () -> new AulasCadastradas()),
                item("Cadastrar Aula", () -> new CadastrarAula(() -> {}))));
        bar.add(menu("Sair",
                item("Confirmar Saída", () -> System.exit(0))));
        setJMenuBar(bar);

        setVisible(true);
    }

    private static JMenu menu(String titulo, JMenuItem... itens) {
        JMenu m = new JMenu(titulo);
        for (JMenuItem i : itens) m.add(i);
        return m;
    }

    private static JMenuItem item(String texto, Runnable acao) {
        JMenuItem i = new JMenuItem(texto);
        i.addActionListener(e -> acao.run());
        return i;
    }
}
