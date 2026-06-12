package client.handlers;

import common.collection.Movie;
import common.interaction.Request;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Console {
    private final List<String> history = new ArrayList<>();
    private final MovieAsker movieAsker;
    private final Set<String> activeScripts = new HashSet<>();
    
    // Сохраняем сессию
    private String login;
    private String password;

    public Console(MovieAsker movieAsker) {
        this.movieAsker = movieAsker;
    }

    public void setCredentials(String login, String password) {
        this.login = login;
        this.password = password;
    }

    public Request handle(String line, client.network.TCPClient networkClient) {
        if (line.trim().isEmpty()) return null;
        String[] tokens = line.trim().split("\\s+");
        String commandName = tokens[0].toLowerCase();
        String arg = tokens.length > 1 ? tokens[1] : null;

        switch (commandName) {
            case "help":
            case "info":
            case "show":  
            case "clear":
            case "history":
            case "average_of_budget":
            case "group_counting_by_operator":
                // ВАЖНО: передаем логин и пароль в запрос!
                return new Request(commandName, arg, login, password);
            case "insert":
            case "update":
            case "replace_if_greater":
            case "replace_if_lowe": 
                if (arg == null) {
                    System.out.println("Введите ID вместе с командой");
                    return null;
                }
                try {
                    Long.parseLong(arg);
                } catch (NumberFormatException e) {
                    System.out.println("Ключ должен быть целым числом");
                    return null;
                }
                // Pre-check запрос
                common.interaction.Response checkResponse = networkClient.sendRequest(new Request(commandName, arg, login, password));
                if (!checkResponse.isSuccess()) {
                    System.out.println(checkResponse.getMessage());
                    return null; 
                }
                Movie movie = movieAsker.ask();
                if (movie == null) {
                    System.out.println("Ввод данных отменен.");
                    return null;
                }
                return new Request(commandName, arg, movie, login, password);
            case "remove_key":
            case "filter_by_oscars_count": // <--- ДОБАВЛЕНА КОМАНДА
                if (arg == null) {
                    System.out.println("Введите значение (аргумент) вместе с командой");
                    return null;
                }
                return new Request(commandName, arg, login, password);
            case "exit":
                System.out.println("Завершение работы");
                System.exit(0);
                return null;
            case "execute_script":
                return null; 
            default:
                System.out.println("Неизвестная команда '" + commandName + "'. Введите 'help'.");
                return null;
        }
    }

    public void runScript(String fileName, client.network.TCPClient networkClient) {
        File file = new File(fileName);
        String absolutePath = file.getAbsolutePath();

        if (activeScripts.contains(absolutePath)) {
            System.err.println("Ошибка: обнаружена рекурсия! Файл " + fileName + " уже исполняется.");
            return;
        }
        if (!file.exists()) {
            System.err.println("Файл не найден: " + fileName);
            return;
        }

        activeScripts.add(absolutePath);
        Scanner oldScanner = movieAsker.getScanner();

        try (Scanner scriptScanner = new Scanner(file)) {
            movieAsker.setScanner(scriptScanner);
            while (scriptScanner.hasNextLine()) {
                String line = scriptScanner.nextLine().trim();
                if (line.isEmpty()) continue;
                if (line.startsWith("execute_script")) {
                    String[] parts = line.split("\\s+", 2);
                    if (parts.length > 1) {
                        runScript(parts[1], networkClient);
                    }
                } else {
                    common.interaction.Request request = handle(line, networkClient);
                    if (request != null) {
                        common.interaction.Response response = networkClient.sendRequest(request);
                        System.out.println(response.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка при выполнении скрипта " + fileName + ": " + e.getMessage());
        } finally {
            movieAsker.setScanner(oldScanner);
            activeScripts.remove(absolutePath);
        }
    }

    public List<String> getHistory() { return history; }
}