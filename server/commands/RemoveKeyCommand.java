package server.commands;

import common.collection.Movie;
import common.interaction.Request;
import common.interaction.Response;
import server.CollectionHandler;
import server.DatabaseManager;

public class RemoveKeyCommand implements Command {
    private final CollectionHandler collectionHandler;

    public RemoveKeyCommand(CollectionHandler collectionHandler) {
        this.collectionHandler = collectionHandler;
    }

    @Override
    public Response execute(Request request) {
        if (request.getArgs() == null) {
            return new Response("не указан ID для удаления.", false);
        }
        try {
            int id = Integer.parseInt(request.getArgs());
            Movie movie = collectionHandler.getCollection().get(id);
            if (movie == null) {
                return new Response("Элемент с ID " + id + " не найден в коллекции.", false);
            }
            if (!isOwner(movie, request.getLogin())) {
                return new Response("Ошибка доступа", false);
            }
            boolean dbSuccess = removeFromDatabase(id, request.getLogin());
            if (!dbSuccess) {
                return new Response("Ошибка базы данных: не удалось удалить элемент.", false);
            }
            removeFromCollection(id);
            return new Response("Элемент с ID " + id + " успешно удален.", true);

        } catch (NumberFormatException e) {
            return new Response("Ключ должен быть целым числом.", false);
        }
    }

    private boolean isOwner(Movie movie, String login) {
        return movie.getOwnerLogin() != null && movie.getOwnerLogin().equals(login);
    }

    private boolean removeFromDatabase(int id, String login) {
        return DatabaseManager.removeMovie(id, login);
    }

    private void removeFromCollection(int id) {
        collectionHandler.getCollection().remove(id);
    }

    @Override
    public String getName() {
        return "remove_key";
    }

    @Override
    public String getDescription() {
        return "удалить элемент из коллекции по его ключу";
    }
}