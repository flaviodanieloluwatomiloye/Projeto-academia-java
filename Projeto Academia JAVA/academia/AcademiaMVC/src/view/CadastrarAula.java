package view;

import controller.AulaController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.MaskFormatter;
import model.Aula;
import model.Instrutor;

public class CadastrarAula extends JFrame {

    private static final String[] MODALIDADES = {
        "Natação", "Musculação", "Karatê", "Jiu-jitsu", "Judô", "Pilates",
        "Yoga", "Funcional", "Boxe", "Muay Thai", "Dança", "Crossfit"
    };

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final AulaController controller = new AulaController();
    private final Runnable aoSalvar;

    private JTextField txNome;
    private JFormattedTextField txData, txHorario;
    
    private JComboBox<String> cbModalidade;
    private JComboBox<Instrutor> cbInstrutor;
    private DefaultTableModel modelo;

    // autocompletar do campo Nome
    private final DefaultListModel<String> sugestoes = new DefaultListModel<>();
    private final JList<String> listaSugestoes = new JList<>(sugestoes);
    private final JScrollPane scrollSugestoes = new JScrollPane(listaSugestoes);
    private final JPopupMenu popupSugestoes = new JPopupMenu();
    private Timer timerBusca;
    private boolean atualizandoNome;

    public CadastrarAula(Runnable aoSalvar) {
        this.aoSalvar = aoSalvar;

        setTitle("Cadastrar Aula");
        setSize(800, 600);
        setMinimumSize(new Dimension(520, 480));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 10));

        add(criarFormulario(), BorderLayout.NORTH);
        add(criarTabela(), BorderLayout.CENTER);

        carregar();
        setVisible(true);
    }

    /** Nome, Data, Hora, Modalidade, Instructor e o botão "Salvar Aula". */
    private JPanel criarFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 0, 40));

        txNome = new JTextField();
        configurarAutocompletar();
        txData = campoComMascara("##/##/####");
        txHorario = campoComMascara("##:##");
        cbModalidade = new JComboBox<>(MODALIDADES);

        List<Instrutor> instrutores = new ArrayList<>();
        try {
            instrutores = controller.listarInstrutores();
        } catch (RuntimeException e) {
            Mensagens.erroBanco(this, e);
        }
        cbInstrutor = new JComboBox<>(instrutores.toArray(new Instrutor[0]));

        adicionarLinha(form, 0, "Nome: ", txNome);
        adicionarLinha(form, 1, "Data (DD/MM/AAAA): ", txData);
        adicionarLinha(form, 2, "Hora: ", txHorario);
        adicionarLinha(form, 3, "Modalidade: ", cbModalidade);
        adicionarLinha(form, 4, "Instructor: ", cbInstrutor);

        JButton btSalvar = new JButton("Salvar Aula");
        btSalvar.addActionListener(e -> salvar());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = 5;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(10, 0, 5, 0);
        form.add(btSalvar, c);

        return form;
    }

    /** Tabela compacta com as aulas já cadastradas. */
    private JScrollPane criarTabela() {
        String[] colunas = {"Data", "Hora", "Nome do aluno", "Modalidade", "Instructor"};
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(22);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(50);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(110);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(180);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 40, 20, 40), scroll.getBorder()));
        return scroll;
    }

    private void salvar() {
        String dataTexto = txData.getText();
        if (dataTexto.contains("_")) {
            aviso("Informe uma data válida (DD/MM/AAAA).");
            return;
        }
        LocalDate data;
        try {
            data = LocalDate.parse(dataTexto, FORMATO_DATA);
        } catch (DateTimeParseException e) {
            aviso("Informe uma data válida (DD/MM/AAAA).");
            return;
        }

        String horario = txHorario.getText();
        if (horario.contains("_")) {
            aviso("Informe um horário válido (HH:mm).");
            return;
        }

        Aula aula = new Aula(txNome.getText().trim(), data, horario,
                (String) cbModalidade.getSelectedItem(), (Instrutor) cbInstrutor.getSelectedItem());

        String erro = controller.cadastrar(aula);
        if (erro != null) {
            aviso(erro);
            return;
        }

        JOptionPane.showMessageDialog(this, "Aula cadastrada com sucesso!");
        aoSalvar.run();
        carregar();
        limpar();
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

    private void limpar() {
        atualizandoNome = true;
        txNome.setText("");
        atualizandoNome = false;
        popupSugestoes.setVisible(false);
        txData.setValue(null);
        txHorario.setValue(null);
        cbModalidade.setSelectedIndex(0);
        txNome.requestFocusInWindow();
    }

    // ---------- Autocompletar do campo Nome ----------

    /** Mostra os nomes de alunos do banco enquanto o usuário digita no campo Nome. */
    private void configurarAutocompletar() {
        popupSugestoes.setFocusable(false);   // o foco continua no campo Nome
        listaSugestoes.setFocusable(false);
        listaSugestoes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaSugestoes.setFixedCellHeight(22);
        scrollSugestoes.setFocusable(false);
        popupSugestoes.add(scrollSugestoes);

        listaSugestoes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int i = listaSugestoes.locationToIndex(e.getPoint());
                if (i >= 0) {
                    listaSugestoes.setSelectedIndex(i);
                    escolherSugestao();
                }
            }
        });

        // espera 250 ms depois da última tecla para não consultar o banco a cada letra
        timerBusca = new Timer(250, e -> buscarSugestoes());
        timerBusca.setRepeats(false);

        txNome.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { agendarBusca(); }
            @Override public void removeUpdate(DocumentEvent e) { agendarBusca(); }
            @Override public void changedUpdate(DocumentEvent e) { agendarBusca(); }
        });

        txNome.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!popupSugestoes.isVisible()) {
                    return;
                }
                int total = sugestoes.getSize();
                int atual = listaSugestoes.getSelectedIndex();
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_DOWN:
                        listaSugestoes.setSelectedIndex(Math.min(atual + 1, total - 1));
                        listaSugestoes.ensureIndexIsVisible(listaSugestoes.getSelectedIndex());
                        e.consume();
                        break;
                    case KeyEvent.VK_UP:
                        listaSugestoes.setSelectedIndex(Math.max(atual - 1, 0));
                        listaSugestoes.ensureIndexIsVisible(listaSugestoes.getSelectedIndex());
                        e.consume();
                        break;
                    case KeyEvent.VK_ENTER:
                        if (atual >= 0) {
                            escolherSugestao();
                            e.consume();
                        }
                        break;
                    case KeyEvent.VK_ESCAPE:
                        popupSugestoes.setVisible(false);
                        e.consume();
                        break;
                    default:
                        break;
                }
            }
        });

        txNome.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                popupSugestoes.setVisible(false);
            }
        });
    }

    private void agendarBusca() {
        if (!atualizandoNome) {
            timerBusca.restart();
        }
    }

    /** Consulta o banco fora da thread da tela, para a digitação não travar. */
    private void buscarSugestoes() {
        final String termo = txNome.getText().trim();
        if (termo.isEmpty() || !txNome.isShowing()) {
            popupSugestoes.setVisible(false);
            return;
        }
        new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() {
                return controller.buscarNomesAlunos(termo);
            }

            @Override
            protected void done() {
                try {
                    // ignora resposta antiga: o usuário já digitou outra coisa
                    if (!termo.equals(txNome.getText().trim()) || !txNome.isShowing()) {
                        return;
                    }
                    mostrarSugestoes(get());
                } catch (Exception e) {
                    popupSugestoes.setVisible(false);
                }
            }
        }.execute();
    }

    private void mostrarSugestoes(List<String> nomes) {
        sugestoes.clear();
        for (String n : nomes) {
            sugestoes.addElement(n);
        }
        if (nomes.isEmpty()) {
            popupSugestoes.setVisible(false);
            return;
        }
        int altura = Math.min(nomes.size(), 6) * 22 + 4;
        scrollSugestoes.setPreferredSize(new Dimension(txNome.getWidth(), altura));
        popupSugestoes.pack();
        popupSugestoes.show(txNome, 0, txNome.getHeight());
        txNome.requestFocusInWindow();
    }

    private void escolherSugestao() {
        String nome = listaSugestoes.getSelectedValue();
        if (nome == null) {
            return;
        }
        atualizandoNome = true;
        txNome.setText(nome);
        atualizandoNome = false;
        popupSugestoes.setVisible(false);
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    private static JFormattedTextField campoComMascara(String mascara) {
        try {
            MaskFormatter mf = new MaskFormatter(mascara);
            mf.setPlaceholderCharacter('_');
            return new JFormattedTextField(mf);
        } catch (ParseException e) {
            return new JFormattedTextField();
        }
    }

    private static void adicionarLinha(JPanel painel, int linha, String texto, java.awt.Component campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = linha;
        c.insets = new Insets(5, 0, 5, 10);

        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        painel.add(new JLabel(texto), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 5, 0);
        painel.add(campo, c);
    }
}