package server.commands;

import common.interaction.Request;
import common.interaction.Response;
import java.util.Map;
import java.util.stream.Collectors;
import server.CollectionHandler;

public class GroupCountingByOperatorCommand implements Command {
    private final CollectionHandler collectionHandler;

    public GroupCountingByOperatorCommand(CollectionHandler collectionHandler) {
        this.collectionHandler = collectionHandler;
    }

    @Override
    public Response execute(Request request) {
        if (collectionHandler.getCollection().isEmpty()) {
            return new Response("Коллекция пуста.", true);
        }

        Map<String, Long> counts = collectionHandler.getCollection().values().stream()
                .collect(Collectors.groupingBy(
                    movie -> movie.getOperator().getName(), 
                    Collectors.counting()
                ));

        StringBuilder sb = new StringBuilder("Группировка по операторам:\n");
        counts.forEach((name, count) -> sb.append(name).append(": ").append(count).append("\n"));

        return new Response(sb.toString(), true);
    }

    @Override
    public String getName() {
        return "group_counting_by_operator";
    }

    @Override
    public String getDescription() {
        return "сгруппировать элементы по значению поля operator";
    }
}