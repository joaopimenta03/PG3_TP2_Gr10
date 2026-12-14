package trab2.grupo3;

import javax.swing.*;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;

/**
 * Formulário em janela de diálogo (rótulo + campo por linha, botões OK/Cancel).
 * Se a ação executada ao premir OK falhar, o erro é mostrado e o formulário volta a abrir com os valores já
 * preenchidos, para o utilizador poder corrigir. Cancel não executa nada.
 */
public final class FormDialog {

    /** Ação executada ao confirmar o formulário. Pode lançar qualquer exceção. */
    public interface Action {
        void run() throws Exception;
    }

    private final Component parent;
    private final String title;
    private final JPanel panel = new JPanel(new GridBagLayout());
    private int row = 0;

    public FormDialog(Component parent, String title) {
        this.parent = parent;
        this.title = title;
    }

    public JTextField addText(String label) {
        JTextField field = new JTextField(20);
        addRow(label, field);
        return field;
    }

    public <E extends Enum<E>> JComboBox<E> addEnum(String label, Class<E> type) {
        JComboBox<E> combo = new JComboBox<>(type.getEnumConstants());
        addRow(label, combo);
        return combo;
    }

    private void addRow(String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++;
        c.insets = new Insets(2, 4, 2, 4);

        JLabel text = new JLabel(label + ":");
        text.setFont(text.getFont().deriveFont(Font.BOLD));
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        panel.add(text, c);

        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        panel.add(field, c);
    }

    /** Mostra o formulário; em OK executa action. Em caso de erro mostra-o e volta a mostrar o formulário. */
    public void show(Action action) {
        while (JOptionPane.showConfirmDialog(parent, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                action.run();
                return;
            } catch (Exception e) {
                showError(parent, title + " error", describe(e));
            }
        }
    }

    public static void showError(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    /** Converte uma exceção numa mensagem compreensível para o utilizador. */
    public static String describe(Exception e) {
        if (e instanceof NoSuchFileException) return "File not found: " + e.getMessage();
        if (e instanceof AccessDeniedException) return "Access denied: " + e.getMessage();
        if (e instanceof IOException) return "File access error: " + e.getMessage();
        return e.getMessage() != null ? e.getMessage() : e.toString();
    }
}
