package trab2.grupo1;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {
    @Test
    void testToString() {
        Book book1 = new Book("Ensaio sobre a Cegueira", "José Saramago", 2021,"Porto Editora", "9789720039903", BookGenre.FICTION);
        assertEquals("Book:{title: Ensaio sobre a Cegueira, author: José Saramago, year: 2021, editor: Porto Editora, isbn: 9789720039903, genre: FICTION}", book1.toString());
        // Retire o próximo teste se implementa a versão base especificada no método toString de Book.
        Book book2 = new Book("História de Portugal", "Rui Ramos, Bernardo Vasconcelos e Sousa e Nuno Gonçalo Monteiro", 2012, "A Esfera dos Livros", "9789896263669", BookGenre.HISTORY);
        assertEquals("Book:{title: História de Portugal, author: \"Rui Ramos, Bernardo Vasconcelos e Sousa e Nuno Gonçalo Monteiro\", year: 2012, editor: A Esfera dos Livros, isbn: 9789896263669, genre: HISTORY}", book2.toString());
    }

    @Test
    void parse() {
        Book book1 = assertDoesNotThrow( () -> Book.parse("Book:{title: O Principezinho, author: Antoine de Saint-Exupéry, year: 2017, editor: Porto Editora, isbn: 9789720000033, genre: CHILDREN}" ));
        assertEquals("O Principezinho", book1.title());
        assertEquals("Antoine de Saint-Exupéry", book1.author());
        assertEquals(2017, book1.year());
        assertEquals("Porto Editora", book1.editor());
        assertEquals("9789720000033", book1.isbn());
        assertEquals(BookGenre.CHILDREN, book1.genre());
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> Book.parse("Book:{Title: O Principezinho, AuthoR: Antoine de Saint-Exupéry, year: 2017, editor: Porto Editora, ISBN: 9789720000033, genre: CHILDREN}" ));
        assertEquals("Invalid book format", ex1.getMessage());
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> Book.parse("Book:{title: O Principezinho, author: Antoine de Saint-Exupéry, year: 2017, editor: Porto Editora, isbn: 9789720000033}"));
        assertEquals("Invalid book format", ex2.getMessage());
        IllegalArgumentException ex3 = assertThrows(IllegalArgumentException.class, () -> Book.parse("Book:[title: O Principezinho, author: Antoine de Saint-Exupéry, year: 2017, editor: Porto Editora, isbn: 9789720000033, genre: CHILDREN}"));
        assertEquals("Invalid book format", ex3.getMessage());
        IllegalArgumentException ex4 = assertThrows(IllegalArgumentException.class, () -> Book.parse("Book:{title: O Principezinho, author: Antoine de Saint-Exupéry, year: 2017, editor: Porto Editora, isbn: 9789720000033, genre: CHILDREN]"));
        assertEquals("Invalid book format", ex4.getMessage());
        IllegalArgumentException ex5 = assertThrows(IllegalArgumentException.class, () -> Book.parse("{title: O Principezinho, author: Antoine de Saint-Exupéry, year: 2017, editor: Porto Editora, isbn: 9789720000033, genre: CHILDREN}"));
        assertEquals("Invalid book format", ex5.getMessage());
        IllegalArgumentException ex6 = assertThrows(IllegalArgumentException.class, () -> Book.parse("Book:{titles: O Principezinho, author: Antoine de Saint-Exupéry, year: 2017, editor: Porto Editora, isbn: 9789720000033, genre: CHILDREN}"));
        assertEquals("Invalid book format", ex6.getMessage());
        IllegalArgumentException ex7 = assertThrows(IllegalArgumentException.class, () -> Book.parse("Book:{title: O Principezinho, author: Antoine de Saint-Exupéry, year: 2017, editor: Porto Editora, isbn: 9789720000033, genre: CHILDREN}+"));
        assertEquals("Invalid book format", ex7.getMessage());
        IllegalArgumentException ex8 = assertThrows(IllegalArgumentException.class, () -> Book.parse("Book:{title: O Principezinho, author: Antoine de Saint-Exupéry, year: 2017, editor: Porto Editora, isbn: 9789720000033, genre: UNKNOWN}"));
        assertEquals("Invalid book format", ex8.getMessage());
        IllegalArgumentException ex9 = assertThrows(IllegalArgumentException.class, () -> Book.parse("Book:{title: O Principezinho, author: Antoine de Saint-Exupéry, year: NO_INT, editor: Porto Editora, isbn: 9789720000033, genre: CHILDREN}"));
        assertEquals("Invalid book format", ex9.getMessage());
        IllegalArgumentException ex10 = assertThrows(IllegalArgumentException.class, () -> Book.parse("Book:{title:"));
        assertEquals("Invalid book format", ex10.getMessage());
        IllegalArgumentException ex11 = assertThrows(IllegalArgumentException.class, () -> Book.parse("Book:{title: ,"));
        assertEquals("Invalid book format", ex11.getMessage());
        // Retire o próximo teste se implementa a versão base especificada no método toString de Book.
        Book book2 = assertDoesNotThrow( () -> Book.parse("Book:{title: História de Portugal, author: \"Rui Ramos, Bernardo Vasconcelos e Sousa e Nuno Gonçalo Monteiro\", year: 2012, editor: A Esfera dos Livros, isbn: 9789896263669, genre: HISTORY}"));
        assertEquals("História de Portugal", book2.title());
        assertEquals("Rui Ramos, Bernardo Vasconcelos e Sousa e Nuno Gonçalo Monteiro", book2.author());
        assertEquals(2012, book2.year());
        assertEquals("A Esfera dos Livros", book2.editor());
        assertEquals("9789896263669", book2.isbn());
        assertEquals(BookGenre.HISTORY, book2.genre());
    }
}