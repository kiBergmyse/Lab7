package server.commands;

import common.interaction.Request;
import common.interaction.Response;
import server.CollectionHandler;

public class HistoryCommand implements Command {
    private final CollectionHandler collectionHandler;

    public HistoryCommand(CollectionHandler handler) {
        this.collectionHandler = handler;
    }

    @Override
    public Response execute(Request request) {
        String result = String.join("\n", collectionHandler.getHistory());
        return new Response("Последние команды:\n" + result, true);
    }

    @Override
    public String getName() {
        return "history";
    }
    @Override
    public String getDescription() {
        return "вывести историю последних 10 команд";
    }
}