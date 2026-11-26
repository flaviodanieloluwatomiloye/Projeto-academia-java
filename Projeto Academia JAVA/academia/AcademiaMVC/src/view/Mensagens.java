package view;

import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Mostra erros de banco sem impedir que a tela abra. */
final class Mensagens {

    private Mensagens() {}

    /** O aviso aparece depois que a janela já foi exibida. */
    static void erroBanco(Component pai, RuntimeException e) {
        e.printStackTrace();
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(pai,
                "Erro ao acessar o banco de dados:\n" + e.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE));
    }
}
