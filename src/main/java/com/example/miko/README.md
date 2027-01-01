# Library Catalog

Настольное приложение для учёта библиотечного каталога на Java Swing.

## Технологии
- Java 17+
- Java Swing
- Java NIO (CSV)
- JUnit 5
- Maven

## Функции
- Добавление книги с валидацией
- Выдача и возврат книги
- Удаление с подтверждением
- Сортировка по автору, названию, году
- Сохранение и загрузка из CSV

## Как запустить
1. `mvn clean package`
2. Запустить `LibraryCatalog.main()` из IDEA или `java -jar target/...jar`

## Как запустить тесты
`mvn test`

## Структура проекта
- `LibraryCatalog` — UI и точка входа
- `Book` — модель книги и компараторы
- `BookRepository` — загрузка/сохранение CSV
- `CsvUtils` — экранирование и парсинг CSV