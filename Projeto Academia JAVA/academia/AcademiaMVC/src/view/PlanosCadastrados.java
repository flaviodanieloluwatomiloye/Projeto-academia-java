package view;

import controller.PlanoController;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Plano;

public class PlanosCadastrados extends JFrame {

    private final PlanoController controller = new PlanoController();
    private DefaultTableModel modelo;

    public PlanosCadastrados() {
        setTitle("Planos Cadastrados");
        setSize(800, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);

        JLabel lbTitulo = new JLabel("Lista de Planos");
        lbTitulo.setBounds(150, 15, 300, 25);
        add(lbTitulo);

        String[] colunas = {"Nome", "Preço (R$)", "Duração (meses)", "Tipo"};
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JScrollPane scroll = new JScrollPane(new JTable(modelo));
        scroll.setBounds(40, 55, 700, 280);
        add(scroll);

        JButton btNovo = new JButton("Novo plano");
        btNovo.setBounds(40, 350, 120, 30);
        add(btNovo);
        btNovo.addActionListener(e -> new CadastrarPlano(this::carregar));

        carregar();
        setVisible(true);
    }

    private void carregar() {
        List<Plano> planos;
        try {
            planos = controller.listarPlanos();
        } catch (RuntimeException e) {
            planos = new ArrayList<>();
            Mensagens.erroBanco(this, e);
        }
        modelo.setRowCount(0);
        for (Plano p : planos) {
            modelo.addRow(new Object[]{
                    p.getNomePlano(), String.format("%.2f", p.getPreco()), p.getDuracao(), p.getIntervaloPagamento()
            });
        }
    }
}
