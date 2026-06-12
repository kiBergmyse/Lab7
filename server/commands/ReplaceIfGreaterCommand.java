package server.commands;

import common.collection.Movie;
import common.interaction.Request;
import common.interaction.Response;
import server.CollectionHandler;
import server.DatabaseManager;

public class ReplaceIfGreaterCommand implements Command {
    private final CollectionHandler collectionHandler;

    public ReplaceIfGreaterCommand(CollectionHandler collectionHandler) {
        this.collectionHandler = collectionHandler;
    }

    @Override
    public Response execute(Request request) {
        try {
            if (request.getArgs() == null) {
                return new Response("Ошибка: не указан ID.", false);
            }
            int id = Integer.parseInt(request.getArgs());
            Movie existingMovie = collectionHandler.getCollection().get(id);
            if (existingMovie == null) {
                return new Response("Ошибка: Фильм с таким ID не найден.", false);
            }
            if (existingMovie.getOwnerLogin() == null || !existingMovie.getOwnerLogin().equals(request.getLogin())) {
                return new Response("Фильм не найден или у вас нет прав.", false);
            }
            if (request.getObject() == null) {
                return new Response("Элемент найден и принадлежит вам, вводите новые данные", true);
            }
            Movie newMovie = (Movie) request.getObject();
            if (newMovie.getBudget() > existingMovie.getBudget()) {
                newMovie.setId(id);
                if (DatabaseManager.updateMovie(id, newMovie, request.getLogin())) {
                    collectionHandler.getCollection().put(id, newMovie);
                    return new Response("Значение заменено, так как оно больше старого.", true);
                }
                return new Response("Ошибка базы данных при обновлении.", false);
            }
            return new Response("Новое значение меньше старого, замена не произведена.", true);
            
        } catch (NumberFormatException e) {
            return new Response("Ошибка: ID должен быть числом.", false);
        }
    }

    @Override
    public String getName() {
        return "replace_if_greater";
    }

    @Override
    public String getDescription() {
        return "заменить значение по ключу, если новое больше старого";
    }
}