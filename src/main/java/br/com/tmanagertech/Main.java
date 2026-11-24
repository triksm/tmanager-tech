package br.com.tmanagertech;

import br.com.tmanagertech.ui.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Mantém o tema padrão do Java quando o tema do sistema não está disponível.
            }
            new MainFrame().setVisible(true);
        });
    }
}

