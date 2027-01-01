package com.example.miko.MyProject;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvUtilsTest {

    @Test
    void parseSimpleLine() {
        List<String> fields = CsvUtils.parseCsvLine("a;b;c");
        assertEquals(List.of("a", "b", "c"), fields);
    }

    @Test
    void parseLineWithQuotedSemicolon() {
        List<String> fields = CsvUtils.parseCsvLine("\"a;b\";c");
        assertEquals(List.of("a;b", "c"), fields);
    }

    @Test
    void parseLineWithEscapedQuotes() {
        List<String> fields = CsvUtils.parseCsvLine("\"a\"\"b\";c");
        assertEquals(List.of("a\"b", "c"), fields);
    }

    @Test
    void parseEmptyLine() {
        List<String> fields = CsvUtils.parseCsvLine("");
        assertEquals(List.of(""), fields);
    }

    @Test
    void escapeSemicolon() {
        assertEquals("\"a;b\"", CsvUtils.escapeCsv("a;b"));
    }

    @Test
    void escapeQuote() {
        assertEquals("\"a\"\"b\"", CsvUtils.escapeCsv("a\"b"));
    }

    @Test
    void escapePlainValue() {
        assertEquals("abc", CsvUtils.escapeCsv("abc"));
    }

    @Test
    void escapeNull() {
        assertEquals("", CsvUtils.escapeCsv(null));
    }

    @Test
    void bookIsIssued() {
        Book inStock = new Book("T", "A", 2000, null, null);
        Book issued = new Book("T", "A", 2000, "Иванов", null);
        assertFalse(inStock.isIssued());
        assertTrue(issued.isIssued());
    }

    @Test
    void sortByAuthor() {
        Book a = new Book("T1", "Толстой Лев", 1869, null, null);
        Book b = new Book("T2", "Пушкин Александр", 1833, null, null);
        Book c = new Book("T3", "Толстой Алексей", 1920, null, null);

        List<Book> list = new java.util.ArrayList<>(List.of(a, b, c));
        list.sort(Book.BY_AUTHOR);

        assertEquals("Пушкин Александр", list.get(0).author);
        assertEquals("Толстой Алексей", list.get(1).author);
        assertEquals("Толстой Лев", list.get(2).author);
    }

    @Test
    void sortByYear() {
        Book a = new Book("T1", "A", 2000, null, null);
        Book b = new Book("T2", "B", 1990, null, null);
        Book c = new Book("T3", "C", 2010, null, null);

        List<Book> list = new java.util.ArrayList<>(List.of(a, b, c));
        list.sort(Book.BY_YEAR);

        assertEquals(1990, list.get(0).year);
        assertEquals(2000, list.get(1).year);
        assertEquals(2010, list.get(2).year);
    }
}
