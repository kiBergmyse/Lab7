package client.handlers;

import common.collection.*;
import java.util.Arrays;
import java.util.Scanner;

/**
 * Класс, отвечающий за создание объектов для колекции.
 */

public class MovieAsker {
    /** Источник ввода данных (консоль или файл) */
    private Scanner scanner;

    /**
     * Конструктор
     * @param scanner Объект типа Scanner, из которого будет производиться чтение.
     */
    public MovieAsker(Scanner scanner) {
        this.scanner = scanner;
    }

    public Movie ask() {
        try {
        return new Movie(
            0L, 
            askMovieName(),
            askCoordinates(),
            java.time.LocalDateTime.now(),
            askOscarsCount(),
            askBudget(),
            askTagline(),
            askGenre(),
            askOperator()
        );
        } catch (AbortException e) {
        System.out.println("Создание объекта отменено.");
        return null;
        } catch (Exception e) {
            System.out.println("Возникла ошибка при создании объекта");
            return null;
        }
    }

    /**
     * Запрашивает название фильма, не допускает пустых строк
     * @return Название фильма типа String
     */
    public String askMovieName() throws AbortException {
        while (true) {
            System.out.println("Введите название фильма:");
            if (!scanner.hasNextLine()) throw new AbortException("Ввод прерван");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) return name;
            System.out.println("У фильма должно быть название");
            
        }
    }

    /**
     * Запрашивает имя оператора, не допускает пустых строк
     * @return Имя оператора типа String
     */
    public String askOpName() throws AbortException{
        while (true) {
            System.out.println("Введите имя оператора");
            if (!scanner.hasNextLine()) throw new AbortException("Прервано");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) return name;
            System.out.println("У оператора должно быть имя");
            
        }
    }

    public Scanner getScanner() {
        return this.scanner;
    }

    /**
     * Устанавливает новый объект сканера, нужен для корректной работы скритпа.
     * @param scanner Новый scanner
     */
    public void setScanner(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Запрашивает слоган фильма.
     * @return Строка со слоганом или null, если ввод пустой.
     */
    public String askTagline() throws AbortException {
        System.out.println("Слоган фильма:");
        if (!scanner.hasNextLine()) throw new AbortException("Прервано");

        String tagline = scanner.nextLine().trim();
        return tagline.isEmpty() ? null : tagline;
    }


    /**
     * Запрашивает количество оскаров (оскаров должно быть больше нуля). 
     * @return Количество оскаров (long).
     */
    public long askOscarsCount() throws AbortException {
        while (true) {
            System.out.println("Количество оскаров:");
            if (!scanner.hasNextLine()) throw new AbortException("Прервано");
            try {
                long count = Long.parseLong(scanner.nextLine().trim());
                if (count > 0) return count;
                System.out.println("Оскаров должно быть больше 0");
            } catch (NumberFormatException e) {
                System.out.println("Оскаров должно быть целое число");
            }
        }
    }

    /**
     * Запрашивает бюджет фильма (число должно быть > 0 и float).
     * @return Бюджет фильма (float).
     */
    public float askBudget() throws AbortException {
        while (true) {
            System.out.println("Введите бюджет фильма:");
            if (!scanner.hasNextLine()) throw new AbortException("Прервано");
            String line = scanner.nextLine().trim();
            try {
                float budget = Float.parseFloat(line);
                if (budget > 0) return budget;
            } catch (NumberFormatException e) {
                System.out.println("Ошибка формата.");
            }
        }
    }

    /**
     * Запрашивает координаты X и Y (Y должен быть больше -245).
     * @return Объект {@link Coordinates}.
     */
    public Coordinates askCoordinates() throws AbortException {
        System.out.println("Координаты:");
        long x;
        while (true) {
            System.out.println("Введите X");
            if (!scanner.hasNextLine()) throw new AbortException("Прервано");
            try {
                x = Long.parseLong(scanner.nextLine().trim());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число");
            }
        }

        Float y;
        while (true) {
            System.out.println("Введите Y:");
            if (!scanner.hasNextLine()) throw new AbortException("Прервано");
            try {
                y = Float.parseFloat(scanner.nextLine().trim());
                if (y > -245) break;
                System.out.println("Y должен быть больше -245.");
            } catch (NumberFormatException e) {
                System.out.println("Введите число");
            }
        }
        return new Coordinates(x, y);
    }

    /**
     * Запрашивает жанр фильма из {@link MovieGenre}.
     * @return Значение перечисления {@link MovieGenre}.
     */
    public MovieGenre askGenre() throws AbortException {
        while (true) {
            System.out.println("Выберите жанр из списка или нажмите enter: " + Arrays.toString(MovieGenre.values()));
            if (!scanner.hasNextLine()) throw new AbortException("Прервано");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.isEmpty()) return null;
            try {
                return MovieGenre.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Такого жанра нет в списке.");
            }
        }
    }

    /**
     * Создание объекта оператора, опрашивает имя, цвет глаз и страну.
     * @return Объект {@link Person}.
     */
    public Person askOperator() throws AbortException {
        System.out.println("Ввод данных оператора:");
        String name = askOpName();
        java.time.LocalDate birthday = askBirthday(); // Новое
        System.out.println("Выберите цвет глаз или нажмите enter: " + Arrays.toString(Color.values()));
        Color eyeColor = askColor();
        System.out.println("Выберите цвет волос или нажмите enter: " + Arrays.toString(Color.values()));
        Color hairColor = askColor(); // Новое

        System.out.println("Выберите страну: " + Arrays.toString(Country.values()));
        Country nationality = askCountry();

        return new Person(name, birthday, eyeColor, hairColor, nationality);
    }

    /**
     * Метод для чтения цвета глаз.
     * @return Значение {@link Color}.
     */
    private Color askColor() throws AbortException {
        while (true) {
            if (!scanner.hasNextLine()) throw new AbortException("Прервано");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.isEmpty()) return null;
            try { return Color.valueOf(input); } 
            catch (IllegalArgumentException e) { System.out.println("Выберите цвет из списка или нажмите enter:."); }
        }
    }

    /**
     * Метод для чтения страны проживания.
     * @return Значение {@link Country}.
     */
    private Country askCountry() throws AbortException {
        while (true) {
            if (!scanner.hasNextLine()) throw new AbortException("Прервано");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.isEmpty()) return null;
            try { return Country.valueOf(input); } 
            catch (IllegalArgumentException e) { System.out.println("Выберите страну из списка или нажмите enter:."); }
        }
    }

    public java.time.LocalDate askBirthday() throws AbortException {
        while (true) {
            try {
                System.out.println("Введите дату рождения (ГГГГ-ММ-ДД):");
                if (!scanner.hasNextLine()) throw new AbortException("Прервано");
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) return null;
                java.time.LocalDate birthday = java.time.LocalDate.parse(input);
                if (birthday.isBefore(java.time.LocalDate.now())) {
                    return birthday;
                } else {
                    System.out.println("Дата рождения не может быть в будущем или сегодня");
                }
            } catch (java.time.format.DateTimeParseException e) {
                System.out.println("Ошибка: формат даты должен быть ГГГГ-ММ-ДД (например, 2000-01-01)");
            }
        }
    }
}
