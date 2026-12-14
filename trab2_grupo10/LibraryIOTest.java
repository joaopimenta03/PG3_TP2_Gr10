package trab2.grupo2;

import trab2.grupo1.Book;
import trab2.grupo1.BookGenre;
import trab2.grupo1.Library;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;


class LibraryIOTest {
    private final Book[] books = {
            /*00*/new Book("Ensaio sobre a Cegueira", "José Saramago", 2021,"Porto Editora", "9789720039903", BookGenre.FICTION),
            /*01*/new Book("Ensaio sobre a Cegueira", "José Saramago", 2026,"Porto Editora", "9789720056566", BookGenre.FICTION),
            /*02*/new Book("Memorial do Convento", "José Saramago", 2014,"Porto Editora", "9789720046710", BookGenre.FICTION),
            /*03*/new Book("Memorial do Convento", "José Saramago", 2021,"Porto Editora", "9789720039927", BookGenre.FICTION),
            /*04*/new Book("O Ano da Morte de Ricardo Reis", "José Saramago", 2021,"Porto Editora", "9789720039910", BookGenre.FICTION),
            /*05*/new Book("O Evangelho segundo Jesus Cristo", "José Saramago", 2021,"Porto Editora", "9789720039941", BookGenre.FICTION),
            /*06*/new Book("Ensaio sobre a Lucidez", "José Saramago", 2014,"Porto Editora", "9789720046529", BookGenre.FICTION),
            /*07*/new Book("A Fórmula de Deus", "José Rodrigues dos Santos", 2006,"Gradiva", "9789896161392", BookGenre.FICTION),
            /*08*/new Book("O Sétimo Selo", "José Rodrigues dos Santos", 2007,"Gradiva", "9789896162085", BookGenre.FICTION),
            /*09*/new Book("O Codex 632", "José Rodrigues dos Santos", 2005,"Gradiva", "9789896160722", BookGenre.FICTION),
            /*10*/new Book("O Código da Vinci", "Dan Brown", 2025,"Planeta", "9789895870707", BookGenre.FICTION),
            /*11*/new Book("Anjos e Demónios", "Dan Brown", 2013,"11 X 17", "9789722526753", BookGenre.FICTION),
            /*12*/new Book("Inferno", "Dan Brown", 2013,"Bertrand Editora", "9789722526920", BookGenre.FICTION),
            /*13*/new Book("Inferno", "Dan Brown", 2016,"11 X 17", "9789722532594", BookGenre.FICTION),
            /*14*/new Book("Breve História do Tempo", "Stephen Hawking", 2000,"Gradiva", "9789726620105", BookGenre.SCIENCE),
            /*15*/new Book("Cosmos", "Carl Sagan", 1996,"Gradiva", "9789726624523", BookGenre.SCIENCE),
            /*16*/new Book("Cosmos", "Carl Sagan", 2001,"Gradiva", "9789726628071", BookGenre.SCIENCE),
            /*17*/new Book("O Gene Egoísta", "Richard Dawkins", 2018,"Gradiva", "9789896168285", BookGenre.SCIENCE),
            /*18*/new Book("Orgulho e Preconceito", "Jane Austen", 2014,"Editorial Presença", "9789722352291", BookGenre.ROMANCE),
            /*19*/new Book("Amor de Perdição", "Camilo Castelo Branco", 1998,"Livraria Civilização Editora", "9789722615129", BookGenre.ROMANCE),
            /*20*/new Book("Os Maias", "Eça de Queirós", 2001,"Dom Quixote", "9789722019989", BookGenre.ROMANCE),
            /*21*/new Book("Drácula", "Bram Stoker", 2009,"Publicações Europa-América", "9789727312450", BookGenre.HORROR),
            /*22*/new Book("Drácula", "Bram Stoker", 2014,"Edições ASA", "9789892326313", BookGenre.HORROR),
            /*23*/new Book("Frankenstein", "Mary Shelley", 2022,"Saída de Emergência", "9789897734427", BookGenre.HORROR),
            /*24*/new Book("Steve Jobs", "Walter Isaacson", 2011,"Bnomics", "9789896721213", BookGenre.BIOGRAPHY),
            /*25*/new Book("Steve Jobs", "Walter Isaacson", 2021,"Lua de Papel", "9789897844317", BookGenre.BIOGRAPHY),
            /*26*/new Book("Einstein", "Walter Isaacson", 2020,"Elsinore", "9789895640768", BookGenre.BIOGRAPHY),
            /*27*/new Book("Um Longo Caminho para a Liberdade", "Nelson Mandela", 2020,"Objectiva", "9789895495108", BookGenre.BIOGRAPHY),
            /*28*/new Book("Sapiens — História Breve da Humanidade", "Yuval Noah Harari", 2020,"Elsinore", "9789895640188", BookGenre.HISTORY),
            /*29*/new Book("História de Portugal","Rui Ramos, Bernardo Vasconcelos e Sousa e Nuno Gonçalo Monteiro", 2012,"A Esfera dos Livros", "9789896263669", BookGenre.HISTORY),
            /*30*/new Book("SPQR — Uma História da Roma Antiga", "Mary Beard", 2016,"Bertrand Editora", "9789722532945", BookGenre.HISTORY),
            /*31*/new Book("SPQR — Uma História da Roma Antiga", "Mary Beard", 2025,"Crítica", "9789899103412", BookGenre.HISTORY),
            /*32*/new Book("Mensagem", "Fernando Pessoa", 2010,"Porto Editora", "9789720049759", BookGenre.POETRY),
            /*33*/new Book("Livro Sexto", "Sophia de Mello Breyner Andresen", 2003,"Editorial Caminho", "9789722115919", BookGenre.POETRY),
            /*34*/new Book("Livro Sexto", "Sophia de Mello Breyner Andresen", 2014,"Assírio & Alvim", "9789723717839", BookGenre.POETRY),
            /*35*/new Book("Os Lusíadas", "Luís de Camões", 2025,"Imprensa Nacional-Casa da Moeda", "9789722732758", BookGenre.POETRY),
            /*36*/new Book("O Monstro das Cores", "Anna Llenas", 2025,"Nuvem de Letras", "9789895836789", BookGenre.CHILDREN),
            /*37*/new Book("A Fada Oriana", "Sophia de Mello Breyner Andresen", 2012,"Porto Editora", "9789720726223", BookGenre.CHILDREN),
            /*38*/new Book("O Principezinho", "Antoine de Saint-Exupéry", 2013,"Editorial Presença", "9789722350723", BookGenre.CHILDREN),
            /*39*/new Book("O Principezinho", "Antoine de Saint-Exupéry", 2017,"Porto Editora", "9789720000033", BookGenre.CHILDREN)
    };
    private Library library;

