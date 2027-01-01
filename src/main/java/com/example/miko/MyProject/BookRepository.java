package com.example.miko.MyProject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class BookRepository {

    /**
     * Файл с данными каталога (создаётся рядом с программой).
     */
    public static final Path DATA_FILE = Paths.get("books.csv");

    /**
     * Формат даты в файле: ISO (2026-12-23).
     */
    public static final DateTimeFormatter FILE_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    /**
     * Загружает книги из CSV. При ошибке чтения возвращает пустой список.
     */
    public List<Book> load() {
        List<Book> books = new ArrayList<>();
        if (!Files.exists(DATA_FILE)) {
            return books;
        }
        try {
            for (String line : Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8)) {
                if (line.trim().isEmpty()) continue;
                List<String> fields = CsvUtils.parseCsvLine(line);
                if (fields.size() < 3) continue;
                String title = fields.get(0);
                String author = fields.get(1);
                int year;
                try {
                    year = Integer.parseInt(fields.get(2).trim());
                } catch (NumberFormatException ex) {
                    continue;
                }
                String issuedTo = fields.size() > 3 ? fields.get(3) : "";
                String dateText = fields.size() > 4 ? fields.get(4).trim() : "";
                LocalDate issuedDate = null;
                if (!dateText.isEmpty()) {
                    try {
                        issuedDate = LocalDate.parse(dateText, FILE_DATE);
                    } catch (DateTimeParseException ex) {
                        issuedDate = null;
                    }
                }
                if (title.isEmpty() || author.isEmpty()) continue;
                books.add(new Book(title, author, year,
                        issuedTo.isEmpty() ? null : issuedTo, issuedDate));
            }
        } catch (IOException ex) {
            throw new RuntimeException("Не удалось прочитать файл данных " +
                    DATA_FILE.toAbsolutePath(), ex);
        }
        return books;
    }

    /**
     * Сохраняет книги в CSV.
     */
    public void save(List<Book> books) {
        List<String> lines = new ArrayList<>();
        for (Book b : books) {
            String dateText = b.issuedDate != null ? b.issuedDate.format(FILE_DATE) : "";
            lines.add(CsvUtils.escapeCsv(b.title) + ";"
                    + CsvUtils.escapeCsv(b.author) + ";"
                    + b.year + ";"
                    + CsvUtils.escapeCsv(b.issuedTo == null ? "" : b.issuedTo) + ";"
                    + dateText);

        }
        try {
            Files.write(DATA_FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new RuntimeException("Не удалось сохранить файл данных " +
                    DATA_FILE.toAbsolutePath(), ex);
        }
    }
}
