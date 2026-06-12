package server.commands;

import common.interaction.Request;
import common.interaction.Response;
import server.CollectionHandler;

/** Команда для сохранения коллекции в файл */
public class SaveCommand implements Command {
    private final CollectionHandler collectionHandler;

    public SaveCommand(CollectionHandler handler) {
        this.collectionHandler = handler;
    }

    @Override
    public Response execute(Request request) {
        if (collectionHandler.save()) {
            return new Response("Коллекция успешно сохранена на сервере.", true);
        } else {
            return new Response("Ошибка при сохранении файла на сервере.", false);
        }
    }

    @Override 
    public String getName() {
        return "save";
    }

    @Override 
    public String getDescription() {
        return "сохранить коллекцию в файл";
    }
}