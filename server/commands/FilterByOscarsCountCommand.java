package server.commands;

import common.interaction.Request;
import common.interaction.Response;
import java.util.stream.Collectors;
import server.CollectionHandler;

public class FilterByOscarsCountCommand implements Command {
    private final CollectionHandler collectionHandler;

    public FilterByOscarsCountCommand(CollectionHandler collectionHandler) {
        this.collectionHandler = collectionHandler;
    }

    @Override
    public Response execute(Request request) {
        try {
            if (request.getArgs() == null) return new Response("Укажите количество оскаров", false);
            long count = Long.parseLong(request.getArgs());

            String result = collectionHandler.getCollection().values().stream()
                    .filter(m -> m.getOscarsCount() == count)
                    .map(Object::toString)
                    .collect(Collectors.joining("\n"));

            return result.isEmpty() 
                ? new Response("Фильмов с таким количеством оскаров не найдено.", true)
                : new Response(result, true);

        } catch (NumberFormatException e) {
            return new Response("Количество оскаров должно быть числом", false);
        }
    }

    @Override
    public String getName() {
        return "filter_by_oscars_count";
    }

    @Override
    public String getDescription() {
        return "вывести элементы с заданным количеством оскаров";
    }
}