package trab2.grupo2;

import trab2.grupo1.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.io.*;
import java.util.function.*;

public class LibraryIO {

    /**
     * Abre o ficheiro filename (UTF-8) para escrita, executa body e fecha o ficheiro.
     * Como Consumer não pode lançar exceções verificadas, os IOException ocorridos dentro de body são
     * encapsulados em UncheckedIOException (ver writeLine) e aqui voltam a ser lançados como IOException.
     */
    private static void writeFile(String filename, Consumer<BufferedWriter> body) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filename), StandardCharsets.UTF_8)) {
            body.accept(writer);
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }

    /** Escreve uma linha; converte IOException em UncheckedIOException para poder ser usado em lambdas. */
    private static void writeLine(BufferedWriter writer, String line) {
        try {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Formato CSV: um campo com vírgulas, aspas ou mudanças de linha vai entre aspas; as aspas internas são duplicadas. */
    private static String csv(String field) {
        String value = String.valueOf(field);
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r"))
            return "\"" + value.replace("\"", "\"\"") + "\"";
        return value;
    }

    // ------------------------------------------------------------------

    /**
     * Exporta o catálogo da biblioteca library para um ficheiro de texto, codificado em UTF-8, com nome filename.
     * Uma entrada do catálogo é representada por uma linha no ficheiro, com o seguinte formato:
     * Book:{title: <title>, author: <author>, year: <year>, editor: <editor>, isbn: <isbn>, genre: <genre>},<quantity>
     * onde <title>, <author>, <year>, <editor>, <isbn> e <genre> são os valores correspondentes aos atributos do livro,
     * e <quantity> é a quantidade de cópias desse livro na biblioteca.
     * A implementação deste método utiliza um Consumer e o método forEachCatalogEntry da classe Library para produzir
     * a saída no ficheiro.
     * @param library A biblioteca cujo catálogo será exportado.
     * @param filename O nome do ficheiro onde o catálogo será exportado.
     * @throws IOException Se ocorrer um erro na criação do ficheiro.
     */
    public static void exportCatalogToFile(Library library, String filename) throws IOException {
        writeFile(filename, writer ->
                library.forEachCatalogEntry(entry ->
                        writeLine(writer, entry.getBook() + "," + entry.getQuantity())));
    }

    /**
     * Exporta o catálogo da biblioteca library para um ficheiro de texto com formato CSV (Comma-Separated Values),
     * codificado em UTF-8 e com nome filename.
     * A primeira linha do ficheiro contém os nomes das colunas: title, author, year, editor, isbn, genre, quantity.
     * As restantes linhas contêm os valores correspondentes aos atributos do livro e a quantidade de cópias desse livro
     * na biblioteca, separados por vírgulas.
     * A implementação deste método utiliza um Consumer e o método forEachCatalogEntry da classe Library para produzir
     * a saída no ficheiro.
     * @param library A biblioteca cujo catálogo será exportado.
     * @param filename O nome do ficheiro onde o catálogo será exportado.
     * @throws IOException Se ocorrer um erro na criação do ficheiro.
     */
    public static void exportCatalogToCSV(Library library, String filename) throws IOException {
        writeFile(filename, writer -> {
            writeLine(writer, "title,author,year,editor,isbn,genre,quantity");
            library.forEachCatalogEntry(entry -> {
                Book b = entry.getBook();
                writeLine(writer, String.join(",",
                        csv(b.title()), csv(b.author()), String.valueOf(b.year()), csv(b.editor()),
                        csv(b.isbn()), String.valueOf(b.genre()), String.valueOf(entry.getQuantity())));
            });
        });
    }

    public record ImportError(int lineNumber, String lineContent, String errorMessage) {};
    public record ImportResult(int importedEntries, int importedCopies, List<ImportError> errors) {};

    /**
     * Importa o catálogo de livros de um ficheiro de texto, codificado em UTF-8, com nome filename para a biblioteca library.
     * Cada linha do ficheiro deve ter o seguinte formato:
     * Book:{title: <title>, author: <author>, year: <year>, editor: <editor>, isbn: <isbn>, genre: <genre>},<quantity>
     * onde <title>, <author>, <year>, <editor>, <isbn> e <genre> são os valores correspondentes aos atributos do livro,
     * e <quantity> é a quantidade de cópias desse livro na biblioteca.
     * Sugere-se a utilização do método split da classe String para dividir cada linha do ficheiro de texto em duas componentes:
     * 1. Atributos que caracterizam um livro;
     * 2. Quantidade de cópias desse livro.
     * Uma expressão regular que permite concretizar este objetivo é: ",(?=\\d+$)". Procure esclarecer o significado desta
     * expressão regular na documentação da classe Pattern.
     * A implementação deste método deve utilizar o método parse da classe Book para criar um objeto Book a partir
     * da primeira componente da linha do ficheiro de texto.
     * Uma linha inválida é registada e o processamento continua. A adição de livros com códigos ISBN já existentes
     * acumula quantidades.
     * O método retorna um objeto ImportResult que contém o número de entradas importadas com sucesso, o número total
     * de cópias importadas e uma lista de erros encontrados durante a importação.
     * Cada erro é representado por um objeto ImportError que contém o número da linha, o conteúdo da linha e uma
     * mensagem de erro. As mensagens de erro são obtidas por análise dos testes unitários da classe BookTest e
     * da classe LibraryIOTest.
     * @param library A biblioteca para a qual o catálogo será importado.
     * @param filename O nome do ficheiro do qual o catálogo será importado.
     * @return Um objeto ImportResult que contém o número de entradas importadas com sucesso, o número total de cópias
     * importadas e uma lista de erros encontrados durante a importação.
     * @throws IOException Se ocorrer um erro durante o processo de abertura e leitura do ficheiro.
     */
    public static ImportResult importCatalogFromFile(Library library, String filename) throws IOException {
        final String ENTRY_ERROR = "Invalid catalog entry format";
        final String BOOK_ERROR = "Invalid book format";

        int importedEntries = 0;
        int importedCopies = 0;
        List<ImportError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(Path.of(filename), StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;

                // Separa na última vírgula, desde que seguida apenas de dígitos até ao fim da linha
                String[] parts = line.split(",(?=\\d+$)");
                if (parts.length != 2) {
                    errors.add(new ImportError(lineNumber, line, ENTRY_ERROR));
                    continue;
                }

                int quantity;
                try {
                    quantity = Integer.parseInt(parts[1]);
                } catch (NumberFormatException e) {           // demasiado grande para int
                    errors.add(new ImportError(lineNumber, line, ENTRY_ERROR));
                    continue;
                }
                if (quantity <= 0) {
                    errors.add(new ImportError(lineNumber, line, ENTRY_ERROR));
                    continue;
                }

                Book book;
                try {
                    book = Book.parse(parts[0]);
                } catch (RuntimeException e) {                // parse sinaliza formato inválido com uma exceção não verificada
                    errors.add(new ImportError(lineNumber, line, BOOK_ERROR));
                    continue;
                }

                library.addBook(book, quantity);
                importedEntries++;
                importedCopies += quantity;
            }
        }
        return new ImportResult(importedEntries, importedCopies, errors);
    }

    /**
     * Método genérico que recebe uma coleção de livros agrupados por uma chave K, uma função que mapeia cada livro
     * para um objeto de tipo R, um supplier que fornece uma coleção nova e vazia de objetos de tipo R, e um consumer
     * que consome cada objeto de tipo R e a chave K correspondente.
     * Para cada entrada do mapa, o método adiciona à coleção obtida através do supplier o resultado da aplicação da função
     * de mapeamento. Para cada entrada na nova coleção aplica o consumer, passando o objeto de tipo R e a chave K correspondente.
     * @param booksMap Coleção de livros agrupados por uma chave K.
     * @param supplier Fornecedor de uma coleção nova e vazia de objetos de tipo R.
     * @param mapper Função que mapeia cada livro para um objeto de tipo R.
     * @param consumer Consumidor que consome cada objeto de tipo R e a chave K correspondente.
     * @param <K> Tipo da chave que agrupa os livros.
     * @param <V> Tipo da coleção de livros.
     * @param <R> Tipo do objeto resultante da aplicação da função de mapeamento.
     */
    public static <K, V extends Collection<Book>, R> void exportGroup(
            Map<K,V> booksMap, Supplier<? extends Collection<R>> supplier, Function<Book, R> mapper, BiConsumer<R, K> consumer) {
        booksMap.forEach((key, books) -> {
            Collection<R> results = supplier.get();           // coleção nova para cada grupo
            books.forEach(book -> results.add(mapper.apply(book)));
            results.forEach(result -> consumer.accept(result, key));
        });
    }

    /**
     * Exporta os títulos dos livros da biblioteca library agrupados por género para um ficheiro de texto, codificado
     * em UTF-8, com nome filename.
     * Cada linha do ficheiro contém o género e o título do livro, separados por uma vírgula.
     * Não devem existir títulos de livros repetidos dentro de cada grupo e devem estar ordenados alfabeticamente,
     * sem distinguir maiúsculas de minúsculas.
     * A implementação deste método deve recorrer ao método groupBooksByGenre da classe Library para agrupar os livros
     * por género e passa o resultado ao método exportGroup. O supplier, mapper e consumer são definidos de forma a
     * produzir a saída desejada no ficheiro.
     * @param library A biblioteca cujos títulos dos livros serão exportados.
     * @param filename O nome do ficheiro onde os títulos dos livros serão exportados.
     * @throws IOException Se ocorrer um erro na criação do ficheiro.
     */
    public static void exportTitlesByGenre(Library library, String filename) throws IOException {
        writeFile(filename, writer ->
                exportGroup(library.groupBooksByGenre(),
                        () -> new TreeSet<String>(String.CASE_INSENSITIVE_ORDER),   // sem repetidos e ordenado
                        Book::title,
                        (title, genre) -> writeLine(writer, genre + "," + title)));
    }

    /**
     * Exporta os títulos dos livros da biblioteca library agrupados por autor para um ficheiro de texto com formato CSV
     * (Comma-Separated Values), codificado em UTF-8, com nome filename.
     * A primeira linha do ficheiro contém os nomes das colunas (author e title) e as restantes linhas contêm pares autor,
     * título. Os autores são exportados por ordem alfabética. Não devem existir títulos de livros repetidos dentro de
     * cada grupo e devem estar ordenados alfabeticamente, sem distinguir maiúsculas de minúsculas.
     * A implementação deste método deve recorrer ao método groupBooksByAuthor da classe Library para agrupar os livros
     * por autor e passa o resultado ao método exportGroup. O supplier, mapper e consumer são definidos de forma a
     * produzir a saída desejada no ficheiro.
     * @param library A biblioteca cujos títulos dos livros serão exportados.
     * @param filename O nome do ficheiro onde os títulos dos livros serão exportados.
     * @throws IOException Se ocorrer um erro na criação do ficheiro.
     */
    public static void exportTitlesByAuthor(Library library, String filename) throws IOException {
        writeFile(filename, writer -> {
            writeLine(writer, "author,title");
            exportGroup(library.groupBooksByAuthor(),
                    () -> new TreeSet<String>(String.CASE_INSENSITIVE_ORDER),
                    Book::title,
                    (title, author) -> writeLine(writer, csv(author) + "," + csv(title)));
        });
    }
}