    @BeforeEach
    void setUp() {
        library = new Library();
    }

    @Test
    void exportCatalogToFile() {
        // Retire o teste ao livro correspondente à entrada 29 se implementa a versão base especificada no método toString de Book.
        library.addBook(books[0], 5);
        library.addBook(books[1], 3);
        library.addBook(books[29], 2);
        assertDoesNotThrow(() -> LibraryIO.exportCatalogToFile(library, "test_catalog_file.txt"));
        // A ordem dos livros no catálogo pode não ser a mesma da inserção, por isso, verifica se todas as linhas esperadas estão presentes
        List<String> expectedLines = Arrays.asList(books[0].toString() + ",5", books[1].toString() + ",3", books[29].toString() + ",2");
        List<String> actualLines = assertDoesNotThrow( () -> Files.readAllLines(java.nio.file.Paths.get("test_catalog_file.txt")));
        for (String line : expectedLines) {
            assertTrue(actualLines.remove(line));
        }
        assertEquals(0, actualLines.size());
        deleteFile("test_catalog_file.txt");
    }

    @Test
    void exportCatalogToCSV() {
        // Retire o teste ao livro correspondente à entrada 29 se implementa a versão base especificada no método toString de Book.
        library.addBook(books[0], 1);
        library.addBook(books[1], 2);
        library.addBook(books[2], 3);
        library.addBook(books[10], 4);
        library.addBook(books[11], 5);
        library.addBook(books[13], 1);
        library.addBook(books[29], 2);
        assertDoesNotThrow( () -> LibraryIO.exportCatalogToCSV(library, "test_catalog_csv.csv") );
        // A ordem dos livros no catálogo pode não ser a mesma da inserção, por isso, verifica se todas as linhas esperadas estão presentes
        List<String> expectedLines = List.of(
                "title,author,year,editor,isbn,genre,quantity",
                "Ensaio sobre a Cegueira,José Saramago,2021,Porto Editora,9789720039903,FICTION,1",
                "Ensaio sobre a Cegueira,José Saramago,2026,Porto Editora,9789720056566,FICTION,2",
                "Memorial do Convento,José Saramago,2014,Porto Editora,9789720046710,FICTION,3",
                "O Código da Vinci,Dan Brown,2025,Planeta,9789895870707,FICTION,4",
                "Anjos e Demónios,Dan Brown,2013,11 X 17,9789722526753,FICTION,5",
                "Inferno,Dan Brown,2016,11 X 17,9789722532594,FICTION,1",
                "História de Portugal,\"Rui Ramos, Bernardo Vasconcelos e Sousa e Nuno Gonçalo Monteiro\",2012,A Esfera dos Livros,9789896263669,HISTORY,2"
        );
        List<String> actualLines = assertDoesNotThrow( () -> Files.readAllLines(java.nio.file.Paths.get("test_catalog_csv.csv")));
        assertEquals(expectedLines.getFirst(), actualLines.removeFirst());
        for (int i = 1; i < expectedLines.size(); i++) {
            assertTrue(actualLines.remove(expectedLines.get(i)));
        }
        assertEquals(0, actualLines.size());
        deleteFile("test_catalog_csv.csv");
    }

