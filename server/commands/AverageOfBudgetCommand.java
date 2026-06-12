package server.commands;

import common.collection.Movie;
import common.interaction.Request;
import common.interaction.Response;
import server.CollectionHandler;

public class AverageOfBudgetCommand implements Command {
    private final CollectionHandler collectionHandler;

    public AverageOfBudgetCommand(CollectionHandler collectionHandler) {
        this.collectionHandler = collectionHandler;
    }

    @Override
    public Response execute(Request request) {
        if (collectionHandler.getCollection().isEmpty()) {
            return new Response("Коллекция пуста", true);
        }

        double average = collectionHandler.getCollection().values().stream()
                .mapToDouble(Movie::getBudget)
                .average()
                .orElse(0);

        return new Response("Средний бюджет всех фильмов: " + average, true);
    }

    @Override
    public String getName() {
        return "average_of_budget";
    }
    @Override
    public String getDescription() {
        return "вывести среднее значение поля budget для всех элементов";
    }
}