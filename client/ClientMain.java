package client;

import client.handlers.Console;
import client.handlers.MovieAsker;
import client.network.TCPClient;
import common.interaction.Request;
import common.interaction.Response;
import java.util.Scanner;

public class ClientMain {

    private static final String PASSWORD_REGEX = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        MovieAsker movieAsker = new MovieAsker(scanner);
        TCPClient networkClient = new TCPClient("localhost", 9912);
        Console console = new Console(movieAsker);
        if (!authenticateUser(scanner, movieAsker, networkClient, console)) {
            System.out.println("Не удалось пройти аутентификацию. Завершение работы.");
            return;
        }
        System.out.println("\nАвторизация успешна! Введите 'help' для списка команд.");
        runCommandLoop(scanner, movieAsker, networkClient, console);
    }

    private static boolean authenticateUser(Scanner scanner, MovieAsker movieAsker, TCPClient networkClient, Console console) {
        String login = null;
        String password = null;

        while (true) {
            System.out.println("\nВыберите действие:");
            System.out.println("1 - Войти в существующий аккаунт");
            System.out.println("2 - Зарегистрировать новый аккаунт");
            System.out.print("> ");

            if (!scanner.hasNextLine()) {
                System.out.println("\nВвод прерван.");
                resetScanner(scanner, movieAsker);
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
                resetScanner(scanner, movieAsker);
                continue;
            }
            login = scanner.nextLine().trim();

            System.out.print("Введите пароль: ");
            if (!scanner.hasNextLine()) {
                System.out.println("\nВвод прерван.");
                resetScanner(scanner, movieAsker);
                continue;
            }
            password = scanner.nextLine().trim();

            if (login.isEmpty() || password.isEmpty()) {
                System.out.println("Логин и пароль не могут быть пустыми!");
                continue;
            }
            if (choice.equals("2") && !password.matches(PASSWORD_REGEX)) {
                System.out.println("Ошибка: Пароль должен содержать минимум 8 символов, заглавную букву, цифру и спец. символ.");
                continue;
            }
            String commandName = choice.equals("1") ? "login" : "register";
            Request authRequest = new Request(commandName, login, password);
            Response authResponse = networkClient.sendRequest(authRequest);
            if (authResponse != null && authResponse.isSuccess()) {
                System.out.println(authResponse.getMessage());
                console.setCredentials(login, password);
                return true;
            } else if (authResponse != null) {
                System.out.println(authResponse.getMessage());
            }
        }
    }

    private static void resetScanner(Scanner scanner, MovieAsker movieAsker) {
        scanner = new Scanner(System.in);
        movieAsker.setScanner(scanner);
    }
    private static void runCommandLoop(Scanner scanner, MovieAsker movieAsker, TCPClient networkClient, Console console) {
        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                System.out.println("\nВвод прерван. Для завершения работы используйте команду 'exit'.");
                resetScanner(scanner, movieAsker);
                try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                continue;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;

            try {
                if (line.startsWith("execute_script")) {
                    handleExecuteScript(line, console, networkClient);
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

    private static void handleExecuteScript(String line, Console console, TCPClient networkClient) {
        String[] parts = line.split("\\s+");
        if (parts.length > 1) {
            console.runScript(parts[1], networkClient);
        } else {
            System.out.println("Введите имя файла");
        }
    }
}