    private void createFile(String filename, String... lines) {
        try (BufferedWriter writer = Files.newBufferedWriter(java.nio.file.Paths.get(filename))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            fail("Failed to create test file: " + e.getMessage());
        }
    }
    private void deleteFile(String filename) {
        File file = new File(filename);
        if (file.exists()) {
            assertTrue(file.delete(), "Failed to delete test file: " + filename);
        }
    }
    @Test
    void importCatalogFromFileWithErrors() {
        createFile("test_catalog_with_errors.txt",
                "Invalid line format",  /* Invalid catalog entry format */
                books[0].toString() + ",5",
                books[1].toString() + ",-1", /* Invalid catalog entry format */
                books[2].toString() + ",abc", /* Invalid catalog entry format */
                books[3].toString() + ",abc,2" /* Invalid book format  */
        );
        LibraryIO.ImportResult res = assertDoesNotThrow( () -> LibraryIO.importCatalogFromFile(library, "test_catalog_with_errors.txt") );
        assertEquals(1, res.importedEntries());
        assertEquals(5, res.importedCopies());
        assertEquals(4, res.errors().size());
        assertEquals(1, res.errors().get(0).lineNumber());
        assertEquals("Invalid catalog entry format", res.errors().get(0).errorMessage());
        assertEquals(3, res.errors().get(1).lineNumber());
        assertEquals("Invalid catalog entry format", res.errors().get(1).errorMessage());
        assertEquals(4, res.errors().get(2).lineNumber());
        assertEquals("Invalid catalog entry format", res.errors().get(2).errorMessage());
        assertEquals(5, res.errors().get(3).lineNumber());
        assertEquals("Invalid book format", res.errors().get(3).errorMessage());
        deleteFile("test_catalog_with_errors.txt");
    }
    @Test
    void importCatalogFromFile() {
        createFile("test_catalog_file.txt",
                books[0].toString() + ",5",
                books[1].toString() + ",3"
        );
        assertThrows(IOException.class, () -> LibraryIO.importCatalogFromFile(library, "nonexistent_file.txt"));
        LibraryIO.ImportResult res = assertDoesNotThrow( () -> LibraryIO.importCatalogFromFile(library, "test_catalog_file.txt") );
        assertEquals(2, res.importedEntries());
        assertEquals(8, res.importedCopies());
        assertEquals(0, res.errors().size());
        assertEquals(5, library.getBookQuantity(books[0].isbn()));
        assertEquals(3, library.getBookQuantity(books[1].isbn()));
        res = assertDoesNotThrow( () -> LibraryIO.importCatalogFromFile(library, "test_catalog_file.txt") );
        assertEquals(2, res.importedEntries());
        assertEquals(8, res.importedCopies());
        assertEquals(0, res.errors().size());
        assertEquals(10, library.getBookQuantity(books[0].isbn()));
        assertEquals(6, library.getBookQuantity(books[1].isbn()));
        deleteFile("test_catalog_file.txt");
    }

