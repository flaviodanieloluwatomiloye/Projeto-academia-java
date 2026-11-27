package view;

import controller.AulaController;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.text.MaskFormatter;
import model.Aula;
import model.Instrutor;

public class CadastrarAula extends JFrame {

    private final AulaController controller = new AulaController();
    private final Runnable aoSalvar;

    private JTextField txNome, txVagas;
    private JFormattedTextField txHorario;
    private JComboBox<String> cbDia;
    private JComboBox<Instrutor> cbInstrutor;

    public CadastrarAula(Runnable aoSalvar) {
        this.aoSalvar = aoSalvar;

        setTitle("Cadastrar Aula");
        setSize(420, 330);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);

        addLabel("Nome: ", 20);
        txNome = new JTextField();
        txNome.setBounds(150, 20, 200, 25);
        add(txNome);

        addLabel("Dia da semana: ", 60);
        cbDia = new JComboBox<>(new String[]{"Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo"});
        cbDia.setBounds(150, 60, 120, 25);
        add(cbDia);

        addLabel("Horário: ", 100);
        try {
            MaskFormatter mf = new MaskFormatter("##:##");
            mf.setPlaceholderCharacter('_');
            txHorario = new JFormattedTextField(mf);
        } catch (ParseException e) {
            txHorario = new JFormattedTextField();
        }
        txHorario.setBounds(150, 100, 60, 25);
        add(txHorario);

        addLabel("Vagas: ", 140);
        txVagas = new JTextField();
        txVagas.setBounds(150, 140, 60, 25);
        add(txVagas);

        List<Instrutor> instrutores = new ArrayList<>();
        try {
            instrutores = controller.listarInstrutores();
        } catch (RuntimeException e) {
            Mensagens.erroBanco(this, e);
        }
        addLabel("Instrutor: ", 180);
        cbInstrutor = new JComboBox<>(instrutores.toArray(new Instrutor[0]));
        cbInstrutor.setBounds(150, 180, 220, 25);
        add(cbInstrutor);

        JButton btSalvar = new JButton("Salvar");
        btSalvar.setBounds(150, 230, 120, 30);
        add(btSalvar);
        btSalvar.addActionListener(e -> salvar());

        setVisible(true);
    }

    private void salvar() {
        int vagas;
        try {
            vagas = Integer.parseInt(txVagas.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vagas precisa ser um número.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String horario = txHorario.getText();
        if (horario.contains("_")) {
            JOptionPane.showMessageDialog(this, "Informe um horário válido (HH:mm).",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Aula aula = new Aula(txNome.getText(), (String) cbDia.getSelectedItem(), horario, vagas,
                (Instrutor) cbInstrutor.getSelectedItem());

        String erro = controller.cadastrar(aula);
        if (erro != null) {
            JOptionPane.showMessageDialog(this, erro, "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Aula cadastrada com sucesso!");
        aoSalvar.run();
        dispose();
    }

    private void addLabel(String texto, int y) {
        JLabel lb = new JLabel(texto);
        lb.setBounds(20, y, 120, 25);
        add(lb);
    }
}
