package trab2.grupo1;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record Book(String title, String author, int year, String editor, String isbn, BookGenre genre) {
    /**
     * Verifica a igualdade entre este Book e o objeto recebido no parâmetro obj.
     * @param obj   referência do objeto a comparar.
     * @return true se os dois objetos tiverem o mesmo ISBN; false, caso contrário
     */

    private static final Pattern BOOK_PATTERN = Pattern.compile(
            "Book:\\{title: (.*), author: (.*), year: (\\d+), editor: (.*), isbn: (.*), genre: (\\w+)}");
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        return obj instanceof Book other && Objects.equals(isbn, other.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(isbn);
    }

    /**
     * Retorna uma ‘string’ com o formato: "Book:{title: <title>, author: <author>, year: <year>, editor: <editor>,
     * isbn: <isbn>, genre: <genre>}", onde os 'tokens' envolvidos entre os caracteres '<' e '>', incluídos, correspondem
     * aos atributos do livro.
     * Versão base: considere que os atributos de book não incluem o caractere separador (ou seja, não incluem o caractere vírgula).
     * Versão valorizada: se os atributos title, author ou editor incluírem caracteres vírgula, os mesmos devem ficar envolvidos entre
     * caracteres aspas na 'string' retornada.
     * @return Uma 'string' com a representação do estado deste objeto.
     */

    @Override
    public String toString() {
        return "Book:{title: " + quote(title) + ", author: " + quote(author) + ", year: " + year +
                ", editor: " + quote(editor) + ", isbn: " + quote(isbn) + ", genre: " + genre + "}";
    }

    private static String quote(String value) {
        if (value != null && (value.contains(",") || value.contains("\"")))
            return "\"" + value.replace("\"", "\"\"") + "\"";
        return value;
    }

    private static String unquote(String value) {
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\""))
            return value.substring(1, value.length() - 1).replace("\"\"", "\"");
        return value;
    }

    /**
     * Cria um Book a partir do texto produzido por toString.
     * @param text texto no formato devolvido por toString.
     * @return o livro correspondente.
     * @throws IllegalArgumentException com a mensagem "Invalid book format" se o texto não respeitar o formato
     *         (inclui ano ou género inválidos).
     */
    public static Book parse(String text) {
        if (text == null)
            throw new IllegalArgumentException("Invalid book format");
        Matcher m = BOOK_PATTERN.matcher(text);
        if (!m.matches())                       // a linha inteira tem de obedecer ao formato
            throw new IllegalArgumentException("Invalid book format");
        try {
            return new Book(unquote(m.group(1)), unquote(m.group(2)), Integer.parseInt(m.group(3)),
                    unquote(m.group(4)), unquote(m.group(5)), BookGenre.valueOf(m.group(6)));
        } catch (IllegalArgumentException e) {  // ano fora de int (NumberFormatException) ou género inexistente
            throw new IllegalArgumentException("Invalid book format");
        }
    }
}

