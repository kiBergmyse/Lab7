package server.commands;

import common.interaction.Request;
import common.interaction.Response;
import server.CollectionHandler;

/** Команда для вывода информации о коллекции. */
public class InfoCommand implements Command {
    /** Ссылка на обработчик коллекции */
    private final CollectionHandler collectionHandler;

    /**
     * Конструктор
     * @param handler Объект {@link CollectionHandler}, хранящий данные
     */
    public InfoCommand(CollectionHandler handler) {
        this.collectionHandler = handler;
    }

    /**
     * Выводит статистику по коллекции
     * @param args Аргументы команды (не требуются).
     */
    @Override
    public Response execute(Request request) {
        String info = "Тип коллекции: " + collectionHandler.getCollection().getClass().getName() + "\n" + "Дата инициализации: " + collectionHandler.getLastInitTime() + "\n" + "Количество элементов: " + collectionHandler.getCollection().size();
        return new Response(info, true);
    }

    /** @return Имя команды. */
    @Override
    public String getName() {
        return "info";
    }
    
    /** @return Описание команды. */
    @Override
    public String getDescription() {
        return "вывести информацию о коллекции";
    }
}