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
            if (request.getArgs() == null) {
                return new Response("Не указан ключ", false);
            }
            int id = Integer.parseInt(request.getArgs());
            
            if (collectionHandler.getCollection().containsKey(id)) {
                return new Response("Элемент с ключом " + id + " уже существует.", false);
            }
            
            if (request.getObject() == null) {
                return new Response("Ключ свободен", true);
            }
            
            Movie movie = (Movie) request.getObject();
            movie.setId(id); 
            movie.setOwnerLogin(request.getLogin()); 
            
            boolean dbSuccess = DatabaseManager.insertMovie(id, movie, request.getLogin());
            
            if (dbSuccess) {
                collectionHandler.getCollection().put(id, movie);
                return new Response("Элемент успешно добавлен в БД и коллекцию с ключом " + id, true);
            } else {
                return new Response("Ошибка базы данных: не удалось сохранить фильм.", false);
            }
            
        } catch (NumberFormatException e) {
            return new Response("Ошибка: ID должен быть целым числом.", false);
        }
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