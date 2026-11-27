package view;

import controller.AulaController;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Aula;

public class AulasCadastradas extends JFrame {

    private final AulaController controller = new AulaController();
    private DefaultTableModel modelo;

    public AulasCadastradas() {
        setTitle("Aulas Cadastradas");
        setSize(800, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);

        JLabel lbTitulo = new JLabel("Grade de Aulas");
        lbTitulo.setBounds(150, 15, 300, 25);
        add(lbTitulo);

        String[] colunas = {"Data", "Hora", "Nome do aluno", "Modalidade", "Instructor"};
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JScrollPane scroll = new JScrollPane(new JTable(modelo));
        scroll.setBounds(40, 55, 700, 280);
        add(scroll);

        JButton btNova = new JButton("Nova aula");
        btNova.setBounds(40, 350, 120, 30);
        add(btNova);
        btNova.addActionListener(e -> new CadastrarAula(this::carregar));

        carregar();
        setVisible(true);
    }

    private void carregar() {
        List<Aula> aulas;
        try {
            aulas = controller.listarAulas();
        } catch (RuntimeException e) {
            aulas = new ArrayList<>();
            Mensagens.erroBanco(this, e);
        }
        modelo.setRowCount(0);
        for (Aula a : aulas) {
            modelo.addRow(new Object[]{
                    a.getDataFormatada(), a.getHorario(), a.getNome(), a.getModalidade(),
                    a.getInstrutor() != null ? a.getInstrutor() : "-"
            });
        }
    }
}
