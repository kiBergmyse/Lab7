package client;

import client.handlers.Console;
import client.handlers.MovieAsker;
import client.network.TCPClient;
import common.interaction.Request;
import common.interaction.Response;
import java.util.Scanner;

public class ClientMain {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 9912;

        Scanner scanner = new Scanner(System.in);
        MovieAsker movieAsker = new MovieAsker(scanner);
        TCPClient networkClient = new TCPClient(host, port);
        Console console = new Console(movieAsker);

        System.out.println("=== Добро пожаловать в менеджер фильмов ===");

        String login = null;
        String password = null;
        boolean authenticated = false;
        
        // Регулярное выражение: минимум 8 символов, 1 заглавная, 1 цифра, 1 спецсимвол
        String passwordRegex = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$";
        
        while (!authenticated) {
            System.out.println("\nВыберите действие:");
            System.out.println("1 - Войти в существующий аккаунт");
            System.out.println("2 - Зарегистрировать новый аккаунт");
            System.out.print("> ");
            
            if (!scanner.hasNextLine()) {
                System.out.println("\nВвод прерван.");
                scanner = new Scanner(System.in);
                movieAsker.setScanner(scanner);
                continue;
            }
            
            String choice = scanner.nextLine().trim();
            if (!choice.equals("1") && !choice.equals("2")) {
                System.out.println("Пожалуйста, введите 1 или 2.");
                continue;
            }

            System.out.print("Введите логин: ");
            if (!scanner.hasNextLine()) {
                System.out.println("\nВвод прерван.");
                scanner = new Scanner(System.in);
                movieAsker.setScanner(scanner);
                continue;
            }
            login = scanner.nextLine().trim();
            
            System.out.print("Введите пароль: ");
            if (!scanner.hasNextLine()) {
                System.out.println("\nВвод прерван.");
                scanner = new Scanner(System.in);
                movieAsker.setScanner(scanner);
                continue;
            }
            password = scanner.nextLine().trim();

            if (login.isEmpty() || password.isEmpty()) {
                System.out.println("Логин и пароль не могут быть пустыми!");
                continue;
            }

            // Проверка сложности пароля при регистрации
            if (choice.equals("2") && !password.matches(passwordRegex)) {
                System.out.println("Ошибка: Пароль должен содержать минимум 8 символов, заглавную букву, цифру и спец. символ.");
                continue;
            }

            String commandName = choice.equals("1") ? "login" : "register";
            Request authRequest = new Request(commandName, login, password);
            Response authResponse = networkClient.sendRequest(authRequest);

            if (authResponse != null) {
                System.out.println(authResponse.getMessage());
                if (authResponse.isSuccess()) {
                    authenticated = true;
                    console.setCredentials(login, password);
                }
            }
        }

        System.out.println("\nАвторизация успешна! Введите 'help' для списка команд.");

        while (true) {
            System.out.print("> ");
            
            if (!scanner.hasNextLine()) {
                System.out.println("\nВвод прерван. Для завершения работы используйте команду 'exit'.");
                scanner = new Scanner(System.in);
                movieAsker.setScanner(scanner);
                try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                continue;
            }
            
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;
            
            try {
                if (line.startsWith("execute_script")) {
                    String[] parts = line.split("\\s+");
                    if (parts.length > 1) {
                        console.runScript(parts[1], networkClient);
                    } else {
                        System.out.println("Введите имя файла");
                    }
                    continue;
                }
                
                Request request = console.handle(line, networkClient);
                if (request != null) {
                    Response response = networkClient.sendRequest(request);
                    if (response != null) {
                        System.out.println(response.getMessage());
                    }
                }
            } catch (Exception e) {
                System.err.println("Произошла системная ошибка при обработке: " + e.getMessage());
            }
        }
    }
}