    /*
        Valida se o ficheiro test_titles_by_genre.txt tem os títulos dos livros agrupados por género e, dentro de cada
        género, se estão agrupados por ordem alfabética, ignorando minúsculas de maiúsculas.
        A implementação do teste deve considerar que o género dos livros podem aparecer no ficheiro por qualquer ordem.
     */
    @Test
    void exportTitlesByGenre() {
        library.addAllBooks(books[0], books[17], books[34], books[1], books[2], books[15], books[16], books[35], books[36]);
        assertDoesNotThrow( () -> LibraryIO.exportTitlesByGenre(library, "test_titles_by_genre.txt") );
        List<String> lines = assertDoesNotThrow( () -> Files.readAllLines(java.nio.file.Paths.get("test_titles_by_genre.txt")));
// 7 títulos distintos: os repetidos (Ensaio sobre a Cegueira, Cosmos) só aparecem uma vez por género
        assertEquals(7, lines.size());
        Map<String, List<String>> titlesByGenre = new HashMap<>();
        String previousGenre = null;
        for (String line : lines) {
            int comma = line.indexOf(',');      // o nome do género não tem vírgulas
            assertTrue(comma > 0, "Invalid line: " + line);
            String genre = line.substring(0, comma);
            String title = line.substring(comma + 1);
            // Ao mudar de género, esse género não pode já ter aparecido antes (as linhas de cada género são contíguas)
            if (!genre.equals(previousGenre))
                assertFalse(titlesByGenre.containsKey(genre), "Genre not grouped: " + genre);
            titlesByGenre.computeIfAbsent(genre, _ -> new ArrayList<>()).add(title);
            previousGenre = genre;
        }
// O género pode aparecer por qualquer ordem (Map.equals ignora a ordem das chaves),
// mas, dentro de cada género, os títulos têm de estar por ordem alfabética (List.equals respeita a ordem).
        assertEquals(Map.of(
                "FICTION", List.of("Ensaio sobre a Cegueira", "Memorial do Convento"),
                "SCIENCE", List.of("Cosmos", "O Gene Egoísta"),
                "POETRY", List.of("Livro Sexto", "Os Lusíadas"),
                "CHILDREN", List.of("O Monstro das Cores")
        ), titlesByGenre);
        deleteFile("test_titles_by_genre.txt");
    }

    @Test
    void exportTitlesByAuthor() {
        // Retire o teste ao livro correspondente à entrada 29 se implementa a versão base especificada no método toString de Book.
        library.addAllBooks(books[0], books[1], books[2], books[15], books[16], books[17], books[34], books[35], books[36], books[29]);
        assertDoesNotThrow( () -> LibraryIO.exportTitlesByAuthor(library, "test_titles_by_author.csv") );
        List<String> expectedLines = List.of(
                "author,title",
                "Anna Llenas,O Monstro das Cores",
                "Carl Sagan,Cosmos",
                "José Saramago,Ensaio sobre a Cegueira",
                "José Saramago,Memorial do Convento",
                "Luís de Camões,Os Lusíadas",
                "Richard Dawkins,O Gene Egoísta",
                "\"Rui Ramos, Bernardo Vasconcelos e Sousa e Nuno Gonçalo Monteiro\",História de Portugal",
                "Sophia de Mello Breyner Andresen,Livro Sexto"
        );
        List<String> actualLines = assertDoesNotThrow( () -> Files.readAllLines(java.nio.file.Paths.get("test_titles_by_author.csv")));
        assertEquals(expectedLines, actualLines);
        deleteFile("test_titles_by_author.csv");
    }
}
