package server.commands;

import common.collection.Movie;
import common.interaction.Request;
import common.interaction.Response;
import server.CollectionHandler;
import server.DatabaseManager;

public class UpdateCommand implements Command {
    private final CollectionHandler collectionHandler;

    public UpdateCommand(CollectionHandler collectionHandler) {
        this.collectionHandler = collectionHandler;
    }
    
    @Override
    public Response execute(Request request) {
        try {
            if (request.getArgs() == null) {
                return new Response("Ошибка: не указан ID для обновления.", false);
            }
            int id = Integer.parseInt(request.getArgs()); 
            
            Movie existingMovie = collectionHandler.getCollection().get(id);
            if (existingMovie == null) {
                return new Response("Ошибка: Фильм с таким ID не найден.", false);
            }
            
            if (existingMovie.getOwnerLogin() == null || !existingMovie.getOwnerLogin().equals(request.getLogin())) {
                return new Response("Ошибка: У вас нет прав на редактирование этого фильма. Вы не являетесь его владельцем.", false);
            }
            
            if (request.getObject() == null) {
                return new Response("Элемент найден и принадлежит вам, можно обновлять", true);
            }
            
            Movie updatedMovie = (Movie) request.getObject();
            updatedMovie.setId(id); 
            updatedMovie.setOwnerLogin(request.getLogin()); 
            
            // СНАЧАЛА ОБНОВЛЯЕМ В БД
            boolean dbSuccess = DatabaseManager.updateMovie(id, updatedMovie, request.getLogin());
            
            if (dbSuccess) {
                collectionHandler.getCollection().put(id, updatedMovie);
                return new Response("Элемент с ID " + id + " успешно обновлен.", true);
            } else {
                return new Response("Ошибка базы данных: не удалось обновить фильм.", false);
            }
            
        } catch (NumberFormatException e) {
            return new Response("Ошибка: ID должен быть целым числом.", false);
        } catch (Exception e) {
            return new Response("Ошибка сервера: " + e.getMessage(), false);
        }
    }

    @Override
    public String getName() {
        return "update";
    }
    
    @Override
    public String getDescription() {
        return "обновить значение элемента коллекции, ID которого равен заданному";
    }
}