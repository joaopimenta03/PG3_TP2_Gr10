package trab2.grupo3;

import trab2.grupo1.Book;
import trab2.grupo1.BookGenre;
import trab2.grupo1.Library;
import trab2.grupo2.LibraryIO;

import javax.swing.*;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Janela principal da aplicação "Library App".
 * Os menus File e Report disparam as operações; os resultados vão para a área de texto (LogPanel).
 */
public class LibraryApp extends JFrame {
    private static final int MASK = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

    private static final Comparator<Book> BY_AUTHOR_TITLE = Comparator
            .comparing(Book::author, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(Book::title, String.CASE_INSENSITIVE_ORDER)
            .thenComparingInt(Book::year);
    private static final Comparator<Book> BY_TITLE = Comparator
            .comparing(Book::title, String.CASE_INSENSITIVE_ORDER)
            .thenComparingInt(Book::year);
    private static final Comparator<Book> BY_YEAR_DESC = Comparator.comparingInt(Book::year).reversed();

    /** Operação de exportação de um catálogo para ficheiro (ex.: LibraryIO::exportCatalogToFile). */
    private interface Exporter {
        void export(Library library, String filename) throws IOException;
    }

    private Library library = new Library();
    private final LogPanel log = new LogPanel();

    public LibraryApp() {
        super("Library App");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);     // o fecho passa pela confirmação
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exit();
            }
        });
        setJMenuBar(createMenuBar());
        add(log);
        setSize(900, 600);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryApp().setVisible(true));
    }

    // ------------------------------------------------------------------ menus

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu file = menu("File", KeyEvent.VK_F);
        item(file, "New", KeyEvent.VK_N, KeyEvent.VK_N, this::newCatalog);
        item(file, "Load...", KeyEvent.VK_L, KeyEvent.VK_L, this::loadCatalog);
        item(file, "Save file...", KeyEvent.VK_S, KeyEvent.VK_S, () -> exportTo("Save catalog to file",
                "Catalog saved to file", "Text file", "txt", LibraryIO::exportCatalogToFile));
        item(file, "Save csv...", KeyEvent.VK_V, KeyEvent.VK_V, () -> exportTo("Save catalog to CSV",
                "Catalog saved to CSV file", "CSV file", "csv", LibraryIO::exportCatalogToCSV));
        file.addSeparator();
        item(file, "Add...", KeyEvent.VK_A, KeyEvent.VK_A, this::addBook);
        item(file, "Remove...", KeyEvent.VK_R, KeyEvent.VK_R, this::removeBook);
        item(file, "Delete...", KeyEvent.VK_D, KeyEvent.VK_D, this::deleteBook);
        file.addSeparator();
        item(file, "Exit", KeyEvent.VK_X, KeyEvent.VK_E, this::exit);

        JMenu report = menu("Report", KeyEvent.VK_R);

        JMenu quantity = menu("Quantity", KeyEvent.VK_Q);
        item(quantity, "ISBN...", KeyEvent.VK_I, 0, this::quantityByIsbn);
        item(quantity, "Title & Author...", KeyEvent.VK_T, 0, this::quantityByTitleAuthor);
        item(quantity, "Year & Editor...", KeyEvent.VK_Y, 0, this::quantityByYearEditor);
        report.add(quantity);

        JMenu list = menu("List books", KeyEvent.VK_L);
        item(list, "All", KeyEvent.VK_A, 0, this::listAll);
        item(list, "ISBN...", KeyEvent.VK_I, 0, this::listByIsbn);
        item(list, "Genre...", KeyEvent.VK_G, 0, this::listByGenre);
        item(list, "Title key...", KeyEvent.VK_K, 0, this::listByTitleKey);
        item(list, "Author...", KeyEvent.VK_U, 0, this::listByAuthor);
        item(list, "Title & Author...", KeyEvent.VK_T, 0, this::listByTitleAuthor);
        item(list, "Year...", KeyEvent.VK_Y, 0, this::listByYear);
        report.add(list);

        JMenu group = menu("Group books", KeyEvent.VK_G);
        item(group, "Author...", KeyEvent.VK_A, 0, this::groupByAuthor);
        item(group, "Genre...", KeyEvent.VK_G, 0, this::groupByGenre);
        report.add(group);

        // Extra (não obrigatório): exporta títulos agrupados, usando o LibraryIO
        JMenu export = menu("Export titles", KeyEvent.VK_E);
        item(export, "By genre...", KeyEvent.VK_G, 0, () -> exportTo("Export titles by genre",
                "Titles by genre saved to file", "Text file", "txt", LibraryIO::exportTitlesByGenre));
        item(export, "By author (csv)...", KeyEvent.VK_A, 0, () -> exportTo("Export titles by author",
                "Titles by author saved to CSV file", "CSV file", "csv", LibraryIO::exportTitlesByAuthor));
        report.add(export);

        bar.add(file);
        bar.add(report);
        return bar;
    }

    private static JMenu menu(String text, int mnemonic) {
        JMenu menu = new JMenu(text);
        menu.setMnemonic(mnemonic);
        return menu;
    }

    /** Cria um item de menu com mnemónica e (se key != 0) atalho Ctrl+key. */
    private static void item(JMenu menu, String text, int mnemonic, int key, Runnable action) {
        JMenuItem item = new JMenuItem(text, mnemonic);
        if (key != 0)
            item.setAccelerator(KeyStroke.getKeyStroke(key, MASK));
        item.addActionListener(e -> action.run());
        menu.add(item);
    }

    // ------------------------------------------------------------------ menu File

    private void newCatalog() {
        if (!library.listAllBooks().isEmpty() && JOptionPane.showConfirmDialog(this,
                "Discard the current catalog?", "New catalog",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.YES_OPTION)
            return;                                          // cancelar não altera o catálogo
        library = new Library();
        log.log("New empty catalog created");
    }

    private void loadCatalog() {
        FileDialogs.open(this, "Load catalog", "Text file", "txt").ifPresent(path ->
                guard("Load catalog error", () -> {
                    LibraryIO.ImportResult result = LibraryIO.importCatalogFromFile(library, path.toString());
                    StringBuilder sb = new StringBuilder("Loading catalog from file: " + path.toAbsolutePath())
                            .append("\n\tSuccessful imported entries: ").append(result.importedEntries())
                            .append("\n\tNumber of copies: ").append(result.importedCopies())
                            .append("\n\tFailed imported entries: ").append(result.errors().size());
                    result.errors().forEach(err -> sb.append("\n\t\tLine ").append(err.lineNumber())
                            .append(": ").append(err.errorMessage()).append(" -> ").append(err.lineContent()));
                    log.log(sb.toString());
                }));
    }

    /** Pede um ficheiro de destino e exporta através de exporter. Fatoriza Save file, Save csv e os Export titles. */
    private void exportTo(String dialogTitle, String successMessage, String description, String extension,
                          Exporter exporter) {
        FileDialogs.save(this, dialogTitle, description, extension).ifPresent(path ->
                guard(dialogTitle + " error", () -> {
                    exporter.export(library, path.toString());
                    log.log(successMessage + ": " + path.toAbsolutePath());
                }));
    }

    private void addBook() {
        FormDialog form = new FormDialog(this, "Add book");
        JTextField title = form.addText("Title");
        JTextField author = form.addText("Author");
        JTextField year = form.addText("Year");
        JTextField editor = form.addText("Editor");
        JTextField isbn = form.addText("ISBN");
        JComboBox<BookGenre> genre = form.addEnum("Genre", BookGenre.class);
        JTextField quantity = form.addText("Quantity");
        form.show(() -> {
            Book book = new Book(required("Title", title), required("Author", author), parseInt("Year", year),
                    required("Editor", editor), required("ISBN", isbn), (BookGenre) genre.getSelectedItem());
            int copies = parseInt("Quantity", quantity);
            library.addBook(book, copies);
            log.log("Book added: " + book + ", quantity: " + copies);
        });
    }

    private void removeBook() {
        textForm("Remove book", "ISBN", isbn -> log.log("Book removed: " + library.removeBook(isbn)));
    }

    private void deleteBook() {
        textForm("Delete book", "ISBN", isbn -> {
            library.deleteBook(isbn);
            log.log("Book deleted: ISBN " + isbn);
        });
    }

    private void exit() {
        if (JOptionPane.showConfirmDialog(this, "Really want to exit?", "Close application",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    // ------------------------------------------------------------------ menu Report: quantidades

    private void quantityByIsbn() {
        textForm("Quantity of books", "ISBN", isbn ->
                log.log("Quantity of books with ISBN \"" + isbn + "\": " + library.getBookQuantity(isbn)));
    }

    private void quantityByTitleAuthor() {
        titleAuthorForm("Quantity of books", (title, author) -> log.log("Quantity of books with title \"" + title
                + "\" and author \"" + author + "\": " + library.getBooksQuantity(title, author)));
    }

    private void quantityByYearEditor() {
        FormDialog form = new FormDialog(this, "Quantity of books");
        JTextField year = form.addText("Year");
        JTextField editor = form.addText("Editor");
        form.show(() -> {
            int y = parseInt("Year", year);
            String e = required("Editor", editor);
            log.log("Quantity of books with year \"" + y + "\" and editor \"" + e + "\": "
                    + library.getBooksQuantity(y, e));
        });
    }

    // ------------------------------------------------------------------ menu Report: listagens

    private void listAll() {
        logBooks("All books in the library:", library.listAllBooks().stream().sorted(BY_AUTHOR_TITLE).toList());
    }

    private void listByIsbn() {
        textForm("List books", "ISBN", isbn ->
                logBooks("Book with ISBN \"" + isbn + "\":", List.of(library.getBookByISBN(isbn))));
    }

    private void listByGenre() {
        FormDialog form = new FormDialog(this, "List books");
        JComboBox<BookGenre> genre = form.addEnum("Genre", BookGenre.class);
        form.show(() -> {
            BookGenre g = (BookGenre) genre.getSelectedItem();
            logBooks("Books of genre " + g + ":", library.listBooksByGenre(g).stream().sorted(BY_AUTHOR_TITLE).toList());
        });
    }

    private void listByTitleKey() {
        textForm("List books", "Title key", key -> logBooks("Books with title containing \"" + key + "\":",
                library.listBooksByTitleKeyword(key).stream().sorted(BY_AUTHOR_TITLE).toList()));
    }

    private void listByAuthor() {
        textForm("List books", "Author", author -> logBooks("Books of author \"" + author + "\":",
                library.listAllBooks().stream()
                        .filter(b -> b.author().equalsIgnoreCase(author))
                        .sorted(BY_TITLE).toList()));
    }

    private void listByTitleAuthor() {
        titleAuthorForm("List books", (title, author) -> logBooks(
                "Books with title \"" + title + "\" and author \"" + author + "\":",
                library.listBooksByTitleAndAuthor(title, author)));
    }

    private void listByYear() {
        FormDialog form = new FormDialog(this, "List books");
        JTextField year = form.addText("Year");
        form.show(() -> {
            int y = parseInt("Year", year);
            logBooks("Books published in " + y + ":", library.listBooksByYear(y));
        });
    }

    // ------------------------------------------------------------------ menu Report: agrupamentos

    private void groupByAuthor() {
        guard("Group books error", () -> logGroups("Books grouped by author:", "Author",
                library.groupBooksByAuthor(), BY_YEAR_DESC));
    }

    private void groupByGenre() {
        guard("Group books error", () -> logGroups("Books grouped by genre:", "Genre",
                new TreeMap<>(library.groupBooksByGenre()), BY_AUTHOR_TITLE));   // TreeMap: géneros pela ordem do enum
    }

    // ------------------------------------------------------------------ escrita de resultados

    private void logBooks(String header, List<Book> books) {
        StringBuilder sb = new StringBuilder(header);
        if (books.isEmpty())
            sb.append("\n\t(no books found)");
        books.forEach(book -> sb.append("\n\t").append(book));
        log.log(sb.toString());
    }

    private <K> void logGroups(String header, String label, Map<K, ? extends Collection<Book>> groups,
                               Comparator<Book> order) {
        StringBuilder sb = new StringBuilder(header);
        if (groups.isEmpty())
            sb.append("\n\t(no books found)");
        groups.forEach((key, books) -> {
            sb.append("\n").append(label).append(": ").append(key);
            books.stream().sorted(order).forEach(book -> sb.append("\n\t").append(book));
        });
        log.log(sb.toString());
    }

    // ------------------------------------------------------------------ formulários reutilizáveis

    private void textForm(String title, String label, Consumer<String> action) {
        FormDialog form = new FormDialog(this, title);
        JTextField field = form.addText(label);
        form.show(() -> action.accept(required(label, field)));
    }

    private void titleAuthorForm(String title, BiConsumer<String, String> action) {
        FormDialog form = new FormDialog(this, title);
        JTextField titleField = form.addText("Title");
        JTextField authorField = form.addText("Author");
        form.show(() -> action.accept(required("Title", titleField), required("Author", authorField)));
    }

    private static String required(String name, JTextField field) {
        String value = field.getText().trim();
        if (value.isEmpty())
            throw new IllegalArgumentException(name + " is required.");
        return value;
    }

    private static int parseInt(String name, JTextField field) {
        try {
            return Integer.parseInt(required(name, field));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be an integer number.");
        }
    }

    /** Executa uma operação; qualquer erro é mostrado ao utilizador e a aplicação continua. */
    private void guard(String errorTitle, FormDialog.Action action) {
        try {
            action.run();
        } catch (Exception e) {
            FormDialog.showError(this, errorTitle, FormDialog.describe(e));
        }
    }
}
