package com.example.miko.MyProject;

import java.text.Collator;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Locale;

public class Book {
    private static final Collator RU = Collator.getInstance(Locale.forLanguageTag("ru"));

    final String title;
    final String author;
    final int year;
    String issuedTo;
    LocalDate issuedDate;

    Book(String title, String author, int year, String issuedTo, LocalDate issuedDate) {
        this.title = title;
        this.author = author;
        this.year = year;
        this.issuedTo = issuedTo;
        this.issuedDate = issuedDate;
    }
    boolean isIssued() {
        return issuedTo != null && !issuedTo.isEmpty();
    }
    /** Фамилия — первое слово в строке автора. */
    String surname() {
        String[] parts = author.trim().split("\\s+", 2);
        return parts.length > 0 ? parts[0] : "";
    }
    /** Имя (и отчество) — всё, что идёт после фамилии. */
    String firstName() {
        String[] parts = author.trim().split("\\s+", 2);
        return parts.length > 1 ? parts[1] : "";
    }
    private static int cmp(String a, String b) {
        return RU.compare(a == null ? "" : a, b == null ? "" : b);
    }
    /** Сортировка по фамилии, затем по имени автора, затем по названию. */
    static final Comparator<Book> BY_AUTHOR = (a, b) -> {
        int c = cmp(a.surname(), b.surname());
        if (c != 0) return c;
        c = cmp(a.firstName(), b.firstName());
        if (c != 0) return c;
        return cmp(a.title, b.title);
    };
    /** Сортировка по названию книги, затем по автору. */
    static final Comparator<Book> BY_TITLE = ( a, b) -> {
        int c = cmp(a.title, b.title);
        if (c != 0) return c;
        return cmp(a.author, b.author);
    };
    /** Сортировка по году издания, затем по названию. */
    static final Comparator<Book> BY_YEAR = (a, b) -> {
        int c = Integer.compare(a.year, b.year);
        if (c != 0) return c;
        return cmp(a.title, b.title);
    };
}
