package server.commands;

import common.collection.Movie;
import common.interaction.Request;
import common.interaction.Response;
import server.CollectionHandler;
import server.DatabaseManager;

public class InsertCommand implements Command {
    private final CollectionHandler collectionHandler;

    public InsertCommand(CollectionHandler collectionHandler) {
        this.collectionHandler = collectionHandler;
    }

    @Override
    public Response execute(Request request) {
        try {
            Integer id = parseAndValidateId(request.getArgs());
            if (id == null) {
                return new Response("Не указан ключ", false);
            }
            if (isKeyExists(id)) {
                return new Response("Элемент с ключом " + id + " уже существует.", false);
            }
            if (request.getObject() == null) {
                return new Response("Ключ свободен", true);
            }
            Movie movie = prepareMovie(request, id);
            boolean dbSuccess = saveToDatabase(id, movie, request.getLogin());
            if (!dbSuccess) {
                return new Response("Ошибка базы данных: не удалось сохранить фильм.", false);
            }
            updateCollection(id, movie);
            return new Response("Элемент успешно добавлен в БД и коллекцию с ключом " + id, true);

        } catch (NumberFormatException e) {
            return new Response("Ошибка: ID должен быть целым числом.", false);
        }
    }
    private Integer parseAndValidateId(String args) {
        if (args == null) return null;
        return Integer.parseInt(args);
    }

    private boolean isKeyExists(int id) {
        return collectionHandler.getCollection().containsKey(id);
    }

    private Movie prepareMovie(Request request, int id) {
        Movie movie = (Movie) request.getObject();
        movie.setId(id);
        movie.setOwnerLogin(request.getLogin());
        return movie;
    }

    private boolean saveToDatabase(int id, Movie movie, String login) {
        return DatabaseManager.insertMovie(id, movie, login);
    }

    private void updateCollection(int id, Movie movie) {
        collectionHandler.getCollection().put(id, movie);
    }

    @Override
    public String getName() {
        return "insert";
    }

    @Override
    public String getDescription() {
        return "добавить новый элемент с заданным ключом";
    }
}