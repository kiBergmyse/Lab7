package server.commands;

import common.collection.Movie;
import common.interaction.Request;
import common.interaction.Response;
import java.util.Comparator;
import java.util.stream.Collectors;
import server.CollectionHandler;

public class ShowCommand implements Command {
    private final CollectionHandler collectionHandler;

    public ShowCommand(CollectionHandler collectionHandler) {
        this.collectionHandler = collectionHandler;
    }

    @Override
    public Response execute(Request request) {
        String result = collectionHandler.getCollection().values().stream()
                .sorted(Comparator.comparing(Movie::getName))
                .map(Movie::toString)
                .collect(Collectors.joining("\n"));
        return new Response(result, true);
    }

    @Override
    public String getName() {
        return "show";
    }

    @Override
    public String getDescription() {
        return "вывести все элементы коллекции";
    }
}