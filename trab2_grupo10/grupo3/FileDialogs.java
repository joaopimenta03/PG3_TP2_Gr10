package trab2.grupo3;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/** Seleção de ficheiros para abrir/guardar. Cancelar devolve Optional.empty(). Lembra a última pasta usada. */
final class FileDialogs {
    private static File lastDirectory = null;

    private FileDialogs() {}

    static Optional<Path> open(Component parent, String title, String description, String... extensions) {
        JFileChooser chooser = chooser(title, description, extensions);
        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION)
            return Optional.empty();
        lastDirectory = chooser.getCurrentDirectory();
        return Optional.of(chooser.getSelectedFile().toPath());
    }

    static Optional<Path> save(Component parent, String title, String description, String... extensions) {
        JFileChooser chooser = chooser(title, description, extensions);
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION)
            return Optional.empty();
        lastDirectory = chooser.getCurrentDirectory();
        Path path = chooser.getSelectedFile().toPath();
        String name = path.getFileName().toString();
        if (!name.contains(".") && extensions.length > 0)           // acrescenta a extensão se o utilizador não a escreveu
            path = path.resolveSibling(name + "." + extensions[0]);
        if (Files.exists(path) && JOptionPane.showConfirmDialog(parent,
                "File " + path.getFileName() + " already exists. Overwrite?", title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.YES_OPTION)
            return Optional.empty();
        return Optional.of(path);
    }

    private static JFileChooser chooser(String title, String description, String... extensions) {
        JFileChooser chooser = new JFileChooser(lastDirectory);
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter(description, extensions));
        return chooser;
    }
}
