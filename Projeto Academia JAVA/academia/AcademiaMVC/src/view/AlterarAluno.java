package view;

import controller.AlunoController;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import model.AlunoCadastrado;
import model.Instrutor;
import model.Plano;

public class AlterarAluno extends JFrame {

    private final AlunoController controller = new AlunoController();
    private final PainelPessoa painel = new PainelPessoa();
    private final AlunoCadastrado original;
    private final Runnable aoSalvar;

    private JComboBox<Plano> cbPlano;
    private JComboBox<Instrutor> cbInstrutor;

    public AlterarAluno(AlunoCadastrado aluno, Runnable aoSalvar) {
        this.original = aluno;
        this.aoSalvar = aoSalvar;

        setTitle("Alterar Aluno");
        setSize(800, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);

        add(painel);
        painel.preencher(aluno);

        List<Plano> planos = new ArrayList<>();
        List<Instrutor> instrutores = new ArrayList<>();
        try {
            planos = controller.listarPlanos();
            instrutores = controller.listarInstrutores();
        } catch (RuntimeException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Erro ao acessar o banco de dados:\n" + e.getMessage(), "Erro", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        // posição 0 = nenhum, para não atribuir um plano/instrutor sem o usuário escolher
        planos.add(0, null);
        instrutores.add(0, null);

        addLabel("Plano: ", 280);
        cbPlano = new JComboBox<>(planos.toArray(new Plano[0]));
        cbPlano.setRenderer(rendererOpcional("(sem plano)"));
        cbPlano.setBounds(150, 280, 250, 25);
        add(cbPlano);
        selecionarPlano(aluno.getPlanoEscolhido());

        addLabel("Instrutor: ", 320);
        cbInstrutor = new JComboBox<>(instrutores.toArray(new Instrutor[0]));
        cbInstrutor.setRenderer(rendererOpcional("(sem instrutor)"));
        cbInstrutor.setBounds(150, 320, 250, 25);
        add(cbInstrutor);
        selecionarInstrutor(aluno.getInstrutorResponsavel());

        JButton btSalvar = new JButton("Salvar alterações");
        btSalvar.setBounds(150, 370, 160, 30);
        add(btSalvar);
        btSalvar.addActionListener(e -> salvar());

        setVisible(true);
    }

    // Mostra um texto no lugar do item null
    private static DefaultListCellRenderer rendererOpcional(String textoNulo) {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list, value == null ? textoNulo : value,
                        index, selected, focus);
            }
        };
    }

    // Seleciona no combo o plano atual do aluno (compara pelo id, pois os objetos vêm de consultas diferentes)
    private void selecionarPlano(Plano atual) {
        if (atual == null) return;
        for (int i = 0; i < cbPlano.getItemCount(); i++) {
            if (cbPlano.getItemAt(i) != null && cbPlano.getItemAt(i).getId() == atual.getId()) {
                cbPlano.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selecionarInstrutor(Instrutor atual) {
        if (atual == null) return;
        for (int i = 0; i < cbInstrutor.getItemCount(); i++) {
            if (cbInstrutor.getItemAt(i) != null && cbInstrutor.getItemAt(i).getId() == atual.getId()) {
                cbInstrutor.setSelectedIndex(i);
                return;
            }
        }
    }

    private void salvar() {
        AlunoCadastrado aluno = new AlunoCadastrado(
                painel.getNome(), painel.getCpf(), painel.getEmail(), painel.getTelefone(),
                painel.getIdade(), painel.getEndereco(), painel.getSexo(), painel.getSenha(),
                (Plano) cbPlano.getSelectedItem(), (Instrutor) cbInstrutor.getSelectedItem());
        aluno.setId(original.getId()); // o id identifica qual registro será alterado

        String erro = controller.alterar(aluno);
        if (erro != null) {
            JOptionPane.showMessageDialog(this, erro, "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Aluno alterado com sucesso!");
        aoSalvar.run();
        dispose();
    }

    private void addLabel(String texto, int y) {
        JLabel lb = new JLabel(texto);
        lb.setBounds(40, y, 100, 25);
        add(lb);
    }
}