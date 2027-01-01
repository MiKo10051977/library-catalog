package com.example.miko.MyProject;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LibraryCatalog extends JFrame {

    private final List<Book> books = new ArrayList<>();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final BookRepository repository = new BookRepository();

    private final JTextField titleField = new JTextField(20);
    private final JTextField authorField = new JTextField(16);
    private final JTextField yearField = new JTextField(5);
    private final JComboBox<String> sortBox = new JComboBox<>(new String[]{
            "По автору (фамилия, имя)",
            "По названию книги",
            "По году издания"
    });
    private final JLabel statusLabel = new JLabel();

    private Comparator<Book> comparator = Book.BY_AUTHOR;

    public LibraryCatalog() {
        super("Библиотечный каталогизатор");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 520));

        tableModel = new DefaultTableModel(
                new Object[]{"№", "Название книги", "Автор (Фамилия Имя)", "Год", "Дата выдачи", "Статус"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        table.setShowGrid(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(300);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(200);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected && row <= 0 && row < books.size()) {
                    Book b = books.get(row);
                    c.setForeground(b.isIssued() ? new Color(160, 90, 90) : t.getForeground());
                    if (b.isIssued()) {
                        c.setBackground(new Color(252, 240, 240));
                    } else {
                        c.setBackground(t.getBackground());
                    }
                }
                return c;
            }
        });
        setLayout(new BorderLayout(10, 10));
        add(createInputPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createControlPanel(), BorderLayout.SOUTH);

        try {
            books.addAll(repository.load());
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
        refreshTable();

        pack();
        setSize(Math.max(getWidth(), 1000), Math.max(getHeight(), 620));
        setLocationRelativeTo(null);
    }
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Добавление книги"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        titleField.setToolTipText("Название книги");
        authorField.setToolTipText("Автор в формате «Фамилия Имя», например: Толстой Лев");
        yearField.setToolTipText("Год издания, например: 1869");

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Название:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(titleField, gbc);

        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Автор (Фамилия Имя):"), gbc);
        gbc.gridx = 3;
        panel.add(authorField, gbc);

        gbc.gridx = 4;
        panel.add(new JLabel("Год издания:"), gbc);
        gbc.gridx = 5;
        panel.add(yearField, gbc);

        JButton addButton = new JButton("Добавить");
        addButton.setToolTipText("Добавить книгу в каталог");
        addButton.addActionListener(e -> addBook());
        gbc.gridx = 6;
        panel.add(addButton, gbc);

        titleField.addActionListener(e -> addBook());
        authorField.addActionListener(e -> addBook());
        yearField.addActionListener(e -> addBook());

        return panel;
    }
    private JPanel createControlPanel() {
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        JButton deleteButton = new JButton("Удалить");
        deleteButton.setToolTipText("Удалить выбранную книгу из каталога");
        deleteButton.addActionListener(e -> deleteBook());

        JButton issueButton = new JButton("Выдать книгу");
        issueButton.setToolTipText("Отметить выдачу выбранной книги абоненту");
        issueButton.addActionListener(e -> issueBook());

        JButton returnButton = new JButton("Вернуть книгу");
        returnButton.setToolTipText("Зарегистрировать возврат выбранной книги");
        returnButton.addActionListener(e -> returnBook());

        controls.add(deleteButton);
        controls.add(issueButton);
        controls.add(returnButton);
        controls.add(new JLabel("  Сортировка:"));
        controls.add(sortBox);

        sortBox.addActionListener(e -> {
            switch (sortBox.getSelectedIndex()) {
                case 0: comparator = Book.BY_AUTHOR; break;
                case 1: comparator = Book.BY_TITLE; break;
                default: comparator = Book.BY_YEAR; break;
            }
            refreshTable();
        });
        JPanel south = new JPanel(new BorderLayout());
        south.add(controls, BorderLayout.NORTH);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 12, 6, 12));
        south.add(statusLabel, BorderLayout.SOUTH);
        return south;
    }
    private void addBook() {
        String title = CsvUtils.clean(titleField.getText());
        String author = CsvUtils.clean(authorField.getText());
        String yearText = CsvUtils.clean(yearField.getText());

        if (title.isEmpty()) {
            showWarning("Введите название книги.");
            titleField.requestFocus();
            return;
        }
        if (author.isEmpty()) {
            showWarning("Введите автора в формате «Фамилия Имя».");
            authorField.requestFocus();
            return;
        }
        int year;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException ex) {
            showWarning("Год издания должен быть целым числом, например: 1869.");
            yearField.requestFocus();
            return;
        }
        if (year < 1 || year > 2027) {
            showWarning("Год издания должен быть в диапазоне от 1 до 2027.");
            yearField.requestFocus();
            return;
        }
        for (Book b : books) {
            if (b.title.equalsIgnoreCase(title) && b.author.equalsIgnoreCase(author) && b.year == year) {
                showWarning("Такая книга уже есть в каталоге.");
                return;
            }
        }
        books.add(new Book(title, author, year, null, null));
        save();
        refreshTable();
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        titleField.requestFocus();
        setStatus("Добавлена книга: «" + title + "» — " + author + ", " + year + " г.");
    }
    private void deleteBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showWarning("Сначала выберите книгу в таблице.");
            return;
        }
        Book b = books.get(row);
        String question = "Удалить книгу «" + b.title + "» (" + b.author + ", " + b.year + ")?";
        if (b.isIssued()) {
            question += "\n\nВнимание: книга выдана абоненту " + b.issuedTo + ".";
        }
        int answer = JOptionPane.showConfirmDialog(this, question, "Удаление книги",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;

        books.remove(row);
        save();
        refreshTable();
        setStatus("Книга «" + b.title + "» удалена из каталога.");
    }
    private void issueBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showWarning("Сначала выберите книгу в таблице.");
            return;
        }
        Book b = books.get(row);
        if (b.isIssued()) {
            showWarning("Книга «" + b.title + "» уже выдана абоненту: " + b.issuedTo + ".");
            return;
        }
        String reader = JOptionPane.showInputDialog(this,
                "Кому выдать книгу «" + b.title + "»?\nВведите фамилию и имя абонента:",
                "Выдача книги", JOptionPane.QUESTION_MESSAGE);
        if (reader == null) return;
        reader = CsvUtils.clean(reader);
        if (reader.isEmpty()) {
            showWarning("Не указан абонент — выдача отменена.");
            return;
        }
        b.issuedTo = reader;
        b.issuedDate = LocalDate.now();
        save();
        refreshTable();
        setStatus("Книга «" + b.title + "» выдана абоненту: " + reader + " " + b.issuedDate + ".");
    }
    private void returnBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showWarning("Сначала выберите книгу в таблице.");
            return;
        }
        Book b = books.get(row);
        if (!b.isIssued()) {
            showWarning("Книга «" + b.title + "» не выдавалась — возврат невозможен.");
            return;
        }
        String reader = b.issuedTo;
        b.issuedTo = null;
        b.issuedDate = null;
        save();
        refreshTable();
        setStatus("Книга «" + b.title + "» возвращена абонентом: " + reader + ".");
    }
    private void refreshTable() {
        books.sort(comparator);
        tableModel.setRowCount(0);
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                    tableModel.getRowCount() + 1,
                    b.title,
                    b.author,
                    b.year,
                    b.issuedDate != null ? b.issuedDate.toString() : "",
                    b.isIssued() ? "Выдана: " + b.issuedTo : "В наличии"
            });
        }
        table.clearSelection();
        updateStatus();
    }
    private void updateStatus() {
        long issued = books.stream().filter(Book::isIssued).count();
        statusLabel.setText(String.format("Всего книг: %d   |   в наличии: %d   |   выдано: %d   |   файл данных: %s",
                books.size(), books.size() - issued, issued, BookRepository.DATA_FILE.toAbsolutePath()));
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }
    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Сообщение", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
    private void save() {
        try {
            repository.save(books);
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new LibraryCatalog().setVisible(true));
    }
}

