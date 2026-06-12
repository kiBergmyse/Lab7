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

            if (movie.getOwnerLogin() == null || !movie.getOwnerLogin().equals(request.getLogin())) {
                return new Response("Ошибка доступа", false);
            }

            boolean dbSuccess = DatabaseManager.removeMovie(id, request.getLogin());

            if (dbSuccess) {
                collectionHandler.getCollection().remove(id);
                return new Response("Элемент с ID " + id + " успешно удален.", true);
            } else {
                return new Response("Ошибка базы данных: не удалось удалить элемент.", false);
            }

        } catch (NumberFormatException e) {
            return new Response("Ключ должен быть целым числом.", false);
        }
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