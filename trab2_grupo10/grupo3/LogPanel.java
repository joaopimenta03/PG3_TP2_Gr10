package trab2.grupo3;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/** Área de resultados ("logger view") com os controlos para guardar o conteúdo em ficheiro e para o limpar. */
final class LogPanel extends JPanel {
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private final JTextArea area = new JTextArea();
    private final JTextField filename = new JTextField(20);

    LogPanel() {
        super(new BorderLayout());

        area.setEditable(false);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createTitledBorder("Logger view"));
        add(scroll, BorderLayout.CENTER);

        filename.setBorder(BorderFactory.createTitledBorder("Log filename"));
        JButton save = new JButton("Save logs to file");
        JButton clear = new JButton("Clear logger view");
        save.addActionListener(e -> saveLogs());
        clear.addActionListener(e -> area.setText(""));   // só limpa a vista; o catálogo não é afetado

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(save);
        buttons.add(clear);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(filename, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
    }

    /** Acrescenta uma entrada com data/hora. As linhas seguintes à primeira trazem a sua própria indentação. */
    void log(String message) {
        area.append("[" + LocalDateTime.now().format(TIMESTAMP) + "] - " + message + "\n\n");
        area.setCaretPosition(area.getDocument().getLength());   // mostra a entrada mais recente
    }

    private void saveLogs() {
        Component owner = SwingUtilities.getWindowAncestor(this);
        String name = filename.getText().trim();
        Path path;
        if (name.isEmpty()) {                                    // sem nome escrito: pergunta através de um seletor
            Optional<Path> chosen = FileDialogs.save(owner, "Save logs", "Text file", "txt");
            if (chosen.isEmpty()) return;
            path = chosen.get();
            filename.setText(path.toString());
        } else {
            try {
                path = Path.of(name);
            } catch (InvalidPathException e) {
                FormDialog.showError(owner, "Save logs error", "Invalid file name: " + name);
                return;
            }
        }
        try {
            Files.writeString(path, area.getText(), StandardCharsets.UTF_8);
            log("Logs saved to file: " + path.toAbsolutePath());
        } catch (IOException e) {
            FormDialog.showError(owner, "Save logs error", FormDialog.describe(e));
        }
    }
}
