package server.commands;

import common.interaction.Request;
import common.interaction.Response;
import java.util.List;
import server.CollectionHandler;
import server.DatabaseManager;

public class ClearCommand implements Command {
    private final CollectionHandler collectionHandler;

    public ClearCommand(CollectionHandler collectionHandler) {
        this.collectionHandler = collectionHandler;
    }

    @Override
    public Response execute(Request request) {
        String login = request.getLogin();
        List<Integer> deletedIds = DatabaseManager.clearUserMovies(login);
        
        if (deletedIds.isEmpty()) {
            return new Response("У вас нет элементов в коллекции для удаления или произошла ошибка БД.", false);
        }
        for (Integer id : deletedIds) {
            collectionHandler.getCollection().remove(id);
        }

        return new Response("Коллекция очищена от ваших элементов. Удалено объектов: " + deletedIds.size(), true);
    }

    @Override
    public String getName() {
        return "clear";
    }

    @Override
    public String getDescription() {
        return "удалить элементы, принадлежащие пользователю";
    